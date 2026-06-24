import { Injectable, inject } from '@angular/core';
import { forkJoin, Observable, Subject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { ApiService } from '../../core/services/api.service';
import { Company, PaginatedResponse, User } from '../../core/models';
import {
  CreateBatchPayload,
  CreateChipPayload,
  CreateQcPayload,
  ManufacturerAnalyticsReport,
  ManufacturerBatch,
  ManufacturerChip,
  ManufacturerCollaborationHub,
  ManufacturerCompanyProfile,
  ManufacturerCompanyUpdatePayload,
  ManufacturerContract,
  ManufacturerDepartment,
  ManufacturerDashboardMetrics,
  ManufacturerDocument,
  ManufacturerEvent,
  ManufacturerFeasibility,
  ManufacturerInventoryRecord,
  ManufacturerMessage,
  ManufacturerMessageBootstrap,
  ManufacturerMessageParticipant,
  ManufacturerNotification,
  ManufacturerPasswordPayload,
  ManufacturerProfileUpdate,
  ManufacturerProfileUpdatePayload,
  ManufacturerQcReport,
  ManufacturerQuotation,
  ManufacturerRequirement,
  ManufacturerRfq,
  ManufacturerRole,
  ManufacturerTableQuery,
  ManufacturerUserPayload,
  UpdateChipPayload
} from './manufacturer.models';

@Injectable({ providedIn: 'root' })
export class ManufacturerService {
  private api = inject(ApiService);
  private readonly rfqUpdatesSubject = new Subject<void>();
  readonly rfqUpdates$ = this.rfqUpdatesSubject.asObservable();

  getChips(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerChip>> {
    return this.api.get('/chips/paged', this.toParams(query));
  }

  getChip(chipId: string): Observable<ManufacturerChip> {
    return this.api.get(`/chips/${chipId}`);
  }

  searchChips(keyword: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerChip>> {
    return this.api.get('/chips/search', { keyword, page, size });
  }

  getActiveChips(): Observable<ManufacturerChip[]> {
    return this.api.get('/chips/active');
  }

  getChipsByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerChip>> {
    return this.api.get(`/chips/company/${companyId}`, { page, size });
  }

  createChip(payload: CreateChipPayload): Observable<ManufacturerChip> {
    return this.api.post('/chips', payload);
  }

  updateChip(chipId: string, payload: UpdateChipPayload): Observable<ManufacturerChip> {
    return this.api.put(`/chips/${chipId}`, payload);
  }

  deleteChip(chipId: string): Observable<void> {
    return this.api.delete(`/chips/${chipId}`);
  }

  getBatches(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerBatch>> {
    return this.api.get('/batches/paged', this.toParams(query));
  }

  getBatch(batchId: string): Observable<ManufacturerBatch> {
    return this.api.get(`/batches/${batchId}`);
  }

  getBatchesByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerBatch>> {
    return this.api.get(`/batches/company/${companyId}`, { page, size });
  }

  createBatch(payload: CreateBatchPayload): Observable<ManufacturerBatch> {
    return this.api.post('/batches', payload);
  }

  updateBatch(batchId: string, payload: { quantity: number; progressPercentage: number; status: string }): Observable<ManufacturerBatch> {
    return this.api.put(`/batches/${batchId}`, payload);
  }

  startBatch(batchId: string): Observable<ManufacturerBatch> {
    return this.api.put(`/batches/${batchId}/start`, {});
  }

  completeBatch(batchId: string): Observable<ManufacturerBatch> {
    return this.api.put(`/batches/${batchId}/complete`, {});
  }

  getEventsByBatch(batchId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerEvent>> {
    return this.api.get(`/production-events/batch/${batchId}`, { page, size });
  }

  getQcReports(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerQcReport>> {
    return this.api.get('/qc-reports/paged', this.toParams(query));
  }

  getQcReportsByBatch(batchId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerQcReport>> {
    return this.api.get(`/qc-reports/batch/${batchId}`, { page, size });
  }

  createQcReport(payload: CreateQcPayload): Observable<ManufacturerQcReport> {
    return this.api.post('/qc-reports', payload);
  }

  passQcReport(qcReportId: string): Observable<ManufacturerQcReport> {
    return this.api.put(`/qc-reports/${qcReportId}/pass`, {});
  }

  failQcReport(qcReportId: string): Observable<ManufacturerQcReport> {
    return this.api.put(`/qc-reports/${qcReportId}/fail`, {});
  }

  retestQcReport(qcReportId: string): Observable<ManufacturerQcReport> {
    return this.api.put(`/qc-reports/${qcReportId}/retest`, {});
  }

  getRfqs(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerRfq>> {
    return this.api.get('/rfqs/paged', this.toParams(query));
  }

  getRequirement(requirementId: string): Observable<ManufacturerRequirement> {
    return this.api.get(`/requirements/${requirementId}`);
  }

  searchRfqs(keyword: string, status?: string): Observable<ManufacturerRfq[]> {
    const params: Record<string, string> = { keyword };
    if (status) {
      params['status'] = status;
    }
    return this.api.get('/rfqs/search', params);
  }

  getRfqResponses(rfqId: string): Observable<ManufacturerQuotation[]> {
    return this.api.get(`/quotations/rfq/${rfqId}`);
  }

  getQuotations(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerQuotation>> {
    return this.api.get('/quotations/paged', this.toParams(query));
  }

  createQuotation(payload: { rfqId: string; quotedBy: string; quotedPrice: number; estimatedDelivery: string; remarks: string }): Observable<ManufacturerQuotation> {
    return this.api.post('/quotations', payload);
  }

  updateQuotation(quotationId: string, payload: { quotedPrice: number; estimatedDelivery: string; remarks: string; status?: string }): Observable<ManufacturerQuotation> {
    return this.api.put(`/quotations/${quotationId}`, payload);
  }

  updateRfq(rfqId: string, payload: { rfqType: string; priority: string; status?: string }): Observable<ManufacturerRfq> {
    return this.api.put<ManufacturerRfq>(`/rfqs/${rfqId}`, payload).pipe(tap(() => this.rfqUpdatesSubject.next()));
  }

  submitQuotation(quotationId: string): Observable<ManufacturerQuotation> {
    return this.api.put(`/quotations/${quotationId}/submit`, {});
  }

  getContracts(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerContract>> {
    return this.api.get('/contracts/paged', this.toParams(query));
  }

  approveContract(contractId: string): Observable<ManufacturerContract> {
    return this.api.put(`/contracts/${contractId}/approve`, {});
  }

  completeContract(contractId: string): Observable<ManufacturerContract> {
    return this.api.put(`/contracts/${contractId}/complete`, {});
  }

  terminateContract(contractId: string): Observable<ManufacturerContract> {
    return this.api.put(`/contracts/${contractId}/terminate`, {});
  }

  getContractsByRfq(rfqId: string): Observable<ManufacturerContract[]> {
    return this.api.get(`/contracts/rfq/${rfqId}`);
  }

  getInventory(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerInventoryRecord>> {
    return this.api.get('/inventory/paged', this.toParams(query));
  }

  getInventoryByChip(chipId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerInventoryRecord>> {
    return this.api.get(`/inventory/chip/${chipId}`, { page, size });
  }

  getMessages(page: number, size: number): Observable<PaginatedResponse<ManufacturerMessage>> {
    return this.api.get('/messages/paged', { page, size, sort: 'sentAt,desc' });
  }

  getMessagesByEntity(entityType: string, entityId: string): Observable<ManufacturerMessage[]> {
    return this.api.get(`/messages/entity/${entityType}/${entityId}`);
  }

  getDocuments(entityType: string, entityId: string): Observable<ManufacturerDocument[]> {
    return this.api.get(`/documents/entity/${entityType}/${entityId}`);
  }

  uploadDocument(file: File, entityType: string, entityId: string, uploadedBy: string): Observable<ManufacturerDocument> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('entityType', entityType);
    formData.append('entityId', entityId);
    formData.append('uploadedBy', uploadedBy);
    return this.api.post('/documents/upload', formData);
  }

  getCollaborationHubsByCompany(companyId: string): Observable<ManufacturerCollaborationHub[]> {
    return this.api.get(`/collaboration-hubs/company/${companyId}`);
  }

  updateCollaborationHub(
    collaborationId: string,
    payload: { ndaStatus?: string; secureFilePath?: string; communicationNotes?: string; collaborationStatus?: string }
  ): Observable<ManufacturerCollaborationHub> {
    return this.api.put(`/collaboration-hubs/${collaborationId}`, payload);
  }

  sendMessage(payload: { senderId: string; receiverId: string; relatedEntityType: string; relatedEntityId: string; messageText: string }): Observable<ManufacturerMessage> {
    return this.api.post('/messages', payload);
  }

  getMessageParticipants(): Observable<ManufacturerMessageParticipant[]> {
    return this.api.get('/messages/participants');
  }

  getMessageBootstrap(participantId: string): Observable<ManufacturerMessageBootstrap> {
    return this.api.get('/messages/bootstrap', { participantId });
  }

  getNotifications(page: number, size: number): Observable<PaginatedResponse<ManufacturerNotification>> {
    return this.api.get('/notifications/paged', { page, size, sort: 'createdAt,desc' });
  }

  getAllNotifications(): Observable<ManufacturerNotification[]> {
    return this.api.get('/notifications');
  }

  markNotificationAsRead(notificationId: string): Observable<ManufacturerNotification> {
    return this.api.put(`/notifications/${notificationId}/read`, {});
  }

  getCompany(companyId: string): Observable<ManufacturerCompanyProfile> {
    return this.api.get(`/companies/${companyId}`);
  }

  updateCompany(companyId: string, payload: ManufacturerCompanyUpdatePayload): Observable<ManufacturerCompanyProfile> {
    return this.api.put(`/companies/${companyId}`, payload);
  }

  getCompaniesByType(page: number, size: number): Observable<PaginatedResponse<Company>> {
    return this.api.get('/companies/filter/type', { companyType: 'MANUFACTURER', page, size });
  }

  getFeasibility(query: ManufacturerTableQuery): Observable<PaginatedResponse<ManufacturerFeasibility>> {
    return this.api.get('/feasibility-analyses/paged', this.toParams(query));
  }

  updateFeasibilityStatus(
    feasibilityId: string,
    payload: { feasibilityStatus: string; estimatedCost?: number; estimatedDurationDays?: number; remarks?: string }
  ): Observable<ManufacturerFeasibility> {
    return this.api.put(`/feasibility-analyses/${feasibilityId}`, payload);
  }

  createFeasibilityAnalysis(payload: {
    requirementId: string;
    analystId: string;
    remarks?: string;
    estimatedCost?: number;
    estimatedDurationDays?: number;
    feasibilityStatus: string;
  }): Observable<ManufacturerFeasibility> {
    return this.api.post('/feasibility-analyses', payload);
  }

  getAnalyticsReports(page: number, size: number): Observable<PaginatedResponse<ManufacturerAnalyticsReport>> {
    return this.api.get('/analytics-reports/paged', { page, size, sort: 'generatedAt,desc' });
  }

  deleteAnalyticsReport(analyticsId: string): Observable<void> {
    return this.api.delete(`/analytics-reports/${analyticsId}`);
  }

  getUsers(page: number, size: number, sort: string, companyId?: string, roleName?: string): Observable<PaginatedResponse<User>> {
    const params: Record<string, string | number> = { page, size, sort };
    if (companyId) {
      params['companyId'] = companyId;
    }
    if (roleName) {
      params['roleName'] = roleName;
    }
    return this.api.get('/users/paged', params);
  }

  createUser(payload: ManufacturerUserPayload): Observable<User> {
    return this.api.post('/users', payload);
  }

  updateUser(userId: string, payload: ManufacturerUserPayload): Observable<User> {
    return this.api.put(`/users/${userId}`, payload);
  }

  deleteUser(userId: string): Observable<void> {
    return this.api.delete(`/users/${userId}`);
  }

  getRoles(): Observable<ManufacturerRole[]> {
    return this.api.get('/roles');
  }

  getDepartmentsByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<ManufacturerDepartment>> {
    return this.api.get(`/departments/company/${companyId}`, { page, size });
  }

  createDepartment(payload: { companyId: string; departmentName: string; description?: string }): Observable<ManufacturerDepartment> {
    return this.api.post('/departments', payload);
  }

  getDashboardMetrics(): Observable<ManufacturerDashboardMetrics> {
    return forkJoin({
      chips: this.getChips({ page: 0, size: 100, sortBy: 'chipName', direction: 'asc' }),
      batches: this.getBatches({ page: 0, size: 100, sortBy: 'batchCode', direction: 'desc' }),
      rfqs: this.getRfqs({ page: 0, size: 100, sortBy: 'rfqId', direction: 'desc' }),
      qcReports: this.getQcReports({ page: 0, size: 100, sortBy: 'qcReportId', direction: 'desc' }),
      notifications: this.getNotifications(0, 100)
    });
  }

  updateProfile(userId: string, payload: ManufacturerProfileUpdate | ManufacturerProfileUpdatePayload): Observable<User> {
    return this.api.put(`/users/${userId}`, payload);
  }

  updateMyProfile(payload: ManufacturerProfileUpdatePayload): Observable<User> {
    return this.api.put('/users/me', payload);
  }

  changePassword(userId: string, payload: ManufacturerPasswordPayload): Observable<void> {
    return this.api.put(`/users/${userId}/change-password`, payload);
  }

  private toParams(query: ManufacturerTableQuery) {
    const params: Record<string, string | number> = {
      page: query.page,
      size: query.size,
      sortBy: query.sortBy,
      direction: query.direction
    };
    if (query.keyword) {
      params['keyword'] = query.keyword;
    }
    return params;
  }
}
