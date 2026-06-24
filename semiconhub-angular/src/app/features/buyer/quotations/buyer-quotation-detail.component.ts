import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { Quotation } from '../buyer.models';

@Component({
  selector: 'app-buyer-quotation-detail',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, RouterLink],
  templateUrl: './buyer-quotation-detail.component.html',
  styleUrls: ['./buyer-quotation-detail.component.scss']
})
export class BuyerQuotationDetailComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly buyerService = inject(BuyerService);

  quotation = signal<Quotation | null>(null);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  loading = signal(false);

  summaryCards = () => {
    const quotation = this.quotation();
    if (!quotation) {
      return [];
    }

    return [
      { label: 'Supplier', value: quotation.quotedByName || 'Unknown' },
      { label: 'RFQ', value: quotation.rfqId },
      { label: 'Quoted Price', value: `${quotation.quotedPrice}` },
      { label: 'Delivery', value: quotation.estimatedDelivery || 'Not provided' }
    ];
  };

  constructor() {
    this.load();
  }

  load(): void {
    const quotationId = this.route.snapshot.paramMap.get('quotationId');
    if (!quotationId) {
      this.error.set('Quotation id is missing.');
      return;
    }

    this.loading.set(true);
    this.error.set(null);

    this.buyerService.getQuotationById(quotationId).subscribe({
      next: (quotation) => {
        this.quotation.set(quotation);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load quotation details.');
        this.loading.set(false);
      }
    });
  }

  approve(): void {
    const quotationId = this.quotation()?.quotationId;
    if (!quotationId) {
      return;
    }

    this.buyerService.approveQuotation(quotationId).subscribe({
      next: () => {
        this.success.set('Quotation approved successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to approve quotation.')
    });
  }

  reject(): void {
    const quotationId = this.quotation()?.quotationId;
    if (!quotationId) {
      return;
    }

    this.buyerService.rejectQuotation(quotationId).subscribe({
      next: () => {
        this.success.set('Quotation rejected successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to reject quotation.')
    });
  }
}
