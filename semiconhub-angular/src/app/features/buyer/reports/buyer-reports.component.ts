import { Component, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { BuyerService } from '../buyer.service';
import { BuyerAnalyticsReport } from '../buyer.models';

@Component({
  selector: 'app-buyer-reports',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './buyer-reports.component.html',
  styleUrls: ['./buyer-reports.component.scss']
})
export class BuyerReportsComponent {
  private buyerService = inject(BuyerService);
  reports = signal<BuyerAnalyticsReport[]>([]);
  error = signal<string | null>(null);

  constructor() {
    this.buyerService.getAnalyticsReports(0, 50).subscribe({
      next: (response) => this.reports.set(response.content ?? []),
      error: (err) => this.error.set(err.message || 'Failed to load reports.')
    });
  }
}
