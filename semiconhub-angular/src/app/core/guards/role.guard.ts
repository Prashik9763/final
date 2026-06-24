import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { getManufacturerRoleKind, normalizeRole, resolveAppRoleForUser, resolveDefaultRouteForUser, resolveDesignRoleForUser } from '../auth/role-routing.util';
import { map } from 'rxjs/operators';

export const roleGuard: CanActivateFn = (route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService.restoreSession().pipe(
    map((user) => {
      if (!user) {
        return router.createUrlTree(['/auth/login']);
      }

      const expectedRoles = route.data['roles'] as Array<string>;

      // If no roles specified, allow access to all logged-in users
      if (!expectedRoles || expectedRoles.length === 0) {
        return true;
      }

      // Check if user's role matches one of the expected roles (case-insensitive)
      const userRole = resolveAppRoleForUser(user);
      const hasRole = expectedRoles.some(role => normalizeRole(role) === userRole);

      if (hasRole && userRole === 'MANUFACTURER') {
        const allowedManufacturerRoles = route.data['manufacturerRoles'] as Array<string> | undefined;
        if (allowedManufacturerRoles?.length) {
          const manufacturerRole = getManufacturerRoleKind(user.roleName || user.role);
          if (!allowedManufacturerRoles.includes(manufacturerRole)) {
            return router.createUrlTree([resolveDefaultRouteForUser(user)]);
          }
        }
      }

      if (hasRole && userRole === 'DESIGN_HOUSE') {
        const allowedDesignRoles = route.data['designRoles'] as Array<string> | undefined;
        if (allowedDesignRoles?.length) {
          const designRole = resolveDesignRoleForUser(user);
          if (!allowedDesignRoles.includes(designRole)) {
            return router.createUrlTree([resolveDefaultRouteForUser(user)]);
          }
        }
      }

      if (hasRole) {
        return true;
      }

      const fallbackRoute = resolveDefaultRouteForUser(user);
      return router.createUrlTree([fallbackRoute === '/' ? '/unauthorized' : fallbackRoute]);
    })
  );
};
