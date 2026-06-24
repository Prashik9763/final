import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { DesignProject, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-assigned-projects',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './design-assigned-projects.component.html',
  styleUrls: ['./design-assigned-projects.component.scss']
})
export class DesignAssignedProjectsComponent {
  private readonly designService = inject(DesignService);
  private readonly router = inject(Router);

  loading = signal(false);
  error = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc', keyword: '' });
  projects = signal<DesignProject[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);

  totalAssigned = computed(() => this.totalElements());
  inProgress = computed(() => this.projects().filter((item) => item.projectStatus?.toUpperCase() === 'IN_PROGRESS').length);
  completed = computed(() => this.projects().filter((item) => item.projectStatus?.toUpperCase() === 'COMPLETED').length);
  pendingReviews = computed(() => this.projects().filter((item) => item.projectStatus?.toUpperCase() === 'PENDING').length);

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getProjects(this.query()).subscribe({
      next: (response) => {
        this.projects.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load assigned projects.');
        this.loading.set(false);
      }
    });
  }

  updateSearch(value: string) {
    this.query.update((query) => ({ ...query, page: 0, keyword: value }));
    this.load();
  }

  sortBy(sortBy: string) {
    this.query.update((query) => ({
      ...query,
      page: 0,
      sortBy,
      direction: query.sortBy === sortBy && query.direction === 'asc' ? 'desc' : 'asc'
    }));
    this.load();
  }

  goToPage(offset: number) {
    const nextPage = this.query().page + offset;
    if (nextPage < 0 || nextPage >= this.totalPages()) {
      return;
    }
    this.query.update((query) => ({ ...query, page: nextPage }));
    this.load();
  }

  exportView() {
    this.router.navigate(['/design/engineer/dashboard']);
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
