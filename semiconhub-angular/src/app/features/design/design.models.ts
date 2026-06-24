import { Company, PaginatedResponse, User } from '../../core/models';

export type DesignSortDirection = 'asc' | 'desc';

export interface DesignTableQuery {
  page: number;
  size: number;
  sortBy: string;
  direction: DesignSortDirection;
  keyword?: string;
}

export interface DesignProject {
  projectId: string;
  proposalId: string;
  proposalTitle: string;
  projectName: string;
  projectDescription: string;
  coordinatorId?: string;
  coordinatorName?: string;
  startDate: string;
  endDate: string;
  projectStatus: string;
}

export interface DesignProposal {
  proposalId: string;
  feasibilityId: string;
  designerId: string;
  designerName: string;
  proposalTitle: string;
  proposalDescription: string;
  estimatedBudget: number;
  proposalStatus: string;
}

export interface DesignMilestone {
  milestoneId: string;
  projectId: string;
  projectName: string;
  milestoneName: string;
  milestoneDescription: string;
  targetDate: string;
  milestoneStatus: string;
}

export interface DesignFeasibility {
  feasibilityId: string;
  requirementId: string;
  requirementTitle: string;
  buyerCompanyId?: string;
  buyerCompanyName?: string;
  analystId: string;
  analystName: string;
  feasibilityStatus: string;
  estimatedCost: number;
  estimatedDurationDays: number;
  remarks: string;
}

export interface DesignRequirement {
  requirementId: string;
  buyerCompanyId: string;
  buyerCompanyName: string;
  title: string;
  description: string;
  category: string;
  quantity: number;
  budget: number;
  expectedDeliveryDate: string;
  status: string;
}

export interface DesignContract {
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

export interface DesignCollaborationHub {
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

export interface DesignNotification {
  notificationId: string;
  userId: string;
  userName: string;
  title: string;
  description: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
}

export interface DesignMessage {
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

export interface DesignMessageParticipant {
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

export interface DesignMessageContext {
  relatedEntityType: string;
  relatedEntityId: string;
  relatedEntityName?: string;
  scopeLabel?: string;
}

export interface DesignMessageBootstrap {
  participant: DesignMessageParticipant;
  collaborationContext: DesignMessageContext;
  existingConversation: boolean;
  messages: DesignMessage[];
}

export interface DesignMessagePayload {
  senderId: string;
  receiverId: string;
  relatedEntityType: string;
  relatedEntityId: string;
  messageText: string;
}

export interface DesignDashboardMetrics {
  projects: PaginatedResponse<DesignProject>;
  users?: PaginatedResponse<User>;
  proposals: PaginatedResponse<DesignProposal>;
  milestones: PaginatedResponse<DesignMilestone>;
  feasibility: PaginatedResponse<DesignFeasibility>;
  notifications: PaginatedResponse<DesignNotification>;
  messages?: PaginatedResponse<DesignMessage>;
  partners: PaginatedResponse<Company>;
  requirements: PaginatedResponse<DesignRequirement>;
}

export interface DesignAnalyticsReport {
  analyticsId: string;
  companyId: string;
  companyName: string;
  reportType: string;
  metricValue: string;
  generatedAt: string;
}

export interface DesignRole {
  roleId: string;
  roleName: string;
  roleDescription?: string;
}

export interface DesignDepartment {
  departmentId: string;
  departmentName: string;
  description?: string;
  companyId: string;
  companyName?: string;
}

export interface DesignUserPayload {
  fullName: string;
  email: string;
  password?: string;
  phoneNumber?: string;
  companyId: string;
  roleId: string;
  departmentId?: string;
  status?: string;
}

export interface DesignCompanyProfile {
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

export interface DesignCompanyUpdatePayload {
  companyName: string;
  companyType: string;
  industry?: string;
  email?: string;
  contactNumber?: string;
  address?: string;
  country?: string;
}

export interface DesignPasswordPayload {
  oldPassword?: string;
  currentPassword?: string;
  newPassword: string;
}

export interface DesignProfileUpdatePayload extends Partial<User> {}

export interface CreateDesignProjectPayload {
  requirementId?: string;
  proposalId?: string;
  projectName: string;
  projectDescription?: string;
  startDate?: string;
  endDate?: string;
  projectStatus: string;
}

export interface UpdateDesignProjectPayload {
  projectName: string;
  projectDescription?: string;
  startDate?: string;
  endDate?: string;
  projectStatus: string;
}

export interface CreateDesignFeasibilityPayload {
  requirementId: string;
  analystId: string;
  remarks?: string;
  estimatedCost?: number;
  estimatedDurationDays?: number;
  feasibilityStatus: string;
}

export interface UpdateDesignFeasibilityPayload {
  feasibilityStatus: string;
  estimatedCost?: number;
  estimatedDurationDays?: number;
  remarks?: string;
}

export interface CreateDesignProposalPayload {
  feasibilityId: string;
  designerId: string;
  proposalTitle: string;
  proposalDescription?: string;
  estimatedBudget?: number;
  proposalStatus: string;
}

export interface UpdateDesignProposalPayload {
  proposalTitle?: string;
  proposalDescription?: string;
  estimatedBudget?: number;
  proposalStatus?: string;
}

export interface CreateDesignMilestonePayload {
  projectId: string;
  milestoneName: string;
  milestoneDescription?: string;
  targetDate?: string;
  milestoneStatus: string;
}

export interface UpdateDesignMilestonePayload {
  milestoneName: string;
  milestoneDescription?: string;
  targetDate?: string;
  milestoneStatus: string;
}


