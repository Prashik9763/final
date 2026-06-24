import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { BuyerCompany } from '../buyer.models';

@Component({
  selector: 'app-buyer-supplier-profile',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './buyer-supplier-profile.component.html',
  styleUrls: ['./buyer-supplier-profile.component.scss']
})
export class BuyerSupplierProfileComponent {
  private route = inject(ActivatedRoute);
  private buyerService = inject(BuyerService);
  company = signal<BuyerCompany | null>(null);
  error = signal<string | null>(null);

  constructor() {
    const companyId = this.route.snapshot.paramMap.get('companyId');
    if (!companyId) {
      this.error.set('Supplier id is missing.');
      return;
    }
    this.buyerService.getCompany(companyId).subscribe({
      next: (company) => this.company.set(company),
      error: (err) => this.error.set(err.message || 'Failed to load supplier profile.')
    });
  }
}
