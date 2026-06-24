import { PaginatedResponse, User } from '../../core/models';

export type ManufacturerSortDirection = 'asc' | 'desc';

export interface ManufacturerTableQuery {
  page: number;
  size: number;
  sortBy: string;
  direction: ManufacturerSortDirection;
  keyword?: string;
}

export interface ManufacturerPageState<T> {
  items: T[];
  totalElements: number;
  totalPages: number;
}

export interface ManufacturerChip {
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

export interface ManufacturerBatch {
  batchId: string;
  batchCode: string;
  chipId: string;
  chipName: string;
  manufacturerCompanyId: string;
  manufacturerCompanyName: string;
  createdBy: string;
  createdByName: string;
  quantity: number;
  progressPercentage: number;
  status: string;
}

export interface ManufacturerEvent {
  eventId: string;
  batchId: string;
  batchCode: string;
  eventDescription: string;
}

export interface ManufacturerQcReport {
  qcReportId: string;
  batchId: string;
  batchCode: string;
  inspectorId: string;
  inspectorName: string;
  qcStatus: string;
  defectNotes: string;
}

export interface ManufacturerRfq {
  rfqId: string;
  requirementId: string;
  requirementTitle: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  supplierCompanyId: string;
  supplierCompanyName: string;
  rfqType: string;
  priority: string;
  status: string;
}

export interface ManufacturerRequirement {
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
  expectedTimeline: string;
  technicalSpecifications: string;
  status: string;
}

export interface ManufacturerQuotation {
  quotationId: string;
  rfqId: string;
  quotedBy: string;
  quotedByName: string;
  quotedPrice: number;
  estimatedDelivery: string;
  remarks: string;
  status: string;
}

export interface ManufacturerInventoryRecord {
  inventoryId: string;
  distributorCompanyId: string;
  distributorCompanyName: string;
  chipId: string;
  chipName: string;
  warehouseLocation: string;
  quantity: number;
  unitPrice: number;
  inventoryStatus: string;
}

export interface ManufacturerContract {
  contractId: string;
  rfqId?: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  supplierCompanyId: string;
  supplierCompanyName: string;
  startDate: string;
  endDate: string;
  contractStatus: string;
  contractDocument?: string;
  termsAndConditions: string;
}

export interface ManufacturerMessage {
  messageId: string;
  senderId: string;
  senderName: string;
  receiverId: string;
  receiverName: string;
  relatedEntityType: string;
  relatedEntityId: string;
  messageText: string;
  sentAt: string;
}

export interface ManufacturerMessageParticipant {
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

export interface ManufacturerMessageContext {
  relatedEntityType: string;
  relatedEntityId: string;
  relatedEntityName?: string;
  scopeLabel?: string;
}

export interface ManufacturerMessageBootstrap {
  participant: ManufacturerMessageParticipant;
  collaborationContext: ManufacturerMessageContext;
  existingConversation: boolean;
  messages: ManufacturerMessage[];
}

export interface ManufacturerNotification {
  notificationId: string;
  userId: string;
  userName: string;
  title: string;
  description: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
}

export interface ManufacturerCollaborationHub {
  collaborationId: string;
  projectId: string;
  projectName: string;
  manufacturerCompanyId: string;
  manufacturerCompanyName: string;
  ndaStatus: string;
  secureFilePath?: string;
  communicationNotes?: string;
  collaborationStatus: string;
}

export interface ManufacturerAnalyticsReport {
  analyticsId: string;
  companyId: string;
  companyName: string;
  reportType: string;
  metricValue: string;
  generatedAt: string;
}

export interface ManufacturerRole {
  roleId: string;
  roleName: string;
  roleDescription?: string;
}

export interface ManufacturerDepartment {
  departmentId: string;
  departmentName: string;
  description?: string;
  companyId: string;
  companyName?: string;
}

export interface ManufacturerUserPayload {
  fullName: string;
  email: string;
  password?: string;
  phoneNumber?: string;
  companyId: string;
  roleId: string;
  departmentId?: string;
  status?: string;
}

export interface ManufacturerDocument {
  documentId: string;
  uploadedBy: string;
  uploadedByName: string;
  entityType: string;
  entityId: string;
  documentName: string;
  filePath: string;
  uploadedAt: string;
}

export interface ManufacturerFeasibility {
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

export interface ManufacturerCompanyProfile {
  companyId: string;
  companyName: string;
  companyType: string;
  industry?: string;
  gstNumber?: string;
  email?: string;
  contactNumber?: string;
  address?: string;
  country?: string;
  status: string;
}

export interface ManufacturerProfileUpdatePayload {
  fullName: string;
  email: string;
  phoneNumber?: string;
  status?: string;
}

export interface ManufacturerCompanyUpdatePayload {
  companyName: string;
  companyType: string;
  industry?: string;
  email?: string;
  contactNumber?: string;
  address?: string;
  country?: string;
}

export interface ManufacturerPasswordPayload {
  oldPassword: string;
  newPassword: string;
}

export interface ManufacturerDashboardMetrics {
  chips: PaginatedResponse<ManufacturerChip>;
  batches: PaginatedResponse<ManufacturerBatch>;
  rfqs: PaginatedResponse<ManufacturerRfq>;
  qcReports: PaginatedResponse<ManufacturerQcReport>;
  notifications?: PaginatedResponse<ManufacturerNotification>;
}

export interface CreateChipPayload {
  manufacturerCompanyId: string;
  chipName: string;
  chipType: string;
  technologyNode?: string;
  voltage: string;
  packageType: string;
  stockQuantity: number;
  moq: number;
  leadTime: string;
  price: number;
}

export interface UpdateChipPayload extends Omit<CreateChipPayload, 'manufacturerCompanyId'> {
  status: string;
}

export interface CreateBatchPayload {
  chipId: string;
  manufacturerCompanyId: string;
  createdBy: string;
  batchCode: string;
  quantity: number;
}

export interface CreateQcPayload {
  batchId: string;
  inspectorId: string;
  qcStatus: string;
  defectNotes: string;
}

export interface ManufacturerProfileUpdate extends Partial<User> {}
