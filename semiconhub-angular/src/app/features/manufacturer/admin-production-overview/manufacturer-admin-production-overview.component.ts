import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ManufacturerBatch, ManufacturerEvent } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-admin-production-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manufacturer-admin-production-overview.component.html',
  styleUrls: ['./manufacturer-admin-production-overview.component.scss']
})
export class ManufacturerAdminProductionOverviewComponent {
  private readonly manufacturerService = inject(ManufacturerService);

  batches = signal<ManufacturerBatch[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  recentEvents = signal<ManufacturerEvent[]>([]);
  pageSize = signal(10);
  sortDirection = signal<'asc' | 'desc'>('desc');
  departmentLoadEndpointGap = 'Backend gap: production batches do not expose a department field or a department-load endpoint for Manufacturer Admin.';

  runningBatches = computed(() => this.batches().filter((item) => ['IN_PROGRESS', 'STARTED'].includes(item.status?.toUpperCase() ?? '')));
  completedBatches = computed(() => this.batches().filter((item) => item.status?.toUpperCase() === 'COMPLETED'));
  pendingBatches = computed(() => this.batches().filter((item) => !['COMPLETED', 'STARTED', 'IN_PROGRESS'].includes(item.status?.toUpperCase() ?? '')));
  completionRate = computed(() => this.calculateRate(this.completedBatches().length, this.batches().length));
  runningRate = computed(() => this.calculateRate(this.runningBatches().length, this.batches().length));

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.manufacturerService.getBatches({
      page: 0,
      size: this.pageSize(),
      sortBy: 'batchCode',
      direction: this.sortDirection()
    }).subscribe({
      next: (response) => {
        const batches = response.content ?? [];
        this.batches.set(batches);
        this.loadRecentEvents(batches);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load production overview.');
        this.loading.set(false);
      }
    });
  }

  progressWidth(value: number): string {
    return `${Math.max(0, Math.min(100, value))}%`;
  }

  statusVariant(status: string | undefined): 'success' | 'warn' | 'danger' {
    switch ((status ?? '').toUpperCase()) {
      case 'COMPLETED':
        return 'success';
      case 'INACTIVE':
      case 'HALTED':
      case 'FAILED':
        return 'danger';
      default:
        return 'warn';
    }
  }

  private calculateRate(value: number, total: number): number {
    return total ? Math.round((value / total) * 100) : 0;
  }

  private loadRecentEvents(batches: ManufacturerBatch[]) {
    const activeBatches = batches.slice(0, 5);
    if (!activeBatches.length) {
      this.recentEvents.set([]);
      return;
    }

    forkJoin(
      activeBatches.map((batch) =>
        this.manufacturerService.getEventsByBatch(batch.batchId, 0, 3).pipe(
          catchError(() => of({ content: [] } as any))
        )
      )
    ).subscribe((responses) => {
      this.recentEvents.set(
        responses
          .flatMap((response) => response.content ?? [])
          .slice(0, 8)
      );
    });
  }
}
