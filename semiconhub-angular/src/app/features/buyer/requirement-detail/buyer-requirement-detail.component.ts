import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { BuyerDocument, BuyerStatusHistory, Requirement } from '../buyer.models';

@Component({
  selector: 'app-buyer-requirement-detail',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, RouterLink],
  templateUrl: './buyer-requirement-detail.component.html',
  styleUrls: ['./buyer-requirement-detail.component.scss']
})
export class BuyerRequirementDetailComponent {
  private route = inject(ActivatedRoute);
  private buyerService = inject(BuyerService);

  requirement = signal<Requirement | null>(null);
  documents = signal<BuyerDocument[]>([]);
  history = signal<BuyerStatusHistory[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);

  constructor() {
    const requirementId = this.route.snapshot.paramMap.get('requirementId');
    if (!requirementId) {
      this.error.set('Requirement id is missing.');
      this.loading.set(false);
      return;
    }

    this.buyerService.getRequirement(requirementId).subscribe({
      next: (requirement) => {
        this.requirement.set(requirement);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load requirement details.');
        this.loading.set(false);
      }
    });

    this.buyerService.getDocuments('REQUIREMENT', requirementId).subscribe({ next: (docs) => this.documents.set(docs) });
    this.buyerService.getStatusHistory('REQUIREMENT', requirementId).subscribe({ next: (items) => this.history.set(items) });
  }

  statusClass(status: string | null | undefined) {
    return (status ?? '').trim().toLowerCase();
  }
}
