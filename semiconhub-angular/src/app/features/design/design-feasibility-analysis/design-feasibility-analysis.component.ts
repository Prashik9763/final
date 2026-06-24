import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignFeasibility, DesignRequirement, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-feasibility-analysis',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './design-feasibility-analysis.component.html',
  styleUrls: ['./design-feasibility-analysis.component.scss']
})
export class DesignFeasibilityAnalysisComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'feasibilityId', direction: 'desc', keyword: '' });
  feasibility = signal<DesignFeasibility[]>([]);
  requirements = signal<DesignRequirement[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  editingId = signal<string | null>(null);
  showCreateContainer = signal(false);

  form = this.fb.nonNullable.group({
    requirementId: ['', Validators.required],
    feasibilityStatus: ['PENDING', Validators.required],
    estimatedCost: [0, [Validators.required, Validators.min(0)]],
    estimatedDurationDays: [0, [Validators.required, Validators.min(0)]],
    remarks: ['', [Validators.maxLength(500)]]
  });

  totalAnalysis = computed(() => this.totalElements());
  approved = computed(() => this.feasibility().filter((item) => item.feasibilityStatus?.toUpperCase() === 'APPROVED').length);
  pending = computed(() => this.feasibility().filter((item) => ['PENDING', 'IN_REVIEW'].includes(item.feasibilityStatus?.toUpperCase() ?? '')).length);
  rejected = computed(() => this.feasibility().filter((item) => item.feasibilityStatus?.toUpperCase() === 'REJECTED').length);

  constructor() {
    this.loadRequirements();
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getFeasibility(this.query()).subscribe({
      next: (response) => {
        this.feasibility.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load feasibility analyses.');
        this.loading.set(false);
      }
    });
  }

  loadRequirements() {
    this.designService.getRequirements({ page: 0, size: 50, sortBy: 'requirementId', direction: 'desc' }).subscribe({
      next: (response) => this.requirements.set(response.content ?? []),
      error: () => this.requirements.set([])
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
    const nextPage = this.query().page + offset;
    if (nextPage < 0 || nextPage >= this.totalPages()) {
      return;
    }
    this.query.update((query) => ({ ...query, page: nextPage }));
    this.load();
  }

  edit(item: DesignFeasibility) {
    this.editingId.set(item.feasibilityId);
    this.showCreateContainer.set(true);
    this.form.setValue({
      requirementId: item.requirementId,
      feasibilityStatus: item.feasibilityStatus || 'PENDING',
      estimatedCost: item.estimatedCost ?? 0,
      estimatedDurationDays: item.estimatedDurationDays ?? 0,
      remarks: item.remarks || ''
    });
  }

  resetForm() {
    this.editingId.set(null);
    this.success.set(null);
    this.showCreateContainer.set(false);
    this.form.reset({
      requirementId: '',
      feasibilityStatus: 'PENDING',
      estimatedCost: 0,
      estimatedDurationDays: 0,
      remarks: ''
    });
  }

  openCreateContainer() {
    this.editingId.set(null);
    this.success.set(null);
    this.error.set(null);
    this.form.reset({
      requirementId: '',
      feasibilityStatus: 'PENDING',
      estimatedCost: 0,
      estimatedDurationDays: 0,
      remarks: ''
    });
    this.showCreateContainer.set(true);
  }

  save() {
    const user = this.authService.currentUser();
    if (this.form.invalid || !user?.userId) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    const raw = this.form.getRawValue();
    const request = this.editingId()
      ? this.designService.updateFeasibility(this.editingId()!, {
          feasibilityStatus: raw.feasibilityStatus,
          estimatedCost: raw.estimatedCost,
          estimatedDurationDays: raw.estimatedDurationDays,
          remarks: raw.remarks
        })
      : this.designService.createFeasibility({
          requirementId: raw.requirementId,
          analystId: user.userId,
          feasibilityStatus: raw.feasibilityStatus,
          estimatedCost: raw.estimatedCost,
          estimatedDurationDays: raw.estimatedDurationDays,
          remarks: raw.remarks
        });

    request.subscribe({
      next: () => {
        this.success.set(this.editingId() ? 'Feasibility analysis updated successfully.' : 'Feasibility analysis created successfully.');
        this.saving.set(false);
        this.resetForm();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save feasibility analysis.');
        this.saving.set(false);
      }
    });
  }

  remove(feasibilityId: string) {
    this.designService.deleteFeasibility(feasibilityId).subscribe({
      next: () => {
        this.success.set('Feasibility analysis deleted successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete feasibility analysis.')
    });
  }

  requirementTitle(requirementId: string) {
    return this.requirements().find((item) => item.requirementId === requirementId)?.title || 'Requirement';
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  trackByFeasibility(_: number, item: DesignFeasibility) {
    return item.feasibilityId;
  }
}
