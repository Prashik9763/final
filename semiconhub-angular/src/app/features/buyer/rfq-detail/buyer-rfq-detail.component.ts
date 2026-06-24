import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { BuyerStatusHistory, Quotation, Rfq } from '../buyer.models';

@Component({
  selector: 'app-buyer-rfq-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './buyer-rfq-detail.component.html',
  styleUrls: ['./buyer-rfq-detail.component.scss']
})
export class BuyerRfqDetailComponent {
  private route = inject(ActivatedRoute);
  private buyerService = inject(BuyerService);

  rfq = signal<Rfq | null>(null);
  status = signal('');
  history = signal<BuyerStatusHistory[]>([]);
  responses = signal<Quotation[]>([]);
  error = signal<string | null>(null);

  constructor() {
    const rfqId = this.route.snapshot.paramMap.get('rfqId');
    if (!rfqId) {
      this.error.set('RFQ id is missing.');
      return;
    }
    this.buyerService.getRfq(rfqId).subscribe({ next: (rfq) => this.rfq.set(rfq), error: (err) => this.error.set(err.message) });
    this.buyerService.getRfqStatus(rfqId).subscribe({ next: (status) => this.status.set(status) });
    this.buyerService.getStatusHistory('RFQ', rfqId).subscribe({ next: (items) => this.history.set(items) });
    this.buyerService.getQuotationByRfq(rfqId).subscribe({ next: (items) => this.responses.set(items) });
  }
}
