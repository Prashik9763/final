import { Component, inject, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { getManufacturerRoleKind, resolveAppRoleForUser, resolveDesignRoleForUser } from '../../../core/auth/role-routing.util';

interface NavItem {
  label: string;
  route: string;
  icon: string;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.scss']
})
export class SidebarComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  currentUser = this.authService.currentUser;

  menuItems = computed<NavItem[]>(() => {
    const user = this.currentUser();
    if (!user) return [];

    const rawRole = user.roleName || user.role || '';
    const role = resolveAppRoleForUser(user);

    // Roles: ADMIN, BUYER, MANUFACTURER, DESIGN_HOUSE, DISTRIBUTOR
    if (role === 'ADMIN') {
      return [
        { label: 'Admin Dashboard', route: '/admin/dashboard', icon: 'dashboard' },
        { label: 'Registration Approvals', route: '/admin/registrations', icon: 'fact_check' },
        { label: 'User Management', route: '/admin/users', icon: 'people' },
        { label: 'Audit Logs', route: '/admin/audit-logs', icon: 'assignment' },
        { label: 'System Settings', route: '/admin/settings', icon: 'settings' }
      ];
    }

    if (role === 'BUYER') {
      return [
        { label: 'Home', route: '/buyer/marketplace', icon: 'storefront' },
        { label: 'Dashboard', route: '/buyer/dashboard', icon: 'dashboard' },
        { label: 'RFQs', route: '/buyer/rfqs', icon: 'request_page' },
        { label: 'Contracts', route: '/buyer/contracts', icon: 'assignment' },
        { label: 'Order History', route: '/buyer/orders/history', icon: 'shopping_bag' },
        { label: 'Custom Design', route: '/buyer/custom-design', icon: 'architecture' },
        { label: 'Proposals', route: '/buyer/proposals', icon: 'border_color' },
        { label: 'Communication', route: '/buyer/communication', icon: 'forum' },
        { label: 'Notifications', route: '/buyer/notifications', icon: 'notifications' },
        { label: 'Settings', route: '/buyer/settings', icon: 'settings' }
      ];
    }

    if (role === 'MANUFACTURER') {
      const manufacturerRole = getManufacturerRoleKind(rawRole);

      if (manufacturerRole === 'production-manager') {
        return [
          { label: 'Dashboard', route: '/manufacturer/dashboard', icon: 'dashboard' },
          { label: 'Production Management', route: '/manufacturer/production', icon: 'precision_manufacturing' },
          { label: 'Chip Catalog / Chip Listing', route: '/manufacturer/catalog', icon: 'memory' },
          { label: 'Production Requests', route: '/manufacturer/production-requests', icon: 'fact_check' },
          { label: 'Collaboration Hub', route: '/manufacturer/collaboration', icon: 'forum' },
          { label: 'Notifications', route: '/manufacturer/notifications', icon: 'notifications' },
          { label: 'Settings', route: '/manufacturer/settings', icon: 'settings' }
        ];
      }

      if (manufacturerRole === 'quality-inspector') {
        return [
          { label: 'Dashboard', route: '/manufacturer/dashboard', icon: 'dashboard' },
          { label: 'Quality Assurance', route: '/manufacturer/quality', icon: 'verified_user' },
          { label: 'Production Overview', route: '/manufacturer/quality/production-overview', icon: 'precision_manufacturing' },
          { label: 'Notifications', route: '/manufacturer/notifications', icon: 'notifications' },
          { label: 'Settings', route: '/manufacturer/settings', icon: 'settings' }
        ];
      }

      if (manufacturerRole === 'sales-management') {
        return [
          { label: 'Dashboard', route: '/manufacturer/dashboard', icon: 'dashboard' },
          { label: 'RFQs & Orders', route: '/manufacturer/rfqs', icon: 'request_page' },
          { label: 'Contracts', route: '/manufacturer/contracts', icon: 'assignment' },
          { label: 'Notifications', route: '/manufacturer/notifications', icon: 'notifications' },
          { label: 'Settings', route: '/manufacturer/settings', icon: 'settings' }
        ];
      }

      return [
        { label: 'Dashboard', route: '/manufacturer/admin/dashboard', icon: 'dashboard' },
        { label: 'Users & Roles', route: '/manufacturer/admin/users', icon: 'people' },
        { label: 'Production Overview', route: '/manufacturer/admin/production-overview', icon: 'precision_manufacturing' },
        { label: 'Reports', route: '/manufacturer/admin/reports', icon: 'bar_chart' },
        { label: 'Notifications', route: '/manufacturer/notifications', icon: 'notifications' },
        { label: 'Settings', route: '/manufacturer/settings', icon: 'settings' }
      ];
    }

    if (role === 'DESIGN_HOUSE') {
      const designRole = resolveDesignRoleForUser(user);

      if (designRole === 'engineer') {
        return [
          { label: 'Dashboard', route: '/design/engineer/dashboard', icon: 'dashboard' },
          { label: 'Assigned Projects', route: '/design/engineer/projects', icon: 'folder_special' },
          { label: 'Feasibility Analyses', route: '/design/engineer/feasibility', icon: 'analytics' },
          { label: 'Proposals', route: '/design/engineer/proposals', icon: 'border_color' },
          { label: 'Milestone Tracking', route: '/design/engineer/milestones', icon: 'timeline' },
          { label: 'Communication', route: '/design/engineer/communications', icon: 'chat' },
          { label: 'Settings', route: '/design/engineer/settings', icon: 'settings' }
        ];
      }

      if (designRole === 'coordinator') {
        return [
          { label: 'Dashboard', route: '/design/coordinator/dashboard', icon: 'dashboard' },
          { label: 'Projects', route: '/design/coordinator/projects', icon: 'folder_special' },
          { label: 'Proposals', route: '/design/coordinator/proposals', icon: 'border_color' },
          { label: 'Requirements', route: '/design/coordinator/requirements', icon: 'description' },
          { label: 'Collaboration', route: '/design/coordinator/collaboration', icon: 'forum' },
          { label: 'Communication', route: '/design/coordinator/communications', icon: 'chat' },
          { label: 'Reports', route: '/design/coordinator/reports', icon: 'bar_chart' },
          { label: 'Settings', route: '/design/coordinator/settings', icon: 'settings' }
        ];
      }

      return [
        { label: 'Dashboard', route: '/design/management/dashboard', icon: 'dashboard' },
        { label: 'Projects Overview', route: '/design/management/projects', icon: 'folder_special' },
        { label: 'Manufacturing Partners', route: '/design/management/partners', icon: 'factory' },
        { label: 'Users & Roles', route: '/design/management/users', icon: 'people' },
        { label: 'Settings', route: '/design/management/settings', icon: 'settings' }
      ];
    }

    if (role === 'DISTRIBUTOR') {
      return [
        { label: 'Dashboard', route: '/distributor/dashboard', icon: 'dashboard' },
        { label: 'Inventory', route: '/distributor/inventory', icon: 'inventory' },
        { label: 'Orders', route: '/distributor/orders', icon: 'shopping_bag' },
        { label: 'Notifications', route: '/distributor/notifications', icon: 'notifications' },
        { label: 'Analytics', route: '/distributor/analytics', icon: 'bar_chart' },
        { label: 'Settings', route: '/distributor/settings', icon: 'settings' }
      ];
    }

    return [];
  });

  logout() {
    this.authService.logout().subscribe({
      complete: () => {
        this.router.navigate(['/auth/login']);
      }
    });
  }
}




