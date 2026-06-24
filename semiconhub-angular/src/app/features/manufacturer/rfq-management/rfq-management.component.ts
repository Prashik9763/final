import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { ManufacturerFeasibility, ManufacturerRequirement, ManufacturerRfq } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

type LegacyRfqStatus = 'Pending' | 'Approved' | 'Rejected';
type FeasibilityStatus = 'Pending' | 'Approved' | 'Rejected';

interface RfqTableRow {
  rfqId: string;
  buyer: string;
  chipType: string;
  quantity: number | null;
  budget: number | null;
  status: LegacyRfqStatus;
  source: ManufacturerRfq;
  requirement: ManufacturerRequirement | null;
}

interface FeasibilityRow {
  feasibilityId: string;
  requestId: string;
  productionTeam: string;
  status: FeasibilityStatus;
  source: ManufacturerFeasibility;
}

@Component({
  selector: 'app-rfq-management',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './rfq-management.component.html',
  styleUrls: ['./rfq-management.component.scss']
})
export class RfqManagementComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);

  rfqs = signal<ManufacturerRfq[]>([]);
  feasibility = signal<ManufacturerFeasibility[]>([]);
  feasibilityStatusOverrides = signal<Record<string, FeasibilityStatus>>({});
  rfqRows = signal<RfqTableRow[]>([]);
  selectedFeasibility = signal<FeasibilityRow | null>(null);
  searchTerm = signal('');
  productionPopupOpen = signal(false);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  fetchedDetails = signal<RfqTableRow | null>(null);

  fetchForm = this.fb.nonNullable.group({
    requestId: ['', Validators.required]
  });

  productionForm = this.fb.nonNullable.group({
    productionTeam: ['', Validators.required],
    batchId: ['', Validators.required],
    productionDate: ['', Validators.required],
    productionNotes: ['']
  });

  filteredRfqRows = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    if (!term) {
      return this.rfqRows();
    }
    return this.rfqRows().filter((row) =>
      [row.rfqId, this.requestCode(row.rfqId), row.buyer, row.chipType, String(row.quantity ?? ''), row.status]
        .some((value) => value.toLowerCase().includes(term))
    );
  });

  feasibilityRows = computed<FeasibilityRow[]>(() => this.feasibility().map((item) => ({
    feasibilityId: item.feasibilityId,
    requestId: item.requirementId,
    productionTeam: item.analystName || 'Unassigned',
    status: this.feasibilityStatusOverrides()[item.feasibilityId] || this.toLegacyStatus(item.feasibilityStatus),
    source: item
  })));

  constructor() {
    this.loadPage();
  }

  loadPage(): void {
    this.loading.set(true);
    this.manufacturerService.getRfqs({ page: 0, size: 20, sortBy: 'rfqId', direction: 'desc' }).subscribe({
      next: (response) => {
        const rfqs = response.content ?? [];
        this.rfqs.set(rfqs);
        this.loadRfqRows(rfqs);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load RFQs.');
        this.loading.set(false);
      }
    });

    this.manufacturerService.getFeasibility({ page: 0, size: 20, sortBy: 'feasibilityId', direction: 'desc' }).subscribe({
      next: (response) => this.feasibility.set(response.content ?? [])
    });
  }

  setSearchTerm(value: string): void {
    this.searchTerm.set(value);
  }

  approveRfq(rfqId: string): void {
    this.patchRfqStatus(rfqId, 'APPROVED', () => {
      this.success.set(`${this.requestCode(rfqId)} approved and moved to feasibility review.`);
    });
  }

  rejectRfq(rfqId: string): void {
    this.patchRfqStatus(rfqId, 'REJECTED');
  }

  openRfq(row: RfqTableRow): void {
    this.error.set(null);
    this.fetchedDetails.set(row);
    this.fetchForm.patchValue({ requestId: this.requestCode(row.rfqId) });
  }

  fetchRfqDetails(): void {
    const requestId = this.fetchForm.getRawValue().requestId.trim();
    if (!requestId) {
      this.fetchForm.markAllAsTouched();
      return;
    }
    const match = this.rfqRows().find((row) =>
      row.rfqId.toLowerCase() === requestId.toLowerCase()
      || this.requestCode(row.rfqId).toLowerCase() === requestId.toLowerCase()
    );
    if (!match) {
      this.error.set('Enter a valid Request ID from the RFQ table.');
      return;
    }
    this.error.set(null);
    this.fetchedDetails.set(match);
  }

  handleFeasibilityStatusChange(row: FeasibilityRow, status: string): void {
    const nextStatus = this.toLegacyStatus(status);
    const previousStatus = row.status;
    const apiStatus = nextStatus.toUpperCase();

    this.error.set(null);
    this.success.set(null);
    this.setFeasibilityOverride(row.feasibilityId, nextStatus);

    this.manufacturerService.updateFeasibilityStatus(row.feasibilityId, {
      feasibilityStatus: apiStatus,
      estimatedCost: row.source.estimatedCost,
      estimatedDurationDays: row.source.estimatedDurationDays,
      remarks: row.source.remarks
    }).subscribe({
      next: (updated) => {
        this.feasibility.update((items) => items.map((item) => item.feasibilityId === updated.feasibilityId ? updated : item));
        this.success.set(`Feasibility ${row.feasibilityId} marked ${nextStatus}.`);
      },
      error: (err) => {
        this.setFeasibilityOverride(row.feasibilityId, previousStatus);
        this.error.set(err.message || 'Failed to update feasibility status.');
      }
    });
  }

  openProductionPopup(row: FeasibilityRow): void {
    this.selectedFeasibility.set(row);
    this.productionForm.patchValue({
      productionTeam: row.productionTeam,
      batchId: '',
      productionDate: '',
      productionNotes: ''
    });
    this.productionPopupOpen.set(true);
  }

  closeProductionPopup(): void {
    this.productionPopupOpen.set(false);
  }

  sendToProduction(): void {
    const row = this.selectedFeasibility();
    if (!row || this.productionForm.invalid) {
      this.productionForm.markAllAsTouched();
      return;
    }

    const rfq = this.rfqs().find((item) => item.requirementId === row.requestId);
    if (!rfq) {
      this.error.set('No linked RFQ found for this feasibility request.');
      return;
    }

    this.manufacturerService.updateRfq(rfq.rfqId, {
      rfqType: rfq?.rfqType ?? 'RFQ',
      priority: rfq?.priority ?? 'MEDIUM',
      status: 'APPROVED'
    }).subscribe({
      next: () => {
        this.success.set(`Production handoff confirmed for ${this.requestCode(rfq.rfqId)}. It is now visible in Production Requests.`);
        this.closeProductionPopup();
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to confirm production handoff.')
    });
  }

  private patchRfqStatus(rfqId: string, status: 'APPROVED' | 'REJECTED', onSuccess?: () => void): void {
    const rfq = this.rfqs().find((item) => item.rfqId === rfqId);
    if (!rfq) {
      return;
    }

    this.manufacturerService.updateRfq(rfqId, {
      rfqType: rfq.rfqType,
      priority: rfq.priority,
      status
    }).subscribe({
      next: () => {
        this.success.set(`${this.requestCode(rfqId)} ${status.toLowerCase()} successfully.`);
        this.loadPage();
        onSuccess?.();
      },
      error: (err) => this.error.set(err.message || 'Failed to update RFQ status.')
    });
  }

  private loadRfqRows(rfqs: ManufacturerRfq[]): void {
    if (!rfqs.length) {
      this.rfqRows.set([]);
      this.loading.set(false);
      return;
    }

    forkJoin(rfqs.map((rfq) => this.toLiveRow(rfq))).subscribe({
      next: (rows) => {
        this.rfqRows.set(rows);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load RFQ requirement details.');
        this.rfqRows.set(rfqs.map((rfq) => this.toLiveRowFromRequirement(rfq, null)));
        this.loading.set(false);
      }
    });
  }

  private toLiveRow(rfq: ManufacturerRfq) {
    if (!rfq.requirementId) {
      return of(this.toLiveRowFromRequirement(rfq, null));
    }

    return this.manufacturerService.getRequirement(rfq.requirementId).pipe(
      map((requirement) => this.toLiveRowFromRequirement(rfq, requirement)),
      catchError(() => of(this.toLiveRowFromRequirement(rfq, null)))
    );
  }

  private toLiveRowFromRequirement(rfq: ManufacturerRfq, requirement: ManufacturerRequirement | null): RfqTableRow {
    return {
      rfqId: rfq.rfqId,
      buyer: requirement?.buyerCompanyName || rfq.buyerCompanyName || '-',
      chipType: requirement?.chipCategory || requirement?.title || rfq.requirementTitle || rfq.rfqType || '-',
      quantity: requirement?.quantity ?? null,
      budget: requirement?.budget ?? null,
      status: this.toLegacyStatus(rfq.status),
      source: rfq,
      requirement
    };
  }

  private toLegacyStatus(status: string | null | undefined): LegacyRfqStatus {
    const normalized = status?.toUpperCase() ?? '';
    if (normalized === 'APPROVED' || normalized === 'ACCEPTED') {
      return 'Approved';
    }
    if (normalized === 'REJECTED' || normalized === 'CANCELLED') {
      return 'Rejected';
    }
    return 'Pending';
  }

  private setFeasibilityOverride(feasibilityId: string, status: FeasibilityStatus): void {
    this.feasibilityStatusOverrides.update((current) => ({
      ...current,
      [feasibilityId]: status
    }));
  }

  requestCode(id: string): string {
    return this.shortCode('REQ', id);
  }

  feasibilityCode(id: string): string {
    return this.shortCode('FEA', id);
  }

  requirementCode(id: string): string {
    return this.shortCode('BRF', id);
  }

  trackByRfq(_: number, row: RfqTableRow): string {
    return row.rfqId;
  }

  trackByFeasibility(_: number, row: FeasibilityRow): string {
    return row.feasibilityId;
  }

  private shortCode(prefix: string, id: string | null | undefined): string {
    const normalized = (id ?? '').replace(/-/g, '').toUpperCase();
    return normalized ? `${prefix}-${normalized.slice(0, 8)}` : '-';
  }
}
