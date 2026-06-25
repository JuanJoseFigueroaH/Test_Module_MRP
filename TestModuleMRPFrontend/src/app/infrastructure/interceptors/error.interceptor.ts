import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificationService } from '../services/notification.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let errorMessage = 'An unexpected error occurred';

      if (error.error instanceof ErrorEvent) {
        errorMessage = error.error.message;
      } else {
        switch (error.status) {
          case 400:
            errorMessage = error.error?.message || 'Invalid request';
            break;
          case 404:
            errorMessage = error.error?.message || 'Resource not found';
            break;
          case 503:
            errorMessage = 'Service temporarily unavailable';
            break;
          case 0:
            errorMessage = 'Unable to connect to server';
            break;
          default:
            errorMessage = error.error?.message || `Error: ${error.status}`;
        }
      }

      notificationService.error(errorMessage);
      return throwError(() => error);
    })
  );
};
