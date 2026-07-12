import { Injectable } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';

/**
 * Sends cookies (HttpOnly JWT) on every API call and refreshes session on 401.
 * No Authorization header / no localStorage token.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  intercept(
    req: HttpRequest<any>,
    next: HttpHandler
  ): Observable<HttpEvent<any>> {
    const isAuthLogin =
      req.url.includes('/api/auth/login');
    const isAuthRefresh = req.url.includes('/api/auth/refresh');
    const isAuthLogout = req.url.includes('/api/auth/logout');

    // Always include cookies for same-origin / proxied API
    const request = req.clone({ withCredentials: true });

    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        if (
          error.status === 401 &&
          !isAuthLogin &&
          !isAuthRefresh &&
          !isAuthLogout &&
          this.authService.isLoggedIn()
        ) {
          return this.authService.refreshAccessToken().pipe(
            switchMap((ok) => {
              if (!ok) {
                this.authService.logout();
                this.router.navigate(['/login']);
                return throwError(() => error);
              }
              // Retry original request with renewed cookies
              return next.handle(req.clone({ withCredentials: true }));
            })
          );
        }
        return throwError(() => error);
      })
    );
  }
}
