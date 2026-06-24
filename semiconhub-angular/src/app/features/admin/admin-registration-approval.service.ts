import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import {
  PaginatedResponse,
  RegistrationApprovalActionResponse,
  RegistrationApprovalDetail,
  RegistrationApprovalQueueItem,
  RegistrationApprovalStatus
} from '../../core/models';

@Injectable({
  providedIn: 'root'
})
export class AdminRegistrationApprovalService {
  private apiService = inject(ApiService);
  private readonly basePath = '/admin/registration-approvals';

  getRegistrations(params: {
    page: number;
    size: number;
    status: RegistrationApprovalStatus;
    sortBy?: string;
    direction?: 'asc' | 'desc';
    keyword?: string;
  }): Observable<PaginatedResponse<RegistrationApprovalQueueItem>> {
    return this.apiService.get<PaginatedResponse<RegistrationApprovalQueueItem>>(this.basePath, {
      page: params.page,
      size: params.size,
      status: params.status,
      sortBy: params.sortBy ?? 'submittedAt',
      direction: params.direction ?? 'desc',
      ...(params.keyword ? { keyword: params.keyword } : {})
    });
  }

  getRegistrationDetail(registrationDraftId: string): Observable<RegistrationApprovalDetail> {
    return this.apiService.get<RegistrationApprovalDetail>(`${this.basePath}/${registrationDraftId}`);
  }

  approveRegistration(registrationDraftId: string, reviewNotes?: string): Observable<RegistrationApprovalActionResponse> {
    return this.apiService.post<RegistrationApprovalActionResponse>(
      `${this.basePath}/${registrationDraftId}/approve`,
      { reviewNotes: reviewNotes?.trim() || null }
    );
  }

  rejectRegistration(registrationDraftId: string, reviewNotes: string): Observable<RegistrationApprovalActionResponse> {
    return this.apiService.post<RegistrationApprovalActionResponse>(
      `${this.basePath}/${registrationDraftId}/reject`,
      { reviewNotes: reviewNotes.trim() }
    );
  }
}
