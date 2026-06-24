import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignContract, DesignDashboardMetrics, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-project-coordinator-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './project-coordinator-dashboard.component.html',
  styleUrls: ['./project-coordinator-dashboard.component.scss']
})
export class ProjectCoordinatorDashboardComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  loading = signal(true);
  error = signal<string | null>(null);
  search = signal('');
  pageIndex = signal(0);
  pageSize = signal(5);
  metrics = signal<DesignDashboardMetrics | null>(null);
  connectedManufacturingPartners = signal(0);

  filteredProjects = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    const items = this.metrics()?.projects.content ?? [];
    if (!keyword) {
      return items;
    }
    return items.filter((item) => `${item.projectId} ${item.projectName} ${item.projectStatus} ${item.projectDescription}`.toLowerCase().includes(keyword));
  });

  totalPages = computed(() => Math.max(1, Math.ceil(this.filteredProjects().length / this.pageSize())));
  pagedProjects = computed(() => {
    const start = this.pageIndex() * this.pageSize();
    return this.filteredProjects().slice(start, start + this.pageSize());
  });

  totalRequirements = computed(() => this.metrics()?.requirements.totalElements ?? 0);
  activeProjects = computed(() => (this.metrics()?.projects.content ?? []).filter((item) => ['IN_PROGRESS', 'STARTED', 'PENDING'].includes(item.projectStatus?.toUpperCase() ?? '')).length);
  pendingProposals = computed(() => (this.metrics()?.proposals.content ?? []).filter((item) => item.proposalStatus?.toUpperCase() === 'PENDING').length);
  manufacturingPartners = computed(() => this.connectedManufacturingPartners());

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    const companyId = this.authService.currentUser()?.companyId;
    forkJoin({
      metrics: this.designService.getDashboardMetrics(companyId),
      contracts: this.designService.getContracts({ page: 0, size: 100, sortBy: 'contractId', direction: 'desc' })
    }).subscribe({
      next: ({ metrics, contracts }) => {
        this.metrics.set(metrics);
        this.connectedManufacturingPartners.set(this.countConnectedManufacturers(contracts.content ?? []));
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load project coordinator dashboard.');
        this.loading.set(false);
      }
    });
  }

  openProjects() {
    this.router.navigate(['/design/coordinator/projects']);
  }

  setSearch(value: string) {
    this.search.set(value);
    this.pageIndex.set(0);
  }

  goToPage(offset: number) {
    const next = this.pageIndex() + offset;
    if (next < 0 || next >= this.totalPages()) {
      return;
    }
    this.pageIndex.set(next);
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  projectCode(projectId: string) {
    const compact = (projectId || '').replace(/-/g, '').toUpperCase();
    return `PRJ-${compact.slice(0, 8)}`;
  }

  private countConnectedManufacturers(contracts: DesignContract[]) {
    const companyId = this.authService.currentUser()?.companyId ?? '';
    const connectedIds = new Set<string>();

    for (const contract of contracts) {
      const status = (contract.contractStatus || '').toUpperCase();
      if (!['ACTIVE', 'COMPLETED'].includes(status)) {
        continue;
      }

      const otherCompanyId = contract.buyerCompanyId === companyId
        ? contract.supplierCompanyId
        : contract.supplierCompanyId === companyId
          ? contract.buyerCompanyId
          : '';

      if (otherCompanyId) {
        connectedIds.add(otherCompanyId);
      }
    }

    return connectedIds.size;
  }

  trackByProject(_: number, item: DesignProject) {
    return item.projectId;
  }
}
