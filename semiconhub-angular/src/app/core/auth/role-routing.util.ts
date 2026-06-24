export type AppRole = 'ADMIN' | 'BUYER' | 'MANUFACTURER' | 'DESIGN_HOUSE' | 'DISTRIBUTOR';
export type ManufacturerRoleKind = 'company-admin' | 'production-manager' | 'quality-inspector' | 'sales-management' | 'unknown';
export type DesignRoleKind = 'management' | 'engineer' | 'coordinator' | 'unknown';

export interface RoleRoutableUser {
  role?: string | null;
  roleName?: string | null;
  departmentName?: string | null;
  companyType?: string | null;
}

const ROLE_ALIASES: Record<string, AppRole> = {
  ADMIN: 'ADMIN',
  BUYER: 'BUYER',
  MANUFACTURER: 'MANUFACTURER',
  'PRODUCTION MANAGER': 'MANUFACTURER',
  'QUALITY INSPECTOR': 'MANUFACTURER',
  'SALES EXECUTIVE': 'MANUFACTURER',
  'DEPARTMENT LEAD': 'MANUFACTURER',
  DESIGN: 'DESIGN_HOUSE',
  DESIGN_HOUSE: 'DESIGN_HOUSE',
  'DESIGN HOUSE': 'DESIGN_HOUSE',
  'DESIGN COMPANY': 'DESIGN_HOUSE',
  'DESIGN ADMIN': 'DESIGN_HOUSE',
  'DESIGN MANAGER': 'DESIGN_HOUSE',
  'DESIGN MANAGEMENT': 'DESIGN_HOUSE',
  'DESIGN ENGINEER': 'DESIGN_HOUSE',
  'PROJECT COORDINATOR': 'DESIGN_HOUSE',
  DISTRIBUTOR: 'DISTRIBUTOR'
};

const DEFAULT_ROLE_ROUTE: Record<AppRole, string> = {
  ADMIN: '/admin/dashboard',
  BUYER: '/buyer/marketplace',
  MANUFACTURER: '/manufacturer/admin/dashboard',
  DESIGN_HOUSE: '/design/management/dashboard',
  DISTRIBUTOR: '/distributor/dashboard'
};

export function normalizeRole(role: string | null | undefined): AppRole | null {
  if (!role) {
    return null;
  }

  return ROLE_ALIASES[normalizeRoleValue(role)] ?? null;
}

export function resolveAppRoleForUser(user: RoleRoutableUser | null | undefined): AppRole | null {
  if (!user) {
    return null;
  }

  return normalizeRole(user.role)
    ?? normalizeRole(user.roleName)
    ?? normalizeRole(user.companyType);
}

export function resolveDefaultRouteForRole(role: string | null | undefined, departmentName?: string | null): string {
  const roleValue = normalizeRoleValue(role);
  const designRole = getDesignRoleKind(role, departmentName);
  switch (roleValue) {
    case 'PRODUCTION MANAGER':
      return '/manufacturer/dashboard';
    case 'QUALITY INSPECTOR':
      return '/manufacturer/quality';
    case 'SALES EXECUTIVE':
      return '/manufacturer/dashboard';
    case 'DEPARTMENT LEAD':
      return '/manufacturer/admin/dashboard';
    case 'DESIGN':
    case 'DESIGN_HOUSE':
    case 'DESIGN HOUSE':
    case 'DESIGN COMPANY':
      if (designRole === 'engineer') {
        return '/design/engineer/dashboard';
      }
      if (designRole === 'coordinator') {
        return '/design/coordinator/dashboard';
      }
      return '/design/management/dashboard';
    case 'DESIGN MANAGER':
    case 'DESIGN MANAGEMENT':
      return '/design/management/dashboard';
    case 'DESIGN ENGINEER':
      return '/design/engineer/dashboard';
    case 'PROJECT COORDINATOR':
      return '/design/coordinator/dashboard';
  }

  const normalizedRole = normalizeRole(role);
  return normalizedRole ? DEFAULT_ROLE_ROUTE[normalizedRole] : '/';
}

export function resolveDefaultRouteForUser(user: RoleRoutableUser | null | undefined): string {
  if (!user) {
    return '/';
  }

  const appRole = resolveAppRoleForUser(user);

  if (appRole === 'DESIGN_HOUSE') {
    const designRole = resolveDesignRoleForUser(user);
    if (designRole === 'engineer') {
      return '/design/engineer/dashboard';
    }
    if (designRole === 'coordinator') {
      return '/design/coordinator/dashboard';
    }
    return '/design/management/dashboard';
  }

  if (appRole === 'MANUFACTURER') {
    const manufacturerRole = getManufacturerRoleKind(user.roleName || user.role);
    switch (manufacturerRole) {
      case 'production-manager':
        return '/manufacturer/dashboard';
      case 'quality-inspector':
        return '/manufacturer/quality';
      case 'sales-management':
        return '/manufacturer/dashboard';
      default:
        return '/manufacturer/admin/dashboard';
    }
  }

  return appRole ? DEFAULT_ROLE_ROUTE[appRole] : resolveDefaultRouteForRole(user.roleName || user.role, user.departmentName);
}

export function getManufacturerRoleKind(role: string | null | undefined): ManufacturerRoleKind {
  const roleValue = normalizeRoleValue(role);

  if (roleValue.includes('PRODUCTION')) {
    return 'production-manager';
  }

  if (roleValue.includes('QUALITY')) {
    return 'quality-inspector';
  }

  if (roleValue.includes('SALES')) {
    return 'sales-management';
  }

  if (roleValue === 'MANUFACTURER' || roleValue.includes('DEPARTMENT')) {
    return 'company-admin';
  }

  return 'unknown';
}

export function getDesignRoleKind(role: string | null | undefined, departmentName?: string | null): DesignRoleKind {
  const roleValue = normalizeRoleValue(`${role ?? ''} ${departmentName ?? ''}`);

  if (roleValue.includes('ENGINEER')) {
    return 'engineer';
  }

  if (roleValue.includes('COORDINATOR')) {
    return 'coordinator';
  }

  if (roleValue === 'DESIGN' || roleValue === 'DESIGN_HOUSE' || roleValue.includes('DESIGN HOUSE') || roleValue.includes('DESIGN COMPANY') || roleValue.includes('MANAGER') || roleValue.includes('MANAGEMENT')) {
    return 'management';
  }

  return 'unknown';
}

export function resolveDesignRoleForUser(user: RoleRoutableUser | null | undefined): DesignRoleKind {
  if (!user) {
    return 'unknown';
  }

  const roleKind = getDesignRoleKind(`${user.roleName ?? ''} ${user.role ?? ''}`, user.departmentName);
  if (roleKind !== 'unknown') {
    return roleKind;
  }

  return resolveAppRoleForUser(user) === 'DESIGN_HOUSE' ? 'management' : 'unknown';
}

export function formatRoleLabel(role: string | null | undefined, departmentName?: string | null): string {
  const roleValue = role?.trim();
  const upperRole = normalizeRoleValue(role);
  const designRole = getDesignRoleKind(role, departmentName);

  switch (upperRole) {
    case 'MANUFACTURER':
      return 'Manufacturer Admin';
    case 'PRODUCTION MANAGER':
      return 'Production Manager';
    case 'QUALITY INSPECTOR':
      return 'Quality Inspector';
    case 'SALES EXECUTIVE':
      return 'Sales Management';
    case 'DEPARTMENT LEAD':
      return 'Department Lead';
    case 'DESIGN':
    case 'DESIGN_HOUSE':
    case 'DESIGN HOUSE':
    case 'DESIGN COMPANY':
      if (designRole === 'engineer') {
        return 'Design Engineer';
      }
      if (designRole === 'coordinator') {
        return 'Project Coordinator';
      }
      return 'Design Manager';
    case 'DESIGN MANAGER':
    case 'DESIGN MANAGEMENT':
      return 'Design Manager';
  }

  const normalizedRole = normalizeRole(role);

  switch (normalizedRole) {
    case 'ADMIN':
      return 'Admin';
    case 'BUYER':
      return 'Buyer';
    case 'MANUFACTURER':
      return 'Manufacturer';
    case 'DESIGN_HOUSE':
      return 'Design House';
    case 'DISTRIBUTOR':
      return 'Distributor';
    default:
      return roleValue || 'User';
  }
}

export function formatRoleLabelForUser(user: RoleRoutableUser | null | undefined): string {
  if (!user) {
    return 'User';
  }

  const appRole = resolveAppRoleForUser(user);
  if (appRole === 'DESIGN_HOUSE') {
    const designRole = resolveDesignRoleForUser(user);
    if (designRole === 'engineer') {
      return 'Design Engineer';
    }
    if (designRole === 'coordinator') {
      return 'Project Coordinator';
    }
    return 'Design Manager';
  }

  return formatRoleLabel(user.roleName || user.role || user.companyType, user.departmentName);
}

function normalizeRoleValue(role: string | null | undefined): string {
  return role?.trim().toUpperCase().replace(/[_-]/g, ' ').replace(/\s+/g, ' ') ?? '';
}
