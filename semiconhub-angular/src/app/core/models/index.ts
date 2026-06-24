export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface User {
  userId: string;
  fullName: string;
  email: string;
  phoneNumber?: string;
  status: string;
  companyId: string;
  companyName?: string;
  companyType?: string;
  roleId?: string;
  role: string;
  roleName?: string;
  departmentId?: string;
  departmentName?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface Company {
  companyId: string;
  companyName: string;
  companyType: 'BUYER' | 'MANUFACTURER' | 'DESIGN' | 'DESIGN_HOUSE' | 'DISTRIBUTOR';
  industry?: string;
  gstNumber?: string;
  email?: string;
  contactNumber?: string;
  address?: string;
  country?: string;
  status: 'PENDING' | 'PENDING_REVIEW' | 'ACTIVE' | 'SUSPENDED' | 'INACTIVE';
  createdAt?: string;
  updatedAt?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  user: User;
}

export interface PaginatedResponse<T> {
  content: T[];
  pageable: {
    pageNumber: number;
    pageSize: number;
    sort: {
      empty: boolean;
      sorted: boolean;
      unsorted: boolean;
    };
    offset: number;
    paged: boolean;
    unpaged: boolean;
  };
  last: boolean;
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  sort: {
    empty: boolean;
    sorted: boolean;
    unsorted: boolean;
  };
  first: boolean;
  numberOfElements: number;
  empty: boolean;
}

export type RegistrationApprovalStatus = 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED';
export type RegistrationCompanyStatus = 'PENDING_REVIEW' | 'ACTIVE' | 'INACTIVE';
export type RegistrationUserStatus = 'PENDING_REVIEW' | 'ACTIVE' | 'INACTIVE' | 'BLOCKED';

export interface RegistrationApprovalQueueItem {
  registrationDraftId: string;
  companyName: string;
  companyEmail: string;
  companyType: string;
  adminFullName: string;
  adminRole: string;
  phoneNumber?: string;
  status: RegistrationApprovalStatus;
  submittedAt?: string;
  emailVerifiedAt?: string;
  finalCompanyId?: string;
  finalUserId?: string;
}

export interface RegistrationApprovalDocument {
  documentId: string;
  uploadedBy?: string;
  uploadedByName?: string;
  entityType: string;
  entityId: string;
  documentName: string;
  filePath: string;
  uploadedAt?: string;
}

export interface RegistrationApprovalDetail {
  registrationDraftId: string;
  companyName: string;
  companyEmail: string;
  companyType: string;
  adminFullName: string;
  adminRole: string;
  phoneNumber?: string;
  status: RegistrationApprovalStatus;
  submittedAt?: string;
  emailVerifiedAt?: string;
  finalCompanyId?: string;
  finalUserId?: string;
  companyWebsite?: string;
  companyCountry?: string;
  gstNumber?: string;
  termsAccepted?: boolean;
  reviewedAt?: string;
  reviewedBy?: string;
  reviewNotes?: string;
  companyStatus?: RegistrationCompanyStatus;
  userStatus?: RegistrationUserStatus;
  documents: RegistrationApprovalDocument[];
}

export interface RegistrationApprovalActionResponse {
  registrationDraftId: string;
  registrationStatus: RegistrationApprovalStatus;
  companyId: string;
  companyStatus: RegistrationCompanyStatus;
  userId: string;
  userStatus: RegistrationUserStatus;
  reviewedAt?: string;
  reviewedBy?: string;
  reviewNotes?: string;
  message: string;
}
