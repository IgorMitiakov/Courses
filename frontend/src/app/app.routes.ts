import { Routes } from '@angular/router';

import { adminGuard } from './core/admin.guard';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/home-page.component').then((m) => m.HomePageComponent),
  },
  {
    path: 'courses',
    loadComponent: () =>
      import('./pages/courses-page.component').then((m) => m.CoursesPageComponent),
  },
  {
    path: 'courses/:id',
    loadComponent: () =>
      import('./pages/course-detail-page.component').then((m) => m.CourseDetailPageComponent),
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./pages/dashboard-page.component').then((m) => m.DashboardPageComponent),
  },
  {
    path: 'admin',
    canActivate: [adminGuard],
    loadComponent: () =>
      import('./pages/admin-page.component').then((m) => m.AdminPageComponent),
  },
  {
    path: 'auth',
    loadComponent: () =>
      import('./pages/auth-page.component').then((m) => m.AuthPageComponent),
  },
  {
    path: 'login',
    redirectTo: 'auth',
    pathMatch: 'full',
  },
  {
    path: 'dashboard',
    redirectTo: 'profile',
    pathMatch: 'full',
  },
  {
    path: '**',
    redirectTo: '',
  },
];
