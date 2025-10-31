import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  
  if (!authService.isAuthenticated()) {
    router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
    return false;
  }

 
  const requiredRoles = route.data['roles'] as Array<string>;
  const userRoles = authService.getUserRoles();

  
  if (requiredRoles && requiredRoles.length > 0) {
    if (!userRoles) {
      
      authService.navigateToDashboard(); 
      return false;
    }
    
    
    const hasRequiredRole = requiredRoles.some(requiredRole => userRoles.includes(requiredRole));

    if (!hasRequiredRole) {
      
      authService.navigateToDashboard();
      return false;
    }
  }

 
  return true;
};