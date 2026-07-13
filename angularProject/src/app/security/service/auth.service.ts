import { Injectable } from '@angular/core';
import {
  BehaviorSubject,
  map,
  Observable,
  of,
  catchError,
  finalize,
  shareReplay,
} from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Role, UserModel } from '../../user/user.model';
import { ApiResponse } from '../../util/api.response.model';
import { StorageUtil } from '../../util/storage.util';
import { environment } from '../../../environments/environment';

/**
 * Cookie-based session (HttpOnly JWT on backend).
 * Tokens are NOT stored in localStorage (XSS mitigation).
 * Only non-sensitive sessionUser profile is kept client-side for UI.
 */
@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private baseUrl: string = `${environment.apiBaseUrl}/api/auth`;

  private currentUserSubject = new BehaviorSubject<UserModel | null>(
    this.getStoredUser(),
  );
  public currentUser$ = this.currentUserSubject.asObservable();

  private isAuthenticatedSubject = new BehaviorSubject<boolean>(
    this.isLoggedIn(),
  );
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable();

  /** Prevents parallel refresh storms from the interceptor. */
  private refreshInFlight: Observable<boolean> | null = null;

  /** All auth API calls send cookies (HttpOnly JWT). */
  private readonly creds = { withCredentials: true as const };

  constructor(private httpClient: HttpClient) {}

  login(
    email: string,
    password: string,
    totpCode?: string,
  ): Observable<boolean> {
    return this.httpClient
      .post<ApiResponse>(
        this.baseUrl + '/login',
        { email, password, totpCode },
        this.creds,
      )
      .pipe(
        map((response) => {
          if (response.successful) {
            this.persistSession(response.data);
            return true;
          }
          this.clearSessionLocal();
          return false;
        }),
      );
  }

  /**
   * Refresh access cookie using HttpOnly refresh cookie (no token in JS).
   */
  refreshAccessToken(): Observable<boolean> {
    if (this.refreshInFlight) {
      return this.refreshInFlight;
    }

    this.refreshInFlight = this.httpClient
      .post<ApiResponse>(this.baseUrl + '/refresh', {}, this.creds)
      .pipe(
        map((response) => {
          if (response.successful && response.data) {
            this.persistSession(response.data);
            return true;
          }
          this.clearSessionLocal();
          return false;
        }),
        catchError(() => {
          this.clearSessionLocal();
          return of(false);
        }),
        finalize(() => {
          this.refreshInFlight = null;
        }),
        shareReplay(1),
      );

    return this.refreshInFlight;
  }

  /** Restore session from HttpOnly cookie after page reload. */
  restoreSession(): Observable<boolean> {
    return this.httpClient
      .get<ApiResponse>(this.baseUrl + '/me', this.creds)
      .pipe(
        map((response) => {
          if (
            response.successful &&
            response.data &&
            (response.data as any).user
          ) {
            this.persistSession(response.data);
            return true;
          }
          this.clearSessionLocal();
          return false;
        }),
        catchError(() => {
          this.clearSessionLocal();
          return of(false);
        }),
      );
  }

  private persistSession(data: any): void {
    // Tokens stay in HttpOnly cookies — never write jwt/refreshToken to localStorage
    if (data?.user) {
      StorageUtil.saveToLocalStorage('sessionUser', data.user);
      StorageUtil.saveToLocalStorage('sessionActive', true);
      this.currentUserSubject.next(data.user);
      this.isAuthenticatedSubject.next(true);
    } else if (this.getStoredUser()) {
      StorageUtil.saveToLocalStorage('sessionActive', true);
      this.isAuthenticatedSubject.next(true);
    }
  }

  private clearSessionLocal(): void {
    StorageUtil.removeFromLocalStorage('jwt');
    StorageUtil.removeFromLocalStorage('refreshToken');
    StorageUtil.removeFromLocalStorage('sessionUser');
    StorageUtil.removeFromLocalStorage('sessionActive');
    this.isAuthenticatedSubject.next(false);
    this.currentUserSubject.next(null);
  }

  getRole(): Observable<Role | null> {
    return this.currentUser$.pipe(
      map((user) => this.normalizeRole(user?.role)),
    );
  }

  normalizeRole(role: Role | string | null | undefined): Role | null {
    if (role == null || role === '') {
      return null;
    }
    const raw = String(role)
      .toUpperCase()
      .replace(/^ROLE_/, '')
      .trim();
    const match = (Object.values(Role) as string[]).find((r) => r === raw);
    return (match as Role) || null;
  }

  getCurrentUser(): Observable<UserModel | null> {
    return this.currentUser$;
  }

  public getStoredUser(): UserModel | null {
    return StorageUtil.getFromLocalStorage('sessionUser');
  }

  isLoggedIn(): boolean {
    // Cookie is source of truth; sessionUser is UI cache
    return (
      StorageUtil.getFromLocalStorage('sessionActive') === true ||
      StorageUtil.getFromLocalStorage('sessionUser') != null
    );
  }

  hasAnyRole(roles: string[]): boolean {
    const normalized = this.normalizeRole(this.getStoredUser()?.role);
    if (!normalized) {
      return false;
    }
    return roles
      .map((r) => r.toUpperCase().replace(/^ROLE_/, ''))
      .includes(normalized);
  }

  logout(): void {
    this.httpClient
      .post<ApiResponse>(this.baseUrl + '/logout', {}, this.creds)
      .pipe(catchError(() => of(null)))
      .subscribe(() => this.clearSessionLocal());
    this.clearSessionLocal();
  }

  exportPersonalData(): void {
    this.httpClient
      .get<ApiResponse>(this.baseUrl + '/privacy/export', this.creds)
      .pipe(catchError(() => of(null)))
      .subscribe((response) => {
        if (!response || !response.successful) {
          return;
        }
        const blob = new Blob([JSON.stringify(response.data, null, 2)], {
          type: 'application/json;charset=utf-8',
        });
        const url = URL.createObjectURL(blob);
        const anchor = document.createElement('a');
        anchor.href = url;
        anchor.download = 'personal-data-export.json';
        anchor.click();
        URL.revokeObjectURL(url);
      });
  }

  updateSessionUser(user: UserModel): void {
    StorageUtil.saveToLocalStorage('sessionUser', user);
    this.currentUserSubject.next(user);
  }

  /** @deprecated Tokens are in HttpOnly cookies — returns null. */
  getAuthToken(): string | null {
    return null;
  }
}
