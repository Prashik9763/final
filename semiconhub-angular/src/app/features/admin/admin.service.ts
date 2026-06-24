import { Injectable, inject } from '@angular/core';
import { forkJoin, map, Observable } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { Company, PaginatedResponse, RegistrationApprovalQueueItem, User } from '../../core/models';
import { AdminDashboardStats, AuditLogEntry, AdminSystemSettingsFormValue } from './admin.models';

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private apiService = inject(ApiService);

  getDashboardStats(): Observable<AdminDashboardStats> {
    return forkJoin({
      users: this.apiService.get<User[]>('/users'),
      auditLogs: this.apiService.get<AuditLogEntry[]>('/audit-logs'),
      pendingRegistrations: this.apiService.get<PaginatedResponse<RegistrationApprovalQueueItem>>(
        '/admin/registration-approvals',
        { page: 0, size: 1, status: 'PENDING_REVIEW' }
      ),
      companies: this.apiService.get<Company[]>('/companies')
    }).pipe(
      map(({ users, auditLogs, pendingRegistrations, companies }) => ({
        registeredUsers: users?.length ?? 0,
        securityLogEntries: auditLogs?.length ?? 0,
        pendingRegistrations: pendingRegistrations?.totalElements ?? 0,
        activeCompanies: (companies ?? []).filter((company) => company.status === 'ACTIVE').length
      }))
    );
  }

  getAuditLogs(): Observable<AuditLogEntry[]> {
    return this.apiService.get<AuditLogEntry[]>('/audit-logs');
  }

  getCurrentAdminCompany(companyId: string): Observable<Company> {
    return this.apiService.get<Company>(`/companies/${companyId}`);
  }

  updateCurrentAdminCompany(companyId: string, payload: AdminSystemSettingsFormValue): Observable<Company> {
    return this.apiService.put<Company>(`/companies/${companyId}`, payload);
  }
}
