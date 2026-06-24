import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from '../../core/services/api.service';
import { Company, PaginatedResponse } from '../../core/models';
import {
  DesignAnalyticsReport,
  DesignCompanyProfile,
  DesignCompanyUpdatePayload,
  DesignCollaborationHub,
  DesignContract,
  DesignDepartment,
  CreateDesignMilestonePayload,
  CreateDesignProposalPayload,
  CreateDesignFeasibilityPayload,
  CreateDesignProjectPayload,
  DesignDashboardMetrics,
  DesignFeasibility,
  DesignMilestone,
  DesignMessage,
  DesignMessageBootstrap,
  DesignMessageContext,
  DesignMessagePayload,
  DesignMessageParticipant,
  DesignNotification,
  DesignPasswordPayload,
  DesignProject,
  DesignProfileUpdatePayload,
  DesignProposal,
  DesignRole,
  DesignRequirement,
  DesignTableQuery,
  DesignUserPayload,
  UpdateDesignMilestonePayload,
  UpdateDesignProposalPayload,
  UpdateDesignFeasibilityPayload,
  UpdateDesignProjectPayload
} from './design.models';
import { User } from '../../core/models';

@Injectable({ providedIn: 'root' })
export class DesignService {
  private api = inject(ApiService);

  getProjects(query: DesignTableQuery): Observable<PaginatedResponse<DesignProject>> {
    return this.api.get('/projects/paged', this.toParams(query));
  }

  createProject(payload: CreateDesignProjectPayload): Observable<DesignProject> {
    return this.api.post('/projects', payload);
  }

  updateProject(projectId: string, payload: UpdateDesignProjectPayload): Observable<DesignProject> {
    return this.api.put(`/projects/${projectId}`, payload);
  }

  deleteProject(projectId: string): Observable<void> {
    return this.api.delete(`/projects/${projectId}`);
  }

  completeProject(projectId: string): Observable<DesignProject> {
    return this.api.put(`/projects/${projectId}/complete`, {});
  }

  getProposals(query: DesignTableQuery): Observable<PaginatedResponse<DesignProposal>> {
    return this.api.get('/proposals/paged', this.toParams(query));
  }

  createProposal(payload: CreateDesignProposalPayload): Observable<DesignProposal> {
    return this.api.post('/proposals', payload);
  }

  updateProposal(proposalId: string, payload: UpdateDesignProposalPayload): Observable<DesignProposal> {
    return this.api.put(`/proposals/${proposalId}`, payload);
  }

  deleteProposal(proposalId: string): Observable<void> {
    return this.api.delete(`/proposals/${proposalId}`);
  }

  getMilestones(query: DesignTableQuery): Observable<PaginatedResponse<DesignMilestone>> {
    return this.api.get('/project-milestones/paged', this.toParams(query));
  }

  createMilestone(payload: CreateDesignMilestonePayload): Observable<DesignMilestone> {
    return this.api.post('/project-milestones', payload);
  }

  updateMilestone(milestoneId: string, payload: UpdateDesignMilestonePayload): Observable<DesignMilestone> {
    return this.api.put(`/project-milestones/${milestoneId}`, payload);
  }

  deleteMilestone(milestoneId: string): Observable<void> {
    return this.api.delete(`/project-milestones/${milestoneId}`);
  }

  startMilestone(milestoneId: string): Observable<DesignMilestone> {
    return this.api.put(`/project-milestones/${milestoneId}/start`, {});
  }

  completeMilestone(milestoneId: string): Observable<DesignMilestone> {
    return this.api.put(`/project-milestones/${milestoneId}/complete`, {});
  }

  getFeasibility(query: DesignTableQuery): Observable<PaginatedResponse<DesignFeasibility>> {
    return this.api.get('/feasibility-analyses/paged', this.toParams(query));
  }

  getFeasibilityByRequirement(requirementId: string): Observable<DesignFeasibility> {
    return this.api.get(`/feasibility-analyses/requirement/${requirementId}`);
  }

  createFeasibility(payload: CreateDesignFeasibilityPayload): Observable<DesignFeasibility> {
    return this.api.post('/feasibility-analyses', payload);
  }

  updateFeasibility(feasibilityId: string, payload: UpdateDesignFeasibilityPayload): Observable<DesignFeasibility> {
    return this.api.put(`/feasibility-analyses/${feasibilityId}`, payload);
  }

  deleteFeasibility(feasibilityId: string): Observable<void> {
    return this.api.delete(`/feasibility-analyses/${feasibilityId}`);
  }

  getNotifications(page: number, size: number): Observable<PaginatedResponse<DesignNotification>> {
    return this.api.get('/notifications/paged', { page, size, sort: 'createdAt,desc' });
  }

  markNotificationAsRead(notificationId: string): Observable<DesignNotification> {
    return this.api.put(`/notifications/${notificationId}/read`, {});
  }

  getMessages(page: number, size: number): Observable<PaginatedResponse<DesignMessage>> {
    return this.api.get('/messages/paged', { page, size, sort: 'sentAt,desc' });
  }

  sendMessage(payload: DesignMessagePayload): Observable<DesignMessage> {
    return this.api.post('/messages', payload);
  }

  getMessageParticipants(): Observable<DesignMessageParticipant[]> {
    return this.api.get('/messages/participants');
  }

  getMessageCollaborationContexts(): Observable<DesignMessageContext[]> {
    return this.api.get('/messages/collaboration-contexts');
  }

  getMessageBootstrap(participantId: string): Observable<DesignMessageBootstrap> {
    return this.api.get('/messages/bootstrap', { participantId });
  }

  getRequirements(query: DesignTableQuery): Observable<PaginatedResponse<DesignRequirement>> {
    return this.api.get(query.keyword ? '/requirements/search' : '/requirements/paged', this.toParams(query));
  }

  getManufacturingPartners(page: number, size: number): Observable<PaginatedResponse<Company>> {
    return this.api.get('/companies/filter/type', { companyType: 'MANUFACTURER', page, size });
  }

  getContracts(query: DesignTableQuery): Observable<PaginatedResponse<DesignContract>> {
    return this.api.get('/contracts/paged', this.toParams(query));
  }

  getCollaborationHubsByCompany(companyId: string): Observable<DesignCollaborationHub[]> {
    return this.api.get(`/collaboration-hubs/company/${companyId}`);
  }

  updateCollaborationHub(collaborationId: string, payload: Partial<{ ndaStatus: string; secureFilePath: string; communicationNotes: string; collaborationStatus: string }>): Observable<DesignCollaborationHub> {
    return this.api.put(`/collaboration-hubs/${collaborationId}`, payload);
  }

  getAnalyticsReports(page: number, size: number): Observable<PaginatedResponse<DesignAnalyticsReport>> {
    return this.api.get('/analytics-reports/paged', { page, size, sort: 'generatedAt,desc' });
  }

  getCompany(companyId: string): Observable<DesignCompanyProfile> {
    return this.api.get(`/companies/${companyId}`);
  }

  updateCompany(companyId: string, payload: DesignCompanyUpdatePayload): Observable<DesignCompanyProfile> {
    return this.api.put(`/companies/${companyId}`, payload);
  }

  updateProfile(userId: string, payload: DesignProfileUpdatePayload): Observable<User> {
    return this.api.put(`/users/${userId}`, payload);
  }

  changePassword(userId: string, payload: DesignPasswordPayload): Observable<void> {
    return this.api.put(`/users/${userId}/change-password`, payload);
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

  createUser(payload: DesignUserPayload): Observable<User> {
    return this.api.post('/users', payload);
  }

  updateUser(userId: string, payload: DesignUserPayload): Observable<User> {
    return this.api.put(`/users/${userId}`, payload);
  }

  deleteUser(userId: string): Observable<void> {
    return this.api.delete(`/users/${userId}`);
  }

  getRoles(): Observable<DesignRole[]> {
    return this.api.get('/roles');
  }

  getDepartmentsByCompany(companyId: string, page: number, size: number): Observable<PaginatedResponse<DesignDepartment>> {
    return this.api.get(`/departments/company/${companyId}`, { page, size });
  }

  createDepartment(payload: { companyId: string; departmentName: string; description?: string }): Observable<DesignDepartment> {
    return this.api.post('/departments', payload);
  }

  getDashboardMetrics(companyId?: string): Observable<DesignDashboardMetrics> {
    return forkJoin({
      projects: this.getProjects({ page: 0, size: 6, sortBy: 'projectId', direction: 'desc' }),
      ...(companyId ? { users: this.getUsers(0, 50, 'createdAt,desc', companyId) } : {}),
      proposals: this.getProposals({ page: 0, size: 6, sortBy: 'proposalId', direction: 'desc' }),
      milestones: this.getMilestones({ page: 0, size: 6, sortBy: 'milestoneId', direction: 'desc' }),
      feasibility: this.getFeasibility({ page: 0, size: 6, sortBy: 'feasibilityId', direction: 'desc' }),
      notifications: this.getNotifications(0, 6),
      requirements: this.getRequirements({ page: 0, size: 6, sortBy: 'requirementId', direction: 'desc' }),
      ...(companyId ? { contracts: this.getContracts({ page: 0, size: 100, sortBy: 'contractId', direction: 'desc' }) } : {})
    }).pipe(
      map((metrics) => {
        if (!companyId || !('contracts' in metrics)) {
          return {
            ...metrics,
            partners: {
              content: [],
              pageable: {
                pageNumber: 0,
                pageSize: 0,
                sort: { empty: true, sorted: false, unsorted: true },
                offset: 0,
                paged: false,
                unpaged: true
              },
              last: true,
              totalElements: 0,
              totalPages: 0,
              size: 0,
              number: 0,
              sort: { empty: true, sorted: false, unsorted: true },
              first: true,
              numberOfElements: 0,
              empty: true
            }
          } as DesignDashboardMetrics;
        }

        const partnerIds = new Set<string>();
        for (const contract of metrics.contracts?.content ?? []) {
          const otherCompanyId = contract.buyerCompanyId === companyId
            ? contract.supplierCompanyId
            : contract.supplierCompanyId === companyId
              ? contract.buyerCompanyId
              : '';

          if (otherCompanyId) {
            partnerIds.add(otherCompanyId);
          }
        }

        return {
          projects: metrics.projects,
          users: metrics.users,
          proposals: metrics.proposals,
          milestones: metrics.milestones,
          feasibility: metrics.feasibility,
          notifications: metrics.notifications,
          partners: {
            content: [],
            pageable: {
              pageNumber: 0,
              pageSize: partnerIds.size,
              sort: { empty: true, sorted: false, unsorted: true },
              offset: 0,
              paged: false,
              unpaged: true
            },
            last: true,
            totalElements: partnerIds.size,
            totalPages: 1,
            size: partnerIds.size,
            number: 0,
            sort: { empty: true, sorted: false, unsorted: true },
            first: true,
            numberOfElements: 0,
            empty: partnerIds.size === 0
          },
          requirements: metrics.requirements
        } as DesignDashboardMetrics;
      })
    );
  }

  private toParams(query: DesignTableQuery) {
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
