import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { Quotation } from '../buyer.models';

@Component({
  selector: 'app-buyer-compare-quotes',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, RouterLink],
  templateUrl: './buyer-compare-quotes.component.html',
  styleUrls: ['./buyer-compare-quotes.component.scss']
})
export class BuyerCompareQuotesComponent {
  private route = inject(ActivatedRoute);
  private buyerService = inject(BuyerService);

  quotations = signal<Quotation[]>([]);
  error = signal<string | null>(null);

  constructor() {
    const rfqId = this.route.snapshot.queryParamMap.get('rfqId');
    if (!rfqId) {
      this.error.set('Select an RFQ to compare quotations.');
      return;
    }
    this.buyerService.getQuotationByRfq(rfqId).subscribe({
      next: (items) => this.quotations.set(items),
      error: (err) => this.error.set(err.message || 'Failed to load quotation comparison.')
    });
  }

  approve(id: string) {
    this.buyerService.approveQuotation(id).subscribe({ next: () => this.reload(), error: (err) => this.error.set(err.message) });
  }

  reject(id: string) {
    this.buyerService.rejectQuotation(id).subscribe({ next: () => this.reload(), error: (err) => this.error.set(err.message) });
  }

  private reload() {
    const rfqId = this.route.snapshot.queryParamMap.get('rfqId');
    if (!rfqId) return;
    this.buyerService.getQuotationByRfq(rfqId).subscribe({ next: (items) => this.quotations.set(items) });
  }
}
