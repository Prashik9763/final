import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignFeasibility, DesignProposal, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-add-proposals',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './design-add-proposals.component.html',
  styleUrls: ['./design-add-proposals.component.scss']
})
export class DesignAddProposalsComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'proposalId', direction: 'desc', keyword: '' });
  proposals = signal<DesignProposal[]>([]);
  feasibility = signal<DesignFeasibility[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  editingId = signal<string | null>(null);
  showCreateContainer = signal(false);

  form = this.fb.nonNullable.group({
    feasibilityId: ['', Validators.required],
    proposalTitle: ['', [Validators.required, Validators.minLength(3)]],
    estimatedBudget: [0, [Validators.required, Validators.min(0)]],
    proposalStatus: ['PENDING', Validators.required],
    proposalDescription: ['', [Validators.required, Validators.minLength(10)]]
  });

  totalProposals = computed(() => this.totalElements());
  approvedCount = computed(() => this.proposals().filter((item) => item.proposalStatus?.toUpperCase() === 'APPROVED').length);
  pendingCount = computed(() => this.proposals().filter((item) => ['PENDING', 'UNDER_REVIEW', 'IN_REVIEW'].includes(item.proposalStatus?.toUpperCase() ?? '')).length);
  rejectedCount = computed(() => this.proposals().filter((item) => item.proposalStatus?.toUpperCase() === 'REJECTED').length);

  constructor() {
    this.loadFeasibility();
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getProposals(this.query()).subscribe({
      next: (response) => {
        this.proposals.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load proposals.');
        this.loading.set(false);
      }
    });
  }

  loadFeasibility() {
    this.designService.getFeasibility({ page: 0, size: 50, sortBy: 'feasibilityId', direction: 'desc' }).subscribe({
      next: (response) => this.feasibility.set(response.content ?? []),
      error: () => this.feasibility.set([])
    });
  }

  updateSearch(value: string) {
    this.query.update((query) => ({ ...query, page: 0, keyword: value }));
    this.load();
  }

  sortBy(sortBy: string) {
    this.query.update((query) => ({
      ...query,
      page: 0,
      sortBy,
      direction: query.sortBy === sortBy && query.direction === 'asc' ? 'desc' : 'asc'
    }));
    this.load();
  }

  goToPage(offset: number) {
    const next = this.query().page + offset;
    if (next < 0 || next >= this.totalPages()) {
      return;
    }
    this.query.update((query) => ({ ...query, page: next }));
    this.load();
  }

  save() {
    const user = this.authService.currentUser();
    if (this.form.invalid || !user?.userId) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    const request = this.editingId()
      ? this.designService.updateProposal(this.editingId()!, {
          proposalTitle: raw.proposalTitle,
          proposalDescription: raw.proposalDescription,
          estimatedBudget: raw.estimatedBudget,
          proposalStatus: raw.proposalStatus
        })
      : this.designService.createProposal({
          feasibilityId: raw.feasibilityId,
          designerId: user.userId,
          proposalTitle: raw.proposalTitle,
          proposalDescription: raw.proposalDescription,
          estimatedBudget: raw.estimatedBudget,
          proposalStatus: raw.proposalStatus
        });

    request.subscribe({
      next: () => {
        this.success.set(this.editingId() ? 'Proposal updated successfully.' : 'Proposal submitted successfully.');
        this.saving.set(false);
        this.reset();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save proposal.');
        this.saving.set(false);
      }
    });
  }

  edit(item: DesignProposal) {
    this.editingId.set(item.proposalId);
    this.showCreateContainer.set(true);
    this.form.setValue({
      feasibilityId: item.feasibilityId,
      proposalTitle: item.proposalTitle || '',
      estimatedBudget: item.estimatedBudget ?? 0,
      proposalStatus: item.proposalStatus || 'PENDING',
      proposalDescription: item.proposalDescription || ''
    });
  }

  remove(proposalId: string) {
    this.designService.deleteProposal(proposalId).subscribe({
      next: () => {
        this.success.set('Proposal deleted successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete proposal.')
    });
  }

  reset() {
    this.editingId.set(null);
    this.showCreateContainer.set(false);
    this.form.reset({
      feasibilityId: '',
      proposalTitle: '',
      estimatedBudget: 0,
      proposalStatus: 'PENDING',
      proposalDescription: ''
    });
  }

  openCreateContainer() {
    this.editingId.set(null);
    this.success.set(null);
    this.error.set(null);
    this.form.reset({
      feasibilityId: '',
      proposalTitle: '',
      estimatedBudget: 0,
      proposalStatus: 'PENDING',
      proposalDescription: ''
    });
    this.showCreateContainer.set(true);
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  trackByProposal(_: number, item: DesignProposal) {
    return item.proposalId;
  }
}
