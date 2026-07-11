import {Injectable} from '@angular/core';
import {BehaviorSubject, map, Observable, of, catchError, finalize, shareReplay} from 'rxjs';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Role, UserModel} from "../../user/user.model";
import {ApiResponse} from "../../util/api.response.model";
import {StorageUtil} from "../../util/storage.util";
import {environment} from "../../../environments/environment";

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl: string = `${environment.apiBaseUrl}/api/auth`;

  private currentUserSubject = new BehaviorSubject<UserModel | null>(this.getStoredUser());
  public currentUser$ = this.currentUserSubject.asObservable();

  private isAuthenticatedSubject = new BehaviorSubject<boolean>(this.isLoggedIn());
  public isAuthenticated$ = this.isAuthenticatedSubject.asObservable();

  /** Prevents parallel refresh storms from the interceptor. */
  private refreshInFlight: Observable<boolean> | null = null;

  constructor(
    private httpClient: HttpClient
  ) {
  }

  login(email: string, password: string): Observable<boolean> {
    let params = new HttpParams();
    params = params.append('email', email);
    params = params.append('password', password);

    return this.httpClient.post<ApiResponse>(this.baseUrl + '/login', {}, {params}).pipe(
      map(response => {
        if (response.successful) {
          this.persistSession(response.data);
          return true;
        }
        this.clearSession();
        return false;
      })
    );
  }

  /**
   * Exchange refresh token for a new access token pair.
   * Used by AuthInterceptor on 401 responses.
   */
  refreshAccessToken(): Observable<boolean> {
    if (this.refreshInFlight) {
      return this.refreshInFlight;
    }

    const refreshToken = StorageUtil.getFromLocalStorage('refreshToken');
    if (!refreshToken) {
      return of(false);
    }

    this.refreshInFlight = this.httpClient
      .post<ApiResponse>(this.baseUrl + '/refresh', {refreshToken})
      .pipe(
        map(response => {
          if (response.successful && response.data) {
            this.persistSession(response.data);
            return true;
          }
          this.clearSession();
          return false;
        }),
        catchError(() => {
          this.clearSession();
          return of(false);
        }),
        finalize(() => {
          this.refreshInFlight = null;
        }),
        shareReplay(1)
      );

    return this.refreshInFlight;
  }

  private persistSession(data: any): void {
    const accessToken = data.jwt || data.accessToken;
    if (accessToken) {
      StorageUtil.saveToLocalStorage('jwt', accessToken);
    }
    if (data.refreshToken) {
      StorageUtil.saveToLocalStorage('refreshToken', data.refreshToken);
    }
    if (data.user) {
      StorageUtil.saveToLocalStorage('sessionUser', data.user);
      this.currentUserSubject.next(data.user);
    }
    this.isAuthenticatedSubject.next(!!accessToken);
  }

  private clearSession(): void {
    StorageUtil.removeFromLocalStorage('jwt');
    StorageUtil.removeFromLocalStorage('refreshToken');
    StorageUtil.removeFromLocalStorage('sessionUser');
    this.isAuthenticatedSubject.next(false);
    this.currentUserSubject.next(null);
  }

  getRole(): Observable<Role | null> {
    return this.currentUser$.pipe(
      map(user => this.normalizeRole(user?.role))
    );
  }

  /** Normalize API / storage variants: "ADMIN", "admin", "ROLE_ADMIN" → Role.ADMIN */
  normalizeRole(role: Role | string | null | undefined): Role | null {
    if (role == null || role === '') {
      return null;
    }
    const raw = String(role).toUpperCase().replace(/^ROLE_/, '').trim();
    const match = (Object.values(Role) as string[]).find(r => r === raw);
    return (match as Role) || null;
  }

  getCurrentUser(): Observable<UserModel | null> {
    return this.currentUser$;
  }

  public getStoredUser(): UserModel | null {
    return StorageUtil.getFromLocalStorage('sessionUser');
  }

  isLoggedIn(): boolean {
    return StorageUtil.getFromLocalStorage('jwt') !== null;
  }

  hasAnyRole(roles: string[]): boolean {
    const normalized = this.normalizeRole(this.getStoredUser()?.role);
    if (!normalized) {
      return false;
    }
    return roles.map(r => r.toUpperCase().replace(/^ROLE_/, '')).includes(normalized);
  }

  logout(): void {
    this.clearSession();
  }

  /** Refresh the in-memory session user (e.g. after profile edit). */
  updateSessionUser(user: UserModel): void {
    StorageUtil.saveToLocalStorage('sessionUser', user);
    this.currentUserSubject.next(user);
  }

  getAuthToken(): string | null {
    return StorageUtil.getFromLocalStorage('jwt');
  }

}
