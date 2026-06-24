import { CommonModule } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignDashboardMetrics, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-management-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './design-management-dashboard.component.html',
  styleUrls: ['./design-management-dashboard.component.scss']
})
export class DesignManagementDashboardComponent {
  private readonly designService = inject(DesignService);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  loading = signal(true);
  error = signal<string | null>(null);
  search = signal('');
  metrics = signal<DesignDashboardMetrics | null>(null);

  filteredProjects = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    const items = this.metrics()?.projects.content ?? [];
    if (!keyword) {
      return items;
    }
    return items.filter((item) => `${item.projectId} ${item.projectName} ${item.projectStatus} ${item.proposalTitle}`.toLowerCase().includes(keyword));
  });

  totalProjects = computed(() => this.metrics()?.projects.totalElements ?? 0);
  engineerCount = computed(() => this.metrics()?.users?.totalElements ?? 0);
  partnerCount = computed(() => this.metrics()?.partners.totalElements ?? 0);
  pendingApprovals = computed(() => (this.metrics()?.proposals.content ?? []).filter((item) => item.proposalStatus?.toUpperCase() === 'PENDING').length);
  notificationCount = computed(() => (this.metrics()?.notifications.content ?? []).filter((item) => !item.isRead).length);
  inProgressProjects = computed(() => (this.metrics()?.projects.content ?? []).filter((item) => this.statusValue(item.projectStatus).includes('PROGRESS') || this.statusValue(item.projectStatus).includes('STARTED')).length);
  completedProjects = computed(() => (this.metrics()?.projects.content ?? []).filter((item) => this.statusValue(item.projectStatus).includes('COMPLETED')).length);
  pendingProjects = computed(() => (this.metrics()?.projects.content ?? []).filter((item) => this.statusValue(item.projectStatus).includes('PENDING')).length);
  milestoneCount = computed(() => this.metrics()?.milestones.totalElements ?? 0);
  activeProjects = computed(() => this.filteredProjects().filter((item) => this.statusValue(item.projectStatus).includes('PROGRESS') || this.statusValue(item.projectStatus).includes('STARTED')));
  focusProjects = computed(() => this.filteredProjects().slice(0, 3));
  completionRate = computed(() => {
    const total = this.totalProjects();
    if (!total) {
      return 0;
    }
    return Math.round((this.completedProjects() / total) * 100);
  });
  recentAlerts = computed(() => (this.metrics()?.notifications.content ?? []).slice(0, 3));
  recentMilestones = computed(() => (this.metrics()?.milestones.content ?? []).slice(0, 3));
  managementSignals = computed(() => [
    {
      label: 'Active Projects',
      value: this.activeProjects().length,
      helper: 'Projects already in motion'
    },
    {
      label: 'Unread Alerts',
      value: this.notificationCount(),
      helper: 'Notifications requiring attention'
    },
    {
      label: 'Milestones',
      value: this.milestoneCount(),
      helper: 'Tracked delivery checkpoints'
    },
    {
      label: 'Pending Approvals',
      value: this.pendingApprovals(),
      helper: 'Proposal reviews waiting on action'
    }
  ]);

  constructor() {
    effect(() => {
      const companyId = this.authService.currentUser()?.companyId;
      if (!companyId) {
        this.metrics.set(null);
        this.loading.set(false);
        return;
      }

      this.load(companyId);
    });
  }

  load(companyId: string) {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getDashboardMetrics(companyId).subscribe({
      next: (metrics) => {
        this.metrics.set(metrics);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load design management dashboard.');
        this.loading.set(false);
      }
    });
  }

  openProjects() {
    this.router.navigate(['/design/management/projects']);
  }

  setSearch(value: string) {
    this.search.set(value);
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

  private statusValue(value: string | null | undefined) {
    return (value || '').toUpperCase();
  }
}
