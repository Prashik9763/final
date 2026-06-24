import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { ManufacturerAnalyticsReport } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-admin-reports',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './manufacturer-admin-reports.component.html',
  styleUrls: ['./manufacturer-admin-reports.component.scss']
})
export class ManufacturerAdminReportsComponent {
  private readonly manufacturerService = inject(ManufacturerService);

  reports = signal<ManufacturerAnalyticsReport[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  selectedReport = signal<ManufacturerAnalyticsReport | null>(null);
  sortDirection = signal<'asc' | 'desc'>('desc');
  productionReportCount = computed(() => this.reports().filter((report) => report.reportType?.toLowerCase().includes('production')).length);
  qcReportCount = computed(() => this.reports().filter((report) => report.reportType?.toLowerCase().includes('qc')).length);
  companyCount = computed(() => new Set(this.reports().map((report) => report.companyId)).size);

  sortedReports = computed(() => [...this.reports()].sort((a, b) => {
    const left = new Date(a.generatedAt).getTime();
    const right = new Date(b.generatedAt).getTime();
    return this.sortDirection() === 'desc' ? right - left : left - right;
  }));

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.manufacturerService.getAnalyticsReports(0, 50).subscribe({
      next: (response) => {
        this.reports.set(response.content ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load reports.');
        this.loading.set(false);
      }
    });
  }

  openReport(report: ManufacturerAnalyticsReport) {
    this.selectedReport.set(report);
  }

  closeReport() {
    this.selectedReport.set(null);
  }

  deleteReport(report: ManufacturerAnalyticsReport) {
    this.error.set(null);
    this.success.set(null);
    this.manufacturerService.deleteAnalyticsReport(report.analyticsId).subscribe({
      next: () => {
        this.success.set('Report deleted successfully.');
        if (this.selectedReport()?.analyticsId === report.analyticsId) {
          this.selectedReport.set(null);
        }
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete report.')
    });
  }

  reportCode(analyticsId: string) {
    const compact = (analyticsId || '').replace(/-/g, '').toUpperCase();
    return `RPT-${compact.slice(0, 8)}`;
  }
}
