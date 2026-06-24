import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BuyerService } from '../buyer.service';
import { BuyerProject } from '../buyer.models';

@Component({
  selector: 'app-buyer-prototype-tracking',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './buyer-prototype-tracking.component.html',
  styleUrls: ['./buyer-prototype-tracking.component.scss']
})
export class BuyerPrototypeTrackingComponent {
  private buyerService = inject(BuyerService);
  projects = signal<BuyerProject[]>([]);
  error = signal<string | null>(null);

  constructor() {
    this.buyerService.getProjects({ page: 0, size: 50, sortBy: 'projectId', direction: 'desc' }).subscribe({
      next: (response) => this.projects.set(response.content ?? []),
      error: (err) => this.error.set(err.message || 'Failed to load prototype tracking data.')
    });
  }
}
