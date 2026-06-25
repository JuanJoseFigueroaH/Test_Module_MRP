import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { routes } from './app.routes';
import { ProductPort } from './domain/ports/product.port';
import { ProductAdapter } from './infrastructure/adapters/product.adapter';
import { BomPort } from './domain/ports/bom.port';
import { BomAdapter } from './infrastructure/adapters/bom.adapter';
import { ProductionPort } from './domain/ports/production.port';
import { ProductionAdapter } from './infrastructure/adapters/production.adapter';
import { OperatorPort } from './domain/ports/operator.port';
import { OperatorAdapter } from './infrastructure/adapters/operator.adapter';
import { errorInterceptor } from './infrastructure/interceptors/error.interceptor';
import { authInterceptor } from './core/interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
    { provide: ProductPort, useClass: ProductAdapter },
    { provide: BomPort, useClass: BomAdapter },
    { provide: ProductionPort, useClass: ProductionAdapter },
    { provide: OperatorPort, useClass: OperatorAdapter }
  ]
};
