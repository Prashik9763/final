import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerBatch, ManufacturerChip, ManufacturerEvent, ManufacturerRfq } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

type ProductionRequestStatus = 'Pending' | 'Accepted' | 'Rejected';
type LegacyProductionStatus = 'Completed' | 'Halted';

interface ProductionRequestRow {
  requestId: string;
  buyer: string;
  chipType: string;
  quantity: number | null;
  productionTeam: string;
  status: ProductionRequestStatus;
  source: ManufacturerRfq;
}

@Component({
  selector: 'app-production-management',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './production-management.component.html',
  styleUrls: ['./production-management.component.scss']
})
export class ProductionManagementComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);
  private destroyRef = inject(DestroyRef);

  batches = signal<ManufacturerBatch[]>([]);
  requestRows = signal<ProductionRequestRow[]>([]);
  chips = signal<ManufacturerChip[]>([]);
  events = signal<ManufacturerEvent[]>([]);
  selectedBatch = signal<ManufacturerBatch | null>(null);
  selectedBatchStatus = signal<LegacyProductionStatus>('Halted');
  statusPopupOpen = signal(false);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  visibleBatches = computed(() =>
    this.batches().map((batch) => ({
      ...batch,
      legacyStatus: this.toLegacyStatus(batch.status)
    }))
  );

  batchForm = this.fb.nonNullable.group({
    batchCode: ['', [Validators.required, Validators.minLength(2)]],
    chipName: ['', [Validators.required, Validators.minLength(2)]],
    quantity: [1, [Validators.required, Validators.min(1)]]
  });

  updateForm = this.fb.nonNullable.group({
    quantity: [1, [Validators.required, Validators.min(1)]],
    progressPercentage: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
    status: ['HALTED', Validators.required]
  });

  constructor() {
    this.manufacturerService.rfqUpdates$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.loadRequests());
    this.loadPage();
  }

  loadPage(): void {
    this.error.set(null);
    this.loading.set(true);
    this.manufacturerService.getActiveChips().subscribe({ next: (chips) => this.chips.set(chips) });
    this.manufacturerService.getBatches({ page: 0, size: 12, sortBy: 'batchCode', direction: 'desc' }).subscribe({
      next: (response) => {
        const companyId = this.authService.currentUser()?.companyId;
        this.batches.set((response.content ?? []).filter((batch) => !companyId || batch.manufacturerCompanyId === companyId));
        this.loadRequests();
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load production batches.');
        this.loading.set(false);
      }
    });
  }

  loadRequests(): void {
    this.manufacturerService.getRfqs({ page: 0, size: 50, sortBy: 'rfqId', direction: 'desc' }).subscribe({
      next: (response) => {
        const companyId = this.authService.currentUser()?.companyId;
        const rfqs = (response.content ?? []).filter((rfq) => !companyId || rfq.supplierCompanyId === companyId);
        if (!rfqs.length) {
          this.requestRows.set([]);
          return;
        }

        const requests = rfqs.map((rfq) => this.toRequestRow(rfq));
        this.requestRows.set(requests);
      },
      error: () => this.requestRows.set([])
    });
  }

  createBatch(): void {
    const user = this.authService.currentUser();
    if (!user?.companyId || !user.userId || this.batchForm.invalid) {
      this.batchForm.markAllAsTouched();
      return;
    }

    const { chipName, batchCode, quantity } = this.batchForm.getRawValue();
    const chip = this.chips().find((item) => item.chipName.trim().toLowerCase() === chipName.trim().toLowerCase());
    if (!chip) {
      this.error.set('Select a chip name that exists in the active catalog.');
      return;
    }

    this.manufacturerService.createBatch({
      chipId: chip.chipId,
      manufacturerCompanyId: user.companyId,
      createdBy: user.userId,
      batchCode,
      quantity
    }).subscribe({
      next: (createdBatch) => {
        this.success.set('Production batch created successfully.');
        this.batchForm.reset({ batchCode: '', chipName: '', quantity: 1 });
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to create batch.')
    });
  }

  selectBatch(batch: ManufacturerBatch): void {
    this.selectedBatch.set(batch);
    this.selectedBatchStatus.set(this.toLegacyStatus(batch.status));
    this.updateForm.setValue({
      quantity: batch.quantity,
      progressPercentage: batch.progressPercentage,
      status: this.fromLegacyStatus(this.selectedBatchStatus())
    });
    this.manufacturerService.getEventsByBatch(batch.batchId, 0, 10).subscribe({
      next: (response) => this.events.set(response.content ?? []),
      error: () => this.events.set([])
    });
  }

  openStatusPopup(batch: ManufacturerBatch): void {
    this.selectBatch(batch);
    this.statusPopupOpen.set(true);
  }

  closeStatusPopup(): void {
    this.statusPopupOpen.set(false);
  }

  saveBatchUpdate(): void {
    const batch = this.selectedBatch();
    if (!batch || this.updateForm.invalid) {
      this.updateForm.markAllAsTouched();
      return;
    }

    this.manufacturerService.updateBatch(batch.batchId, this.updateForm.getRawValue()).subscribe({
      next: () => {
        this.success.set('Batch updated successfully.');
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to update batch.')
    });
  }

  updateProductionStatus(): void {
    const batch = this.selectedBatch();
    if (!batch) {
      return;
    }

    this.manufacturerService.updateBatch(batch.batchId, {
      quantity: batch.quantity,
      progressPercentage: this.statusToProgress(this.selectedBatchStatus()),
      status: this.fromLegacyStatus(this.selectedBatchStatus())
    }).subscribe({
      next: () => {
        this.success.set('Production status updated successfully.');
        this.closeStatusPopup();
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to update production status.')
    });
  }

  startBatch(batchId: string): void {
    this.manufacturerService.startBatch(batchId).subscribe({
      next: () => {
        this.success.set('Batch started successfully.');
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to start batch.')
    });
  }

  completeBatch(batchId: string): void {
    this.manufacturerService.completeBatch(batchId).subscribe({
      next: () => {
        this.success.set('Batch completed successfully.');
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to complete batch.')
    });
  }

  trackByBatchCode(_: number, batch: { batchCode: string }): string {
    return batch.batchCode;
  }

  trackByRequestId(_: number, request: ProductionRequestRow): string {
    return request.requestId;
  }

  private toLegacyStatus(status: string): LegacyProductionStatus {
    switch (status) {
      case 'COMPLETED':
        return 'Completed';
      case 'HALTED':
      case 'INACTIVE':
      case 'STOPPED':
        return 'Halted';
      default:
        return 'Halted';
    }
  }

  private fromLegacyStatus(status: LegacyProductionStatus): string {
    switch (status) {
      case 'Completed':
        return 'COMPLETED';
      case 'Halted':
      default:
        return 'HALTED';
    }
  }

  private statusToProgress(status: LegacyProductionStatus): number {
    switch (status) {
      case 'Completed':
        return 100;
      case 'Halted':
      default:
        return 0;
    }
  }

  private toRequestRow(rfq: ManufacturerRfq): ProductionRequestRow {
    return {
      requestId: rfq.rfqId,
      buyer: rfq.buyerCompanyName,
      chipType: rfq.requirementTitle || rfq.rfqType,
      quantity: null,
      productionTeam: rfq.supplierCompanyName || '-',
      status: this.toLegacyRequestStatus(rfq.status),
      source: rfq
    };
  }

  private toLegacyRequestStatus(status: string): ProductionRequestStatus {
    const normalized = (status || '').toUpperCase();
    if (normalized === 'APPROVED') return 'Accepted';
    if (normalized === 'REJECTED' || normalized === 'CANCELLED') return 'Rejected';
    return 'Pending';
  }
}
