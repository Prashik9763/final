import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DistributorService } from '../distributor.service';

@Component({
  selector: 'app-distributor-rfq',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './distributor-rfq.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-rfq.component.scss']
})
export class DistributorRfqComponent {
  private distributorService = inject(DistributorService);

  currentPage = signal(1);
  searchTerm = signal('');
  pageSize = 6;

  rfqs = this.distributorService.rfqs;
  filteredRfqs = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    const items = this.rfqs();
    if (!term) {
      return items;
    }
    return items.filter((rfq) =>
      [rfq.buyerCompany, rfq.requirementTitle, rfq.rfqType].some((value) => value.toLowerCase().includes(term))
    );
  });
  paginatedRfqs = computed(() => {
    const start = (this.currentPage() - 1) * this.pageSize;
    return this.filteredRfqs().slice(start, start + this.pageSize);
  });
  totalPages = computed(() => Math.max(1, Math.ceil(this.filteredRfqs().length / this.pageSize)));

  pendingCount = computed(() => this.rfqs().filter((rfq) => rfq.status === 'Pending').length);
  approvedCount = computed(() => this.rfqs().filter((rfq) => rfq.status === 'Approved').length);
  rejectedCount = computed(() => this.rfqs().filter((rfq) => rfq.status === 'Rejected').length);
  highPriorityCount = computed(() => this.rfqs().filter((rfq) => rfq.priority === 'High' || rfq.priority === 'Urgent').length);

  setSearch(value: string) {
    this.searchTerm.set(value);
    this.currentPage.set(1);
  }

  changePage(page: number) {
    this.currentPage.set(page);
  }

  updateStatus(id: string, status: 'Approved' | 'Rejected') {
    this.distributorService.updateRfqStatus(id, status);
  }

  pageNumbers() {
    return Array.from({ length: this.totalPages() }, (_, index) => index + 1);
  }

  getStatusClass(status: string) {
    return {
      'status-warning': status === 'Pending',
      'status-success': status === 'Approved',
      'status-danger': status === 'Rejected'
    };
  }

  trackByRfq(_: number, rfq: { id: string }) {
    return rfq.id;
  }
}
