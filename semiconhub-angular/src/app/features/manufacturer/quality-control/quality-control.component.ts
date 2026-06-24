import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerBatch, ManufacturerQcReport } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-quality-control',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './quality-control.component.html',
  styleUrls: ['./quality-control.component.scss']
})
export class QualityControlComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);

  reports = signal<ManufacturerQcReport[]>([]);
  batches = signal<ManufacturerBatch[]>([]);
  selectedReport = signal<ManufacturerQcReport | null>(null);
  previewOpen = signal(false);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    batchId: ['', Validators.required],
    chipName: [''],
    inspectorName: [''],
    qcStatus: ['PASSED', Validators.required],
    defectNotes: ['']
  });

  constructor() {
    this.loadPage();
  }

  loadPage(): void {
    this.loading.set(true);
    this.manufacturerService.getBatches({ page: 0, size: 50, sortBy: 'batchCode', direction: 'desc' }).subscribe({
      next: (response) => this.batches.set(response.content ?? [])
    });
    this.manufacturerService.getQcReports({ page: 0, size: 20, sortBy: 'qcReportId', direction: 'desc' }).subscribe({
      next: (response) => {
        this.reports.set(response.content ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load QC reports.');
        this.loading.set(false);
      }
    });
  }

  createReport(): void {
    const user = this.authService.currentUser();
    const selectedBatch = this.batches().find((batch) => batch.batchId === this.form.getRawValue().batchId);
    if (!user?.userId || this.form.invalid || !selectedBatch) {
      this.form.markAllAsTouched();
      if (!selectedBatch) {
        this.error.set('Select a valid batch before generating the QC report.');
      }
      return;
    }

    this.manufacturerService.createQcReport({
      batchId: selectedBatch.batchId,
      inspectorId: user.userId,
      qcStatus: this.form.getRawValue().qcStatus,
      defectNotes: this.form.getRawValue().defectNotes
    }).subscribe({
      next: (report) => {
        this.success.set('QC report created successfully.');
        this.selectedReport.set(report);
        this.form.reset({ batchId: '', chipName: '', inspectorName: '', qcStatus: 'PASSED', defectNotes: '' });
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to create QC report.')
    });
  }

  syncBatchDetails(batchId: string): void {
    const batch = this.batches().find((item) => item.batchId === batchId);
    const inspectorName = this.authService.currentUser()?.fullName ?? '';
    this.form.patchValue({
      chipName: batch?.chipName ?? '',
      inspectorName
    });
  }

  transition(reportId: string, action: 'pass' | 'fail' | 'retest'): void {
    const call = action === 'pass'
      ? this.manufacturerService.passQcReport(reportId)
      : action === 'fail'
        ? this.manufacturerService.failQcReport(reportId)
        : this.manufacturerService.retestQcReport(reportId);

    call.subscribe({
      next: () => {
        this.success.set(`QC report marked ${action}.`);
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to update QC report.')
    });
  }

  openPreview(report: ManufacturerQcReport): void {
    this.selectedReport.set(report);
    this.previewOpen.set(true);
  }

  closePreview(): void {
    this.previewOpen.set(false);
  }

  shareReport(report: ManufacturerQcReport): void {
    this.success.set(`QC report ${this.reportCode(report.qcReportId)} shared with Manufacturer Admin.`);
  }

  printReport(): void {
    window.print();
  }

  reportCode(reportId: string): string {
    return this.shortCode('QCR', reportId);
  }

  batchDisplay(report: ManufacturerQcReport): string {
    return report.batchCode || this.shortCode('BCH', report.batchId);
  }

  statusLabel(status: string | null | undefined): string {
    switch ((status ?? '').toUpperCase()) {
      case 'PASSED':
        return 'Approved';
      case 'FAILED':
        return 'Rejected';
      case 'RETEST_REQUIRED':
        return 'Re-Testing';
      default:
        return status || '-';
    }
  }

  private shortCode(prefix: string, id: string | null | undefined): string {
    const normalized = (id ?? '').replace(/-/g, '').toUpperCase();
    return normalized ? `${prefix}-${normalized.slice(0, 8)}` : '-';
  }
}
