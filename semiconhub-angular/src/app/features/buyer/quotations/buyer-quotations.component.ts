import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { Quotation } from '../buyer.models';

@Component({
  selector: 'app-buyer-quotations',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, RouterLink],
  templateUrl: './buyer-quotations.component.html',
  styleUrls: ['./buyer-quotations.component.scss']
})
export class BuyerQuotationsComponent {
  private buyerService = inject(BuyerService);

  quotations = signal<Quotation[]>([]);
  error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  load() {
    this.buyerService.getQuotations({ page: 0, size: 20, sortBy: 'quotationId', direction: 'desc' }).subscribe({
      next: (response) => this.quotations.set(response.content ?? []),
      error: (err) => this.error.set(err.message || 'Failed to load quotations.')
    });
  }

  approve(quotationId: string) {
    this.buyerService.approveQuotation(quotationId).subscribe({ next: () => this.load(), error: (err) => this.error.set(err.message) });
  }

  reject(quotationId: string) {
    this.buyerService.rejectQuotation(quotationId).subscribe({ next: () => this.load(), error: (err) => this.error.set(err.message) });
  }
}
