import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { catchError, forkJoin, map, of } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerRequirement, ManufacturerRfq } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

type ProductionRequestStatus = 'Pending' | 'Accepted' | 'Rejected';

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
  selector: 'app-production-requests',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './production-requests.component.html',
  styleUrls: ['./production-requests.component.scss']
})
export class ProductionRequestsComponent {
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);

  requestRows = signal<ProductionRequestRow[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  visibleRequestRows = computed(() => this.requestRows());

  constructor() {
    this.loadRequests();
  }

  loadRequests(): void {
    this.loading.set(true);
    this.error.set(null);

    this.manufacturerService.getRfqs({ page: 0, size: 50, sortBy: 'rfqId', direction: 'desc' }).subscribe({
      next: (response) => {
        const companyId = this.authService.currentUser()?.companyId;
        const rfqs = (response.content ?? []).filter((rfq) => !companyId || rfq.supplierCompanyId === companyId);

        if (!rfqs.length) {
          this.requestRows.set([]);
          this.loading.set(false);
          return;
        }

        forkJoin(rfqs.map((rfq) => this.toRequestRow(rfq))).subscribe({
          next: (rows) => {
            this.requestRows.set(rows);
            this.loading.set(false);
          },
          error: (err) => {
            this.error.set(err.message || 'Failed to load production requests.');
            this.loading.set(false);
          }
        });
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load production requests.');
        this.loading.set(false);
      }
    });
  }

  approveRequest(row: ProductionRequestRow): void {
    this.updateRequestStatus(row, 'APPROVED', 'Accepted');
  }

  rejectRequest(row: ProductionRequestRow): void {
    this.updateRequestStatus(row, 'REJECTED', 'Rejected');
  }

  createBatch(row: ProductionRequestRow): void {
    this.success.set(`Use Production Management to create a batch for request ${this.requestCode(row.requestId)}.`);
  }

  trackByRequestId(_: number, row: ProductionRequestRow): string {
    return row.requestId;
  }

  requestCode(id: string): string {
    const normalized = id.replace(/-/g, '').toUpperCase();
    return normalized ? `REQ-${normalized.slice(0, 8)}` : '-';
  }

  private toRequestRow(rfq: ManufacturerRfq) {
    return this.manufacturerService.getRequirement(rfq.requirementId).pipe(
      catchError(() => of(null)),
      map((requirement) => this.mapRequestRow(rfq, requirement))
    );
  }

  private mapRequestRow(rfq: ManufacturerRfq, requirement: ManufacturerRequirement | null): ProductionRequestRow {
    return {
      requestId: rfq.rfqId,
      buyer: requirement?.buyerCompanyName || rfq.buyerCompanyName,
      chipType: requirement?.chipCategory || requirement?.title || rfq.requirementTitle || rfq.rfqType,
      quantity: requirement?.quantity ?? null,
      productionTeam: rfq.supplierCompanyName || '-',
      status: this.toLegacyStatus(rfq.status),
      source: rfq
    };
  }

  private updateRequestStatus(row: ProductionRequestRow, status: 'APPROVED' | 'REJECTED', legacyStatus: ProductionRequestStatus): void {
    this.manufacturerService.updateRfq(row.requestId, {
      rfqType: row.source.rfqType,
      priority: row.source.priority,
      status
    }).subscribe({
      next: (updatedRfq) => {
        this.requestRows.update((rows) =>
          rows.map((item) => (item.requestId === row.requestId ? { ...item, status: legacyStatus, source: updatedRfq } : item))
        );
        this.success.set(`Production request ${this.requestCode(row.requestId)} ${legacyStatus.toLowerCase()}.`);
      },
      error: (err) => this.error.set(err.message || 'Failed to update production request.')
    });
  }

  private toLegacyStatus(status: string): ProductionRequestStatus {
    switch (status) {
      case 'APPROVED':
        return 'Accepted';
      case 'REJECTED':
      case 'CANCELLED':
        return 'Rejected';
      default:
        return 'Pending';
    }
  }
}
