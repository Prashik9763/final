import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { DesignProject, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-engineer-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './design-engineer-dashboard.component.html',
  styleUrls: ['./design-engineer-dashboard.component.scss']
})
export class DesignEngineerDashboardComponent {
  private readonly designService = inject(DesignService);
  private readonly router = inject(Router);

  loading = signal(true);
  projectsLoading = signal(false);
  error = signal<string | null>(null);
  projectsError = signal<string | null>(null);
  projectQuery = signal<DesignTableQuery>({ page: 0, size: 6, sortBy: 'projectId', direction: 'desc', keyword: '' });
  projects = signal<DesignProject[]>([]);
  assignedProjectsTotal = signal(0);
  pendingFeasibilityTotal = signal(0);
  completedMilestonesTotal = signal(0);
  proposalSuccessTotal = signal(0);

  assignedProjectsCount = computed(() => this.assignedProjectsTotal());
  pendingFeasibilityCount = computed(() => this.pendingFeasibilityTotal());
  completedMilestoneCount = computed(() => this.completedMilestonesTotal());
  proposalSuccessRate = computed(() => this.proposalSuccessTotal());

  constructor() {
    this.load();
  }

  load() {
    this.loadStats();
    this.loadProjects();
  }

  loadStats() {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      feasibility: this.designService.getFeasibility({ page: 0, size: 6, sortBy: 'feasibilityId', direction: 'desc' }),
      milestones: this.designService.getMilestones({ page: 0, size: 6, sortBy: 'milestoneId', direction: 'desc' }),
      proposals: this.designService.getProposals({ page: 0, size: 6, sortBy: 'proposalId', direction: 'desc' })
    }).subscribe({
      next: ({ feasibility, milestones, proposals }) => {
        this.pendingFeasibilityTotal.set((feasibility.content ?? []).filter((item) => ['PENDING', 'IN_REVIEW'].includes(item.feasibilityStatus?.toUpperCase() ?? '')).length);
        this.completedMilestonesTotal.set((milestones.content ?? []).filter((item) => item.milestoneStatus?.toUpperCase() === 'COMPLETED').length);

        const proposalItems = proposals.content ?? [];
        const approved = proposalItems.filter((item) => item.proposalStatus?.toUpperCase() === 'APPROVED').length;
        this.proposalSuccessTotal.set(proposalItems.length ? Math.round((approved / proposalItems.length) * 100) : 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load design engineer dashboard stats.');
        this.loading.set(false);
      }
    });
  }

  setSearch(value: string) {
    this.projectQuery.update((query) => ({ ...query, page: 0, keyword: value.trim() }));
    this.loadProjects();
  }

  loadProjects() {
    this.projectsLoading.set(true);
    this.projectsError.set(null);
    this.designService.getProjects(this.projectQuery()).subscribe({
      next: (response) => {
        this.projects.set(response.content ?? []);
        this.assignedProjectsTotal.set(response.totalElements ?? 0);
        this.projectsLoading.set(false);
      },
      error: (err) => {
        this.projectsError.set(err.message || 'Failed to load engineering projects.');
        this.projectsLoading.set(false);
      }
    });
  }

  openContracts() {
    this.router.navigate(['/design/engineer/contracts']);
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  projectCode(projectId: string) {
    const compact = (projectId || '').replace(/-/g, '').toUpperCase();
    return `PRJ-${compact.slice(0, 8)}`;
  }

  trackByProject(_: number, item: DesignProject) {
    return item.projectId;
  }
}
