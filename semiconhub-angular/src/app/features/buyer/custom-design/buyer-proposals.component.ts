import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { finalize, forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerCollaborationHub, BuyerCompany, BuyerProject } from '../buyer.models';
import { BuyerService } from '../buyer.service';

@Component({
  selector: 'app-buyer-proposals',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './buyer-proposals.component.html',
  styleUrls: ['./buyer-proposals.component.scss']
})
export class BuyerProposalsComponent {
  private readonly buyerService = inject(BuyerService);
  private readonly authService = inject(AuthService);

  designCompanies = signal<BuyerCompany[]>([]);
  projects = signal<BuyerProject[]>([]);
  proposals = signal<BuyerCollaborationHub[]>([]);
  loading = signal(false);
  search = signal('');

  total = computed(() => this.proposals().length);
  active = computed(() => this.proposals().filter((item) => this.normalize(item.collaborationStatus).includes('ACTIVE')).length);
  pending = computed(() => this.proposals().filter((item) => this.normalize(item.collaborationStatus).includes('PENDING')).length);
  approved = computed(() => this.proposals().filter((item) => this.normalize(item.collaborationStatus).includes('APPROVED') || this.normalize(item.ndaStatus).includes('SIGNED')).length);

  filteredProposals = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    if (!keyword) return this.proposals();
    return this.proposals().filter((item) =>
      `${item.projectId} ${item.manufacturerCompanyId} ${item.ndaStatus} ${item.collaborationStatus} ${item.communicationNotes || ''}`.toLowerCase().includes(keyword)
    );
  });

  constructor() {
    if (!this.authService.currentUser()?.companyId) {
      return;
    }
    this.load();
  }

  load(): void {
    this.loading.set(true);
    forkJoin({
      designCompanies: this.buyerService.getDesignCompanies(0, 100),
      projects: this.buyerService.getProjects({ page: 0, size: 100, sortBy: 'projectId', direction: 'desc' }),
      proposals: this.buyerService.getCollaborationHubs()
    }).pipe(finalize(() => this.loading.set(false))).subscribe({
      next: ({ designCompanies, projects, proposals }) => {
        this.designCompanies.set((designCompanies.content ?? []).filter((company) => company.companyType === 'DESIGN_HOUSE'));
        this.projects.set(projects.content ?? []);
        this.proposals.set(proposals ?? []);
      }
    });
  }

  projectName(projectId: string) {
    return this.projects().find((project) => project.projectId === projectId)?.projectName || projectId;
  }

  designCompanyName(companyId: string) {
    return this.designCompanies().find((company) => company.companyId === companyId)?.companyName || companyId;
  }

  workflowStage(status: string, ndaStatus: string) {
    const combined = `${this.normalize(status)} ${this.normalize(ndaStatus)}`;
    if (combined.includes('REJECTED')) return 'Proposal Rejected';
    if (combined.includes('ACTIVE')) return 'Active';
    if (combined.includes('FINAL_APPROVAL_PENDING')) return 'Final Review';
    if (combined.includes('HOLD')) return 'On Hold';
    if (combined.includes('NDA_SIGNED') || combined.includes('SIGNED')) return 'NDA Signed';
    if (combined.includes('PROPOSAL_APPROVED')) return 'Proposal Approved';
    if (combined.includes('PROPOSAL')) return 'Proposal Received';
    return 'Request Sent';
  }

  statusClass(status: string) {
    const normalized = this.normalize(status);
    if (normalized.includes('ACTIVE') || normalized.includes('APPROVED') || normalized.includes('SIGNED')) return 'approved';
    if (normalized.includes('REJECTED')) return 'rejected';
    if (normalized.includes('HOLD')) return 'hold';
    if (normalized.includes('REQUEST') || normalized.includes('PENDING')) return 'pending';
    if (normalized.includes('FINAL')) return 'review';
    if (normalized.includes('COMPLETED')) return 'completed';
    return 'draft';
  }

  canChat(item: BuyerCollaborationHub) {
    const status = this.normalize(item.collaborationStatus);
    const nda = this.normalize(item.ndaStatus);
    return !!item.manufacturerCompanyId && (
      status.includes('ACTIVE') ||
      status.includes('APPROVED') ||
      nda.includes('SIGNED') ||
      nda.includes('APPROVED')
    );
  }

  private normalize(value: string | null | undefined) {
    return (value ?? '').trim().toUpperCase();
  }
}
