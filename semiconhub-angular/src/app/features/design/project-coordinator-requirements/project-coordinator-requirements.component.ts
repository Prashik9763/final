import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { DesignRequirement, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-project-coordinator-requirements',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe],
  templateUrl: './project-coordinator-requirements.component.html',
  styleUrls: ['./project-coordinator-requirements.component.scss']
})
export class ProjectCoordinatorRequirementsComponent {
  private readonly designService = inject(DesignService);

  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'requirementId', direction: 'desc', keyword: '' });
  requirements = signal<DesignRequirement[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);

  totalRequirements = computed(() => this.totalElements());
  pendingReview = computed(() => this.requirements().filter((item) => ['PENDING', 'IN_REVIEW', 'UNDER_REVIEW'].includes((item.status || '').toUpperCase())).length);
  assignedCount = computed(() => this.requirements().filter((item) => ['ASSIGNED', 'APPROVED'].includes((item.status || '').toUpperCase())).length);
  completedCount = computed(() => this.requirements().filter((item) => ['COMPLETED', 'CLOSED'].includes((item.status || '').toUpperCase())).length);

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getRequirements(this.query()).subscribe({
      next: (response) => {
        this.requirements.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load buyer requirements.');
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

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  trackByRequirement(_: number, item: DesignRequirement) {
    return item.requirementId;
  }
}
