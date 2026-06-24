import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { BuyerCompany } from '../buyer.models';

@Component({
  selector: 'app-buyer-suppliers',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './buyer-suppliers.component.html',
  styleUrls: ['./buyer-suppliers.component.scss']
})
export class BuyerSuppliersComponent {
  private buyerService = inject(BuyerService);

  companies = signal<BuyerCompany[]>([]);
  keyword = signal('');
  filter = signal<'MANUFACTURER' | 'DISTRIBUTOR'>('MANUFACTURER');
  error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  load() {
    this.buyerService.getCompaniesByType(this.filter(), 0, 50).subscribe({
      next: (response) => this.companies.set(response.content ?? []),
      error: (err) => this.error.set(err.message || 'Failed to load suppliers.')
    });
  }

  search() {
    if (!this.keyword().trim()) {
      this.load();
      return;
    }
    this.buyerService.searchCompanies(this.keyword(), 0, 50).subscribe({
      next: (response) => this.companies.set((response.content ?? []).filter((item) => item.companyType === this.filter())),
      error: (err) => this.error.set(err.message || 'Failed to search suppliers.')
    });
  }
}
