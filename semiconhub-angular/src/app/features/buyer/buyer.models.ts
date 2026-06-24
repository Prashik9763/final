import { PaginatedResponse } from '../../core/models';

export type BuyerSortDirection = 'asc' | 'desc';

export interface BuyerTableQuery {
  page: number;
  size: number;
  sortBy: string;
  direction: BuyerSortDirection;
  keyword?: string;
}

export interface ChipMarketplaceItem {
  inventoryId?: string;
  chipId: string;
  manufacturerCompanyId: string;
  manufacturerCompanyName: string;
  supplierCompanyId?: string;
  supplierCompanyName?: string;
  supplierType?: 'MANUFACTURER' | 'DISTRIBUTOR';
  chipName: string;
  chipType: string;
  technologyNode: string;
  voltage: string;
  packageType: string;
  stockQuantity: number;
  moq: number;
  leadTime: string;
  price: number;
  status: string;
  warehouseLocation?: string;
  imageUrl?: string;
}

export interface InventoryMarketplaceItem {
  inventoryId: string;
  distributorCompanyId: string;
  distributorCompanyName: string;
  chipId: string;
  chipName: string;
  warehouseLocation: string;
  quantity: number;
  unitPrice: number;
  inventoryStatus: string;
  imageUrl?: string;
}
export interface BuyerChip {
  chipId: string;
  manufacturerCompanyId: string;
  manufacturerCompanyName: string;
  chipName: string;
  chipType: string;
  technologyNode: string;
  voltage: string;
  packageType: string;
  stockQuantity: number;
  moq: number;
  leadTime: string;
  price: number;
  status?: string;
}

export interface Requirement {
  requirementId: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  createdBy: string;
  createdByName: string;
  title: string;
  requirementType: string;
  chipCategory: string;
  quantity: number;
  budget: number;
  currency?: string;
  expectedTimeline: string;
  technicalSpecifications: string;
  additionalNotes?: string;
  status: string;
}

export interface RequirementPayload {
  buyerCompanyId: string;
  createdBy: string;
  title: string;
  requirementType: string;
  chipCategory: string;
  quantity: number;
  budget: number;
  currency?: string;
  expectedTimeline: string;
  technicalSpecifications: string;
  additionalNotes?: string;
  designCompanyId?: string;
  requestNote?: string;
  attachmentName?: string;
}

export interface Rfq {
  rfqId: string;
  requirementId: string;
  requirementTitle: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  supplierCompanyId: string;
  supplierCompanyName: string;
  rfqType: string;
  priority: string;
  chipName?: string;
  quantity?: number;
  leadTime?: string;
  technicalRequirements?: string;
  additionalNotes?: string;
  budget?: number;
  currency?: string;
  attachmentName?: string;
  status: string;
}

export interface RfqPayload {
  requirementId: string;
  buyerCompanyId: string;
  supplierCompanyId: string;
  rfqType: string;
  priority: string;
  chipName?: string;
  quantity?: number;
  leadTime?: string;
  technicalRequirements?: string;
  additionalNotes?: string;
  budget?: number;
  currency?: string;
  attachmentName?: string;
}

export interface Quotation {
  quotationId: string;
  rfqId: string;
  quotedBy: string;
  quotedByName: string;
  quotedPrice: number;
  estimatedDelivery: string;
  remarks: string;
  status: string;
}

export interface Contract {
  contractId: string;
  contractNumber: string;
  rfqId?: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  supplierCompanyId: string;
  supplierCompanyName: string;
  contractStatus: string;
  contractDocument?: string;
  startDate: string;
  endDate: string;
}

export interface ContractPayload {
  rfqId?: string;
  buyerCompanyId: string;
  supplierCompanyId: string;
  contractStatus: string;
  startDate?: string;
  endDate?: string;
}

export interface BuyerMessage {
  messageId: string;
  senderId: string;
  senderName: string;
  receiverId: string;
  receiverName: string;
  relatedEntityType: string;
  relatedEntityId: string;
  messageText: string;
  attachmentName?: string;
  attachmentType?: string;
  attachmentUrl?: string;
  read?: boolean;
  sentAt: string;
}

export interface BuyerMessageParticipant {
  userId: string;
  userName: string;
  roleName?: string;
  companyId?: string;
  companyName?: string;
  relatedEntityType: string;
  relatedEntityId: string;
  relatedEntityName?: string;
  existingConversation: boolean;
}

export interface BuyerMessageContext {
  relatedEntityType: string;
  relatedEntityId: string;
  relatedEntityName?: string;
  scopeLabel?: string;
}

export interface BuyerMessageBootstrap {
  participant: BuyerMessageParticipant;
  collaborationContext: BuyerMessageContext;
  existingConversation: boolean;
  messages: BuyerMessage[];
}

export interface MessagePayload {
  senderId: string;
  receiverId: string;
  relatedEntityType: string;
  relatedEntityId: string;
  messageText: string;
  attachmentName?: string;
  attachmentType?: string;
  attachmentUrl?: string;
}

export interface BuyerConversation {
  participantUserId: string;
  participantName: string;
  companyId: string;
  companyName: string;
  companyType: 'MANUFACTURER' | 'DISTRIBUTOR';
  contractId?: string;
  contractNumber?: string;
  rfqId?: string;
  status: string;
  unreadCount: number;
  lastMessageTimestamp?: string;
  online: boolean;
  relatedEntityType: 'RFQ' | 'CONTRACT';
  relatedEntityId: string;
}

export interface BuyerNotification {
  notificationId: string;
  userId: string;
  userName: string;
  title: string;
  description: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
}

export interface BuyerOrder {
  orderId: string;
  orderNumber: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  distributorCompanyId: string;
  distributorCompanyName: string;
  inventoryId: string;
  chipId: string;
  chipName: string;
  chipType: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
  currentStatus: 'ORDER_RECEIVED' | 'PROCESSING' | 'PACKED' | 'DISPATCHED' | 'OUT_FOR_DELIVERY' | 'DELIVERED' | 'CANCELLED';
  trackingNumber?: string;
  logisticsPartner?: string;
  trackingUrl?: string;
  shippingNotes?: string;
  latestTrackingStatus?: string;
  latestTrackingLocation?: string;
  latestTrackingNotes?: string;
  latestTrackingAt?: string;
  orderDate: string;
  lastUpdatedAt?: string;
  deliveredAt?: string;
}

export interface BuyerOrderTracking {
  trackingUpdateId: string;
  orderId: string;
  trackingStatus: string;
  location?: string;
  trackingNumber?: string;
  logisticsPartner?: string;
  notes?: string;
  updatedBy?: string;
  updatedByName?: string;
  updatedAt: string;
}

export interface BuyerOrderPayload {
  inventoryId: string;
  quantity: number;
  shippingAddress: string;
}

export interface ChangePasswordPayload {
  currentPassword: string;
  newPassword: string;
}

export interface BuyerCompany {
  companyId: string;
  companyName: string;
  companyType: string;
  industry: string;
  gstNumber: string;
  email: string;
  contactNumber: string;
  address: string;
  country: string;
  status: string;
}

export interface BuyerDocument {
  documentId: string;
  uploadedBy: string;
  uploadedByName: string;
  entityType: string;
  entityId: string;
  documentName: string;
  filePath: string;
  uploadedAt: string;
}

export interface BuyerStatusHistory {
  historyId: string;
  entityType: string;
  entityId: string;
  oldStatus: string;
  newStatus: string;
  updatedBy: string;
  updatedByName: string;
  updatedAt: string;
}

export interface BuyerFeasibility {
  feasibilityId: string;
  requirementId: string;
  requirementTitle: string;
  analystId: string;
  analystName: string;
  feasibilityStatus: string;
  estimatedCost: number;
  estimatedDurationDays: number;
  remarks: string;
}

export interface BuyerCollaborationHub {
  collaborationId: string;
  projectId: string;
  projectName: string;
  manufacturerCompanyId: string;
  manufacturerCompanyName: string;
  requestTitle?: string;
  quantity?: number;
  leadTime?: string;
  technicalRequirements?: string;
  additionalNotes?: string;
  requestNote?: string;
  attachmentName?: string;
  ndaStatus: string;
  secureFilePath: string;
  communicationNotes: string;
  collaborationStatus: string;
}

export interface BuyerCollaborationHubPayload {
  projectId: string;
  manufacturerCompanyId: string;
  requestTitle?: string;
  quantity?: number;
  leadTime?: string;
  technicalRequirements?: string;
  additionalNotes?: string;
  requestNote?: string;
  attachmentName?: string;
  ndaStatus: string;
  secureFilePath?: string;
  communicationNotes?: string;
  collaborationStatus: string;
}

export interface BuyerAnalyticsReport {
  analyticsId: string;
  companyId: string;
  companyName: string;
  reportType: string;
  metricValue: string;
  generatedAt: string;
}

export interface BuyerProject {
  projectId: string;
  proposalId: string;
  proposalTitle: string;
  projectName: string;
  projectDescription: string;
  startDate: string;
  endDate: string;
  projectStatus: string;
}

export interface BuyerProjectDetail extends BuyerProject {
  coordinatorId?: string;
  coordinatorName?: string;
}

export interface BuyerProposal {
  proposalId: string;
  feasibilityId: string;
  designerId: string;
  designerName: string;
  proposalTitle: string;
  proposalDescription: string;
  estimatedBudget: number;
  proposalStatus: string;
}

export interface BuyerCustomDesignWorkflowState {
  collaborationId: string;
  projectId: string;
  projectName: string;
  proposalId?: string;
  proposalTitle?: string;
  designerName?: string;
  requestNotes?: string;
  ndaStatus: string;
  collaborationStatus: string;
  secureFilePath?: string;
}

export interface BuyerDashboardMetrics {
  rfqPage: PaginatedResponse<Rfq>;
  quotationPage: PaginatedResponse<Quotation>;
  contractPage: PaginatedResponse<Contract>;
  notificationPage: PaginatedResponse<BuyerNotification>;
}

