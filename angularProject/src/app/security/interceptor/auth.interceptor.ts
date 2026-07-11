import { Injectable } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { StorageUtil } from '../../util/storage.util';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const isAuthEndpoint =
      req.url.includes('/api/auth/login') || req.url.includes('/api/auth/refresh');

    const jwt = this.readJwt();
    let request = req;
    if (jwt && !isAuthEndpoint) {
      request = req.clone({
        setHeaders: { Authorization: `Bearer ${jwt}` }
      });
    }

    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401 && !isAuthEndpoint && this.authService.isLoggedIn()) {
          return this.authService.refreshAccessToken().pipe(
            switchMap(ok => {
              if (!ok) {
                this.authService.logout();
                this.router.navigate(['/login']);
                return throwError(() => error);
              }
              const newToken = this.readJwt();
              const retried = req.clone({
                setHeaders: { Authorization: `Bearer ${newToken}` }
              });
              return next.handle(retried);
            })
          );
        }

        // Do NOT redirect on 403 for data APIs (dashboard KPI, etc.) —
        // let the page show an error instead of bouncing to /welcome.
        // Only force re-login on hard 401 after refresh failure (above).

        return throwError(() => error);
      })
    );
  }

  /** Normalize JWT from localStorage (string or accidental JSON-wrapped string). */
  private readJwt(): string | null {
    const raw = StorageUtil.getFromLocalStorage('jwt');
    if (raw == null) {
      return null;
    }
    if (typeof raw === 'string') {
      return raw.replace(/^"|"$/g, '').trim() || null;
    }
    return String(raw);
  }
}
