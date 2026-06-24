import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { BuyerService } from '../buyer.service';
import { BuyerFeasibility } from '../buyer.models';

@Component({
  selector: 'app-buyer-feasibility-review',
  standalone: true,
  imports: [CommonModule, CurrencyPipe],
  templateUrl: './buyer-feasibility-review.component.html',
  styleUrls: ['./buyer-feasibility-review.component.scss']
})
export class BuyerFeasibilityReviewComponent {
  private buyerService = inject(BuyerService);
  items = signal<BuyerFeasibility[]>([]);
  error = signal<string | null>(null);
  approvedCount = signal(0);
  pendingCount = signal(0);

  constructor() {
    this.buyerService.getFeasibilityPage({ page: 0, size: 50, sortBy: 'feasibilityId', direction: 'desc' }).subscribe({
      next: (response) => {
        const items = response.content ?? [];
        this.items.set(items);
        this.approvedCount.set(items.filter((item) => this.normalizeStatus(item.feasibilityStatus) === 'APPROVED').length);
        this.pendingCount.set(items.filter((item) => this.normalizeStatus(item.feasibilityStatus) === 'PENDING').length);
      },
      error: (err) => this.error.set(err.message || 'Failed to load feasibility reviews.')
    });
  }

  statusClass(status: string | null | undefined): string {
    const normalized = this.normalizeStatus(status);
    if (normalized === 'APPROVED') {
      return 'approved';
    }
    if (normalized === 'PENDING') {
      return 'pending';
    }
    return normalized.toLowerCase();
  }

  private normalizeStatus(status: string | null | undefined): string {
    return (status ?? '').trim().toUpperCase();
  }
}
