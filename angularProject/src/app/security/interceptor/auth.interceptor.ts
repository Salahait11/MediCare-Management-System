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

    const jwt = StorageUtil.getFromLocalStorage('jwt');
    let request = req;
    if (jwt && !isAuthEndpoint) {
      request = req.clone({
        setHeaders: { Authorization: `Bearer ${jwt}` }
      });
    }

    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        // Attempt one silent refresh on 401 (except auth endpoints themselves)
        if (error.status === 401 && !isAuthEndpoint && this.authService.isLoggedIn()) {
          return this.authService.refreshAccessToken().pipe(
            switchMap(ok => {
              if (!ok) {
                this.authService.logout();
                this.router.navigate(['/login']);
                return throwError(() => error);
              }
              const newToken = StorageUtil.getFromLocalStorage('jwt');
              const retried = req.clone({
                setHeaders: { Authorization: `Bearer ${newToken}` }
              });
              return next.handle(retried);
            })
          );
        }

        if (error.status === 403) {
          // Authenticated but not allowed for this resource
          this.router.navigate(['/welcome']);
        }

        return throwError(() => error);
      })
    );
  }
}
