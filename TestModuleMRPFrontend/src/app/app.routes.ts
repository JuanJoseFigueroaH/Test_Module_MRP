import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () => import('./presentation/pages/login/login.component')
      .then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./presentation/pages/register/register.component')
      .then(m => m.RegisterComponent)
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./presentation/pages/dashboard/dashboard.component')
      .then(m => m.DashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'products',
    loadComponent: () => import('./presentation/pages/products/products.component')
      .then(m => m.ProductsComponent),
    canActivate: [authGuard]
  },
  {
    path: 'products/:id/bom',
    loadComponent: () => import('./presentation/pages/bom/bom.component')
      .then(m => m.BomComponent),
    canActivate: [authGuard]
  },
  {
    path: 'production',
    loadComponent: () => import('./presentation/pages/production/production.component')
      .then(m => m.ProductionComponent),
    canActivate: [authGuard]
  },
  {
    path: 'operators',
    loadComponent: () => import('./presentation/pages/operators/operators.component')
      .then(m => m.OperatorsComponent),
    canActivate: [authGuard]
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];
