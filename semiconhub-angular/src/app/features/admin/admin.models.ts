export interface AdminDashboardStats {
  registeredUsers: number;
  securityLogEntries: number;
  pendingRegistrations: number;
  activeCompanies: number;
}

export interface AuditLogEntry {
  auditId: string;
  userId: string;
  userName: string;
  actionType: string;
  entityType: string;
  entityId: string;
  actionDetails: string;
  createdAt: string;
}

export interface AdminSystemSettingsFormValue {
  companyName: string;
  companyType: string;
  industry: string;
  email: string;
  contactNumber: string;
  address: string;
  country: string;
  gstNumber: string;
  status: string;
}
