import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AdminRegistrationApprovalService } from '../admin-registration-approval.service';
import { RegistrationApprovalQueueItem, RegistrationApprovalStatus } from '../../../core/models';

@Component({
  selector: 'app-registration-approvals',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './registration-approvals.component.html',
  styleUrls: ['./registration-approvals.component.scss']
})
export class RegistrationApprovalsComponent implements OnInit {
  private approvalService = inject(AdminRegistrationApprovalService);
  private router = inject(Router);

  approvals = signal<RegistrationApprovalQueueItem[]>([]);
  statusFilter = signal<RegistrationApprovalStatus>('PENDING_REVIEW');
  searchQuery = signal('');
  pageIndex = signal(0);
  pageSize = signal(10);
  totalElements = signal(0);
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  readonly statusOptions: RegistrationApprovalStatus[] = ['PENDING_REVIEW', 'APPROVED', 'REJECTED'];
  totalPages = computed(() => Math.max(1, Math.ceil(this.totalElements() / this.pageSize())));

  ngOnInit(): void {
    this.loadApprovals();
  }

  loadApprovals(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.approvalService.getRegistrations({
      page: this.pageIndex(),
      size: this.pageSize(),
      status: this.statusFilter(),
      keyword: this.searchQuery().trim() || undefined
    }).subscribe({
      next: (page) => {
        this.approvals.set(page.content || []);
        this.totalElements.set(page.totalElements || 0);
        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.message || 'Failed to load registration approvals.');
      }
    });
  }

  onSearchInput(event: Event): void {
    this.searchQuery.set((event.target as HTMLInputElement).value);
  }

  applySearch(): void {
    this.pageIndex.set(0);
    this.loadApprovals();
  }

  onStatusChange(event: Event): void {
    this.statusFilter.set((event.target as HTMLSelectElement).value as RegistrationApprovalStatus);
    this.pageIndex.set(0);
    this.loadApprovals();
  }

  onPageSizeChange(event: Event): void {
    this.pageSize.set(Number((event.target as HTMLSelectElement).value));
    this.pageIndex.set(0);
    this.loadApprovals();
  }

  prevPage(): void {
    if (this.pageIndex() > 0) {
      this.pageIndex.update(value => value - 1);
      this.loadApprovals();
    }
  }

  nextPage(): void {
    if (this.pageIndex() < this.totalPages() - 1) {
      this.pageIndex.update(value => value + 1);
      this.loadApprovals();
    }
  }

  openDetail(item: RegistrationApprovalQueueItem): void {
    this.router.navigate(['/admin/registrations', item.registrationDraftId]);
  }

  getStatusClass(status: string): string {
    return status.toLowerCase();
  }

  formatDate(value?: string): string {
    if (!value) {
      return 'Not available';
    }

    return new Intl.DateTimeFormat('en-US', {
      dateStyle: 'medium',
      timeStyle: 'short'
    }).format(new Date(value));
  }
}
