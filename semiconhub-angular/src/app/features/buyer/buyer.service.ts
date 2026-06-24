import { Injectable, inject } from '@angular/core';
import { forkJoin, map, Observable } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { PaginatedResponse, User } from '../../core/models';
import {
  BuyerAnalyticsReport,
  BuyerCollaborationHub,
  BuyerCompany,
  BuyerDocument,
  BuyerDashboardMetrics,
  BuyerFeasibility,
  BuyerMessage,
  BuyerMessageBootstrap,
  BuyerMessageParticipant,
  BuyerNotification,
  BuyerOrder,
  BuyerOrderPayload,
  BuyerOrderTracking,
  BuyerProject,
  BuyerProjectDetail,
  BuyerProposal,
  BuyerStatusHistory,
  BuyerTableQuery,
  ChangePasswordPayload,
  ChipMarketplaceItem,
  Contract,
  ContractPayload,
  InventoryMarketplaceItem,
  BuyerCollaborationHubPayload,
  BuyerChip,
  MessagePayload,
  Quotation,
  Requirement,
  RequirementPayload,
  Rfq,
  RfqPayload
} from './buyer.models';

@Injectable({ providedIn: 'root' })
export class BuyerService {
  private api = inject(ApiService);

  getMarketplace(_query: BuyerTableQuery & { chipType?: string }): Observable<PaginatedResponse<ChipMarketplaceItem>> {
    return forkJoin({
      inventory: this.api.get<PaginatedResponse<InventoryMarketplaceItem>>('/inventory/paged', {
        page: 0,
        size: 500,
        sortBy: 'inventoryId',
        direction: 'desc'
      }),
      manufacturerChips: this.api.get<PaginatedResponse<BuyerChip>>('/chips/marketplace', {
        page: 0,
        size: 500
      })
    }).pipe(
      map(({ inventory, manufacturerChips }) => {
        const inventoryItems = (inventory.content ?? []).map((item) => this.mapInventoryToMarketplaceItem(item));
        const chipItems = (manufacturerChips.content ?? []).map((item) => this.mapChipToMarketplaceItem(item));

        return {
          ...inventory,
          content: [...chipItems, ...inventoryItems],
          totalElements: (manufacturerChips.totalElements ?? chipItems.length) + (inventory.totalElements ?? inventoryItems.length),
          totalPages: Math.max(manufacturerChips.totalPages ?? 0, inventory.totalPages ?? 0)
        };
      })
    );
  }

  getRequirements(query: BuyerTableQuery): Observable<PaginatedResponse<Requirement>> {
    return this.api.get<PaginatedResponse<Requirement>>(query.keyword ? '/requirements/search' : '/requirements/paged', this.toParams(query));
  }

  getRequirementsByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<Requirement>> {
    return this.api.get<PaginatedResponse<Requirement>>(`/requirements/company/${companyId}`, { page, size });
  }

  createRequirement(payload: RequirementPayload): Observable<Requirement> {
    return this.api.post('/requirements', payload);
  }

  saveDraftRequirement(payload: RequirementPayload): Observable<Requirement> {
    return this.api.post('/requirements/draft', payload);
  }

  updateRequirement(requirementId: string, payload: Partial<RequirementPayload> & { status?: string }): Observable<Requirement> {
    return this.api.put(`/requirements/${requirementId}`, payload);
  }

  submitRequirement(requirementId: string): Observable<Requirement> {
    return this.api.put(`/requirements/${requirementId}/submit`, {});
  }

  deleteRequirement(requirementId: string): Observable<void> {
    return this.api.delete(`/requirements/${requirementId}`);
  }

  getRfqs(query: BuyerTableQuery): Observable<PaginatedResponse<Rfq>> {
    return this.api.get<PaginatedResponse<Rfq>>('/rfqs/paged', this.toParams(query));
  }

  createRfq(payload: RfqPayload): Observable<Rfq> {
    return this.api.post('/rfqs', payload);
  }

  updateRfq(rfqId: string, payload: { requirementId?: string; rfqType: string; priority: string; status?: string }): Observable<Rfq> {
    return this.api.put(`/rfqs/${rfqId}`, payload);
  }

  submitRfq(rfqId: string): Observable<Rfq> {
    return this.api.put(`/rfqs/${rfqId}/submit`, {});
  }

  cancelRfq(rfqId: string): Observable<Rfq> {
    return this.api.put(`/rfqs/${rfqId}/cancel`, {});
  }

  deleteRfq(rfqId: string): Observable<void> {
    return this.api.delete(`/rfqs/${rfqId}`);
  }

  getQuotations(query: BuyerTableQuery): Observable<PaginatedResponse<Quotation>> {
    return this.api.get<PaginatedResponse<Quotation>>('/quotations/paged', this.toParams(query));
  }

  getQuotationById(quotationId: string): Observable<Quotation> {
    return this.api.get<Quotation>(`/quotations/${quotationId}`);
  }

  approveQuotation(quotationId: string): Observable<Quotation> {
    return this.api.put(`/quotations/${quotationId}/approve`, {});
  }

  rejectQuotation(quotationId: string): Observable<Quotation> {
    return this.api.put(`/quotations/${quotationId}/reject`, {});
  }

  updateQuotation(quotationId: string, payload: { quotedPrice: number; estimatedDelivery: string; remarks: string; status?: string }): Observable<Quotation> {
    return this.api.put(`/quotations/${quotationId}`, payload);
  }

  getContracts(query: BuyerTableQuery): Observable<PaginatedResponse<Contract>> {
    return this.api.get<PaginatedResponse<Contract>>('/contracts/paged', this.toParams(query));
  }

  createContract(payload: ContractPayload): Observable<Contract> {
    return this.api.post<Contract>('/contracts', payload);
  }

  updateContract(contractId: string, payload: ContractPayload): Observable<Contract> {
    return this.api.put(`/contracts/${contractId}`, payload);
  }

  approveContract(contractId: string): Observable<Contract> {
    return this.api.put(`/contracts/${contractId}/approve`, {});
  }

  completeContract(contractId: string): Observable<Contract> {
    return this.api.put(`/contracts/${contractId}/complete`, {});
  }

  terminateContract(contractId: string): Observable<Contract> {
    return this.api.put(`/contracts/${contractId}/terminate`, {});
  }

  getMessages(page: number, size: number): Observable<PaginatedResponse<BuyerMessage>> {
    return this.api.get<PaginatedResponse<BuyerMessage>>('/messages/paged', { page, size, sort: 'sentAt,desc' });
  }

  getMessageParticipants(): Observable<BuyerMessageParticipant[]> {
    return this.api.get<BuyerMessageParticipant[]>('/messages/participants');
  }

  getMessageBootstrap(participantId: string): Observable<BuyerMessageBootstrap> {
    return this.api.get<BuyerMessageBootstrap>('/messages/bootstrap', { participantId });
  }

  getMessagesByEntity(entityType: string, entityId: string): Observable<BuyerMessage[]> {
    return this.api.get<BuyerMessage[]>(`/messages/entity/${entityType}/${entityId}`);
  }

  sendMessage(payload: MessagePayload): Observable<BuyerMessage> {
    return this.api.post('/messages', payload);
  }

  getNotifications(page: number, size: number): Observable<PaginatedResponse<BuyerNotification>> {
    return this.api.get<PaginatedResponse<BuyerNotification>>('/notifications/paged', { page, size, sort: 'createdAt,desc' });
  }

  getOrders(query: BuyerTableQuery): Observable<PaginatedResponse<BuyerOrder>> {
    return this.api.get<PaginatedResponse<BuyerOrder>>('/orders/paged', this.toParams(query));
  }

  createOrder(payload: BuyerOrderPayload): Observable<BuyerOrder> {
    return this.api.post<BuyerOrder>('/orders', payload);
  }

  getOrderTracking(orderId: string): Observable<BuyerOrderTracking[]> {
    return this.api.get<BuyerOrderTracking[]>(`/orders/${orderId}/tracking`);
  }

  markNotificationAsRead(notificationId: string): Observable<BuyerNotification> {
    return this.api.put(`/notifications/${notificationId}/read`, {});
  }

  updateProfile(userId: string, payload: Partial<User>): Observable<User> {
    return this.api.put(`/users/${userId}`, payload);
  }

  getUsers(page: number, size: number, sort: string, companyId?: string): Observable<PaginatedResponse<User>> {
    const params: Record<string, string | number> = { page, size, sort };
    if (companyId) {
      params['companyId'] = companyId;
    }
    return this.api.get<PaginatedResponse<User>>('/users/paged', params);
  }

  changePassword(userId: string, payload: ChangePasswordPayload): Observable<void> {
    return this.api.put(`/users/${userId}/change-password`, payload);
  }

  getCompanies(query: BuyerTableQuery): Observable<PaginatedResponse<BuyerCompany>> {
    return this.api.get<PaginatedResponse<BuyerCompany>>('/companies/paged', this.toParams(query));
  }

  searchCompanies(keyword: string, page: number, size: number): Observable<PaginatedResponse<BuyerCompany>> {
    return this.api.get<PaginatedResponse<BuyerCompany>>('/companies/search', { keyword, page, size });
  }

  getCompaniesByType(companyType: string, page: number, size: number): Observable<PaginatedResponse<BuyerCompany>> {
    return this.api.get<PaginatedResponse<BuyerCompany>>('/companies/filter/type', { companyType, page, size });
  }

  getChipsByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<BuyerChip>> {
    return this.api.get<PaginatedResponse<BuyerChip>>(`/chips/company/${companyId}`, { page, size });
  }

  getCompany(companyId: string): Observable<BuyerCompany> {
    return this.api.get<BuyerCompany>(`/companies/${companyId}`);
  }

  updateCompany(companyId: string, payload: Partial<BuyerCompany>): Observable<BuyerCompany> {
    return this.api.put<BuyerCompany>(`/companies/${companyId}`, payload);
  }

  getDocuments(entityType: string, entityId: string): Observable<BuyerDocument[]> {
    return this.api.get<BuyerDocument[]>(`/documents/entity/${entityType}/${entityId}`);
  }

  uploadDocument(file: File, entityType: string, entityId: string, uploadedBy: string): Observable<BuyerDocument> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('entityType', entityType);
    formData.append('entityId', entityId);
    formData.append('uploadedBy', uploadedBy);
    return this.api.post<BuyerDocument>('/documents/upload', formData);
  }

  getStatusHistory(entityType: string, entityId: string): Observable<BuyerStatusHistory[]> {
    return this.api.get<BuyerStatusHistory[]>(`/status-history/entity/${entityType}/${entityId}`);
  }

  getFeasibilityPage(query: BuyerTableQuery): Observable<PaginatedResponse<BuyerFeasibility>> {
    return this.api.get<PaginatedResponse<BuyerFeasibility>>('/feasibility-analyses/paged', this.toParams(query));
  }

  getFeasibilityByRequirement(requirementId: string): Observable<BuyerFeasibility> {
    return this.api.get<BuyerFeasibility>(`/feasibility-analyses/requirement/${requirementId}`);
  }

  getCollaborationHubsByCompany(companyId: string): Observable<BuyerCollaborationHub[]> {
    return this.api.get<BuyerCollaborationHub[]>(`/collaboration-hubs/company/${companyId}`);
  }

  getCollaborationHubById(collaborationId: string): Observable<BuyerCollaborationHub> {
    return this.api.get<BuyerCollaborationHub>(`/collaboration-hubs/${collaborationId}`);
  }

  getCollaborationHubs(): Observable<BuyerCollaborationHub[]> {
    return this.api.get<BuyerCollaborationHub[]>('/collaboration-hubs');
  }

  createCollaborationHub(payload: BuyerCollaborationHubPayload): Observable<BuyerCollaborationHub> {
    return this.api.post<BuyerCollaborationHub>('/collaboration-hubs', payload);
  }

  updateCollaborationHub(collaborationId: string, payload: Partial<BuyerCollaborationHubPayload>): Observable<BuyerCollaborationHub> {
    return this.api.put<BuyerCollaborationHub>(`/collaboration-hubs/${collaborationId}`, payload);
  }

  getProjects(query: BuyerTableQuery): Observable<PaginatedResponse<BuyerProject>> {
    return this.api.get<PaginatedResponse<BuyerProject>>('/projects/paged', this.toParams(query));
  }

  getProjectById(projectId: string): Observable<BuyerProjectDetail> {
    return this.api.get<BuyerProjectDetail>(`/projects/${projectId}`);
  }

  getProposalById(proposalId: string): Observable<BuyerProposal> {
    return this.api.get<BuyerProposal>(`/proposals/${proposalId}`);
  }

  getDesignCompanies(page: number, size: number): Observable<PaginatedResponse<BuyerCompany>> {
    return this.api.get<PaginatedResponse<BuyerCompany>>('/companies/filter/type', { companyType: 'DESIGN_HOUSE', page, size });
  }

  getAnalyticsReports(page: number, size: number): Observable<PaginatedResponse<BuyerAnalyticsReport>> {
    return this.api.get<PaginatedResponse<BuyerAnalyticsReport>>('/analytics-reports/paged', { page, size, sort: 'generatedAt,desc' });
  }

  getRequirement(requirementId: string): Observable<Requirement> {
    return this.api.get<Requirement>(`/requirements/${requirementId}`);
  }

  getRfq(rfqId: string): Observable<Rfq> {
    return this.api.get<Rfq>(`/rfqs/${rfqId}`);
  }

  getRfqStatus(rfqId: string): Observable<string> {
    return this.api.get<string>(`/rfqs/${rfqId}/status`);
  }

  getRfqResponses(rfqId: string): Observable<Quotation[]> {
    return this.api.get<Quotation[]>(`/rfqs/${rfqId}/responses`);
  }

  getQuotationByRfq(rfqId: string): Observable<Quotation[]> {
    return this.api.get<Quotation[]>(`/quotations/rfq/${rfqId}`);
  }

  getContractsByRfq(rfqId: string): Observable<Contract[]> {
    return this.api.get<Contract[]>(`/contracts/rfq/${rfqId}`);
  }

  getDashboardMetrics(): Observable<BuyerDashboardMetrics> {
    return forkJoin({
      rfqPage: this.getRfqs({ page: 0, size: 5, sortBy: 'rfqId', direction: 'desc' }),
      quotationPage: this.getQuotations({ page: 0, size: 5, sortBy: 'quotationId', direction: 'desc' }),
      contractPage: this.getContracts({ page: 0, size: 5, sortBy: 'contractId', direction: 'desc' }),
      notificationPage: this.getNotifications(0, 5)
    });
  }

  private toParams(query: BuyerTableQuery, extra: Partial<Record<'keyword' | 'chipType', string>> = {}) {
    const params: Record<string, string | number> = {
      page: query.page,
      size: query.size,
      sortBy: query.sortBy,
      direction: query.direction
    };

    if (query.keyword) {
      params['keyword'] = query.keyword;
    }
    if (extra.chipType) {
      params['chipType'] = extra.chipType;
    }
    return params;
  }

  private mapChipToMarketplaceItem(item: BuyerChip): ChipMarketplaceItem {
    const available = Number(item.stockQuantity ?? 0) > 0;
    return {
      chipId: item.chipId,
      manufacturerCompanyId: item.manufacturerCompanyId,
      manufacturerCompanyName: item.manufacturerCompanyName,
      supplierCompanyId: item.manufacturerCompanyId,
      supplierCompanyName: item.manufacturerCompanyName,
      supplierType: 'MANUFACTURER',
      chipName: item.chipName,
      chipType: item.chipType,
      technologyNode: item.technologyNode,
      voltage: item.voltage,
      packageType: item.packageType,
      stockQuantity: Number(item.stockQuantity ?? 0),
      moq: Number(item.moq ?? 1),
      leadTime: item.leadTime,
      price: Number(item.price ?? 0),
      status: available ? 'AVAILABLE' : 'OUT_OF_STOCK'
    };
  }

  private mapInventoryToMarketplaceItem(item: InventoryMarketplaceItem): ChipMarketplaceItem {
    return {
      inventoryId: item.inventoryId,
      chipId: item.chipId,
      manufacturerCompanyId: item.distributorCompanyId,
      manufacturerCompanyName: item.distributorCompanyName,
      supplierCompanyId: item.distributorCompanyId,
      supplierCompanyName: item.distributorCompanyName,
      supplierType: 'DISTRIBUTOR',
      chipName: item.chipName,
      chipType: 'Distributor Stock',
      technologyNode: '',
      voltage: '',
      packageType: '',
      stockQuantity: Number(item.quantity ?? 0),
      moq: 1,
      leadTime: 'Ready stock',
      price: Number(item.unitPrice ?? 0),
      status: item.inventoryStatus || (Number(item.quantity ?? 0) > 0 ? 'AVAILABLE' : 'OUT_OF_STOCK'),
      warehouseLocation: item.warehouseLocation,
      imageUrl: item.imageUrl
    };
  }
}
