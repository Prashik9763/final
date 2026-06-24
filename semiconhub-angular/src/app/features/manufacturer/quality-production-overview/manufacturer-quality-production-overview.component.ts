import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ManufacturerBatch, ManufacturerQcReport } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-quality-production-overview',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manufacturer-quality-production-overview.component.html',
  styleUrls: ['./manufacturer-quality-production-overview.component.scss']
})
export class ManufacturerQualityProductionOverviewComponent {
  private readonly manufacturerService = inject(ManufacturerService);
  private readonly router = inject(Router);

  batches = signal<ManufacturerBatch[]>([]);
  qcReports = signal<ManufacturerQcReport[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  selectedBatch = signal<ManufacturerBatch | null>(null);
  selectedBatchReports = signal<ManufacturerQcReport[]>([]);
  reviewLoading = signal(false);
  pageIndex = signal(0);
  pageSize = signal(10);
  totalElements = signal(0);

  runningBatches = computed(() => this.batches().filter((item) => ['ACTIVE', 'IN_PROGRESS', 'STARTED'].includes(item.status?.toUpperCase() ?? '')));
  completedBatches = computed(() => this.batches().filter((item) => item.status?.toUpperCase() === 'COMPLETED'));
  pendingInspection = computed(() => this.batches().filter((item) => !this.hasFinishedQc(item.batchCode)));
  failedQcCount = computed(() =>
    this.qcReports().filter((report) => report.qcStatus?.toUpperCase() === 'FAILED').length
  );
  approvedCount = computed(() =>
    this.selectedBatchReports().filter((report) => report.qcStatus?.toUpperCase() === 'PASSED').length
  );
  rejectedCount = computed(() =>
    this.qcReports().filter((report) => report.qcStatus?.toUpperCase() === 'FAILED').length
  );
  pendingQcCount = computed(() =>
    this.qcReports().filter((report) => ['PENDING', 'RETEST_REQUIRED'].includes(report.qcStatus?.toUpperCase() ?? '')).length
  );
  recentActivities = computed(() =>
    this.batches()
      .slice(0, 4)
      .map((batch) => {
        if (this.hasFailedQc(batch.batchCode)) {
          return `Defect identified in ${batch.batchCode}`;
        }
        if (this.hasFinishedQc(batch.batchCode)) {
          return `${batch.batchCode} approved successfully`;
        }
        return `QC inspection started for ${batch.batchCode}`;
      })
  );

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      batches: this.manufacturerService.getBatches({
        page: this.pageIndex(),
        size: this.pageSize(),
        sortBy: 'batchCode',
        direction: 'desc'
      }),
      qcReports: this.manufacturerService.getQcReports({
        page: 0,
        size: 50,
        sortBy: 'qcReportId',
        direction: 'desc'
      })
    }).subscribe({
        next: ({ batches, qcReports }) => {
          this.batches.set(batches.content ?? []);
          this.qcReports.set(qcReports.content ?? []);
          this.totalElements.set(batches.totalElements ?? 0);
          const firstBatch = batches.content?.[0] ?? null;
          this.loading.set(false);
          if (firstBatch) {
            this.reviewBatch(firstBatch);
          } else {
            this.selectedBatch.set(null);
            this.selectedBatchReports.set([]);
          }
        },
        error: (err) => {
          this.error.set(err.message || 'Failed to load quality production overview.');
          this.loading.set(false);
        }
      });
  }

  reviewBatch(batch: ManufacturerBatch): void {
    this.selectedBatch.set(batch);
    this.reviewLoading.set(true);
    this.manufacturerService.getQcReportsByBatch(batch.batchId, 0, 10).subscribe({
      next: (response) => {
        this.selectedBatchReports.set(response.content ?? []);
        this.reviewLoading.set(false);
      },
      error: () => {
        this.selectedBatchReports.set([]);
        this.reviewLoading.set(false);
      }
    });
  }

  openQualityReports(): void {
    this.router.navigate(['/manufacturer/quality']);
  }

  nextPage(): void {
    if ((this.pageIndex() + 1) * this.pageSize() < this.totalElements()) {
      this.pageIndex.update((value) => value + 1);
      this.load();
    }
  }

  prevPage(): void {
    if (this.pageIndex() > 0) {
      this.pageIndex.update((value) => value - 1);
      this.load();
    }
  }

  statusVariant(status: string | undefined): 'success' | 'warn' | 'danger' {
    switch ((status ?? '').toUpperCase()) {
      case 'COMPLETED':
        return 'success';
      case 'FAILED':
      case 'INACTIVE':
        return 'danger';
      default:
        return 'warn';
    }
  }

  qcBadgeVariant(status: string | undefined): 'success' | 'warn' | 'danger' {
    switch ((status ?? '').toUpperCase()) {
      case 'PASS':
      case 'PASSED':
        return 'success';
      case 'FAIL':
      case 'FAILED':
        return 'danger';
      default:
        return 'warn';
    }
  }

  private hasFinishedQc(batchCode: string): boolean {
    return this.qcReports().some((report) => report.batchCode === batchCode && report.qcStatus?.toUpperCase() === 'PASSED');
  }

  private hasFailedQc(batchCode: string): boolean {
    return this.qcReports().some((report) => report.batchCode === batchCode && report.qcStatus?.toUpperCase() === 'FAILED');
  }
}
