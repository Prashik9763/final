import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerService } from '../buyer.service';
import { Requirement } from '../buyer.models';

@Component({
  selector: 'app-buyer-requirements',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './buyer-requirements.component.html',
  styleUrls: ['./buyer-requirements.component.scss']
})
export class BuyerRequirementsComponent {
  private fb = inject(FormBuilder);
  private buyerService = inject(BuyerService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  requirements = signal<Requirement[]>([]);
  loading = signal(false);
  saving = signal(false);
  submittingRequirementIds = signal<string[]>([]);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  search = signal('');
  page = signal(0);
  size = signal(10);
  sortBy = signal('title');
  direction = signal<'asc' | 'desc'>('asc');
  mode = signal<'create' | 'history'>('history');
  editRequirementId = signal<string | null>(null);
  chipCategories = ['MCU', 'RF Modules', 'AI Chips', 'Power ICs', 'FPGA', 'Embedded', 'Memory', 'Sensor'];
  currencies = [
    { value: 'INR', label: 'INR (₹)' },
    { value: 'USD', label: 'USD ($)' }
  ];

  totalRequirements = computed(() => this.requirements().length);
  approvedCount = computed(() => this.countByStatus('APPROVED'));
  pendingCount = computed(() => this.requirements().filter((item) => ['PENDING', 'SUBMITTED'].includes(this.normalizeStatus(item.status))).length);
  draftCount = computed(() => this.countByStatus('DRAFT'));

  form = this.fb.nonNullable.group({
    title: ['', [Validators.required, Validators.minLength(3)]],
    requirementType: ['PROCUREMENT', Validators.required],
    chipCategory: ['', Validators.required],
    quantity: [0, [Validators.required, Validators.min(1)]],
    budget: [0, [Validators.required, Validators.min(1)]],
    currency: ['INR', Validators.required],
    expectedTimeline: ['', Validators.required],
    technicalSpecifications: ['', [Validators.required, Validators.minLength(10)]],
    additionalNotes: ['']
  });

  constructor() {
    this.mode.set(this.router.url.includes('/create') || this.router.url.includes('/edit') ? 'create' : 'history');
    this.editRequirementId.set(this.router.url.includes('/edit') ? this.route.snapshot.paramMap.get('requirementId') : null);
    this.loadRequirements();
    if (this.editRequirementId()) {
      this.loadRequirementForEdit(this.editRequirementId()!);
    }
  }

  loadRequirements() {
    const user = this.authService.currentUser();
    if (!user?.companyId) {
      this.error.set('Missing company context for requirement loading.');
      return;
    }

    this.loading.set(true);
    const request = this.search().trim()
      ? this.buyerService.getRequirements({
          page: this.page(),
          size: 100,
          sortBy: this.sortBy(),
          direction: this.direction(),
          keyword: this.search()
        })
      : this.buyerService.getRequirementsByCompany(user.companyId, this.page(), 100);

    request.subscribe({
      next: (response) => {
        this.requirements.set((response.content ?? []).filter((item) => item.buyerCompanyId === user.companyId));
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load requirements.');
        this.loading.set(false);
      }
    });
  }

  saveDraft() {
    this.saveRequirement('draft');
  }

  save() {
    this.saveRequirement('submit');
  }

  openCreateForm() {
    this.mode.set('create');
    this.editRequirementId.set(null);
    this.resetForm();
    this.error.set(null);
    this.success.set(null);
  }

  closeCreateForm() {
    this.mode.set('history');
    this.error.set(null);
    this.success.set(null);
    this.resetForm();
  }

  private saveRequirement(action: 'draft' | 'submit') {
    if (this.saving()) {
      return;
    }

    const user = this.authService.currentUser();
    if (this.form.invalid || !user?.companyId || !user.userId) {
      this.form.markAllAsTouched();
      this.error.set(
        !user?.companyId || !user.userId
          ? 'Missing buyer user context for requirement submission.'
          : this.firstValidationError()
      );
      return;
    }

    this.error.set(null);
    this.success.set(null);
    this.saving.set(true);

    const payload = {
      buyerCompanyId: user.companyId,
      createdBy: user.userId,
      ...this.form.getRawValue()
    };
    const editId = this.editRequirementId();
    const request = editId
      ? this.buyerService.updateRequirement(editId, action === 'submit' ? { ...payload, status: 'SUBMITTED' } : payload)
      : action === 'draft'
      ? this.buyerService.saveDraftRequirement(payload)
      : this.buyerService.createRequirement(payload);

    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set(action === 'draft' ? 'Requirement saved as draft successfully.' : 'Requirement submitted successfully.');
        this.resetForm();
        this.loadRequirements();
        this.closeCreateForm();
      },
      error: (err) => {
        this.error.set(err.message || (action === 'submit' ? 'Failed to submit requirement.' : 'Failed to save requirement.'));
      }
    });
  }

  submitRequirement(requirementId: string) {
    this.error.set(null);
    this.success.set(null);
    this.setRequirementSubmitting(requirementId, true);
    this.buyerService.submitRequirement(requirementId).pipe(
      finalize(() => this.setRequirementSubmitting(requirementId, false))
    ).subscribe({
      next: () => {
        this.success.set('Requirement submitted successfully.');
        this.loadRequirements();
      },
      error: (err) => this.error.set(err.message || 'Failed to submit requirement.')
    });
  }

  deleteRequirement(requirementId: string) {
    this.buyerService.deleteRequirement(requirementId).subscribe({
      next: () => this.loadRequirements(),
      error: (err) => this.error.set(err.message || 'Failed to delete requirement.')
    });
  }

  statusClass(status: string) {
    const normalized = this.normalizeStatus(status);
    if (normalized === 'APPROVED') return 'approved';
    if (normalized === 'DRAFT') return 'draft';
    if (normalized === 'REJECTED') return 'rejected';
    return 'pending';
  }

  requirementReference(requirementId: string) {
    const compactId = (requirementId ?? '').replace(/[^a-zA-Z0-9]/g, '').slice(-6).toUpperCase();
    return compactId ? `REQ-${compactId}` : 'REQ-NEW';
  }

  controlInvalid(controlName: string) {
    const control = this.form.get(controlName);
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  validationMessage(controlName: string, label: string) {
    const control = this.form.get(controlName);
    if (!control?.errors) {
      return '';
    }

    if (control.errors['required']) {
      return `${label} is required.`;
    }
    if (control.errors['minlength']) {
      return `${label} must be at least ${control.errors['minlength'].requiredLength} characters.`;
    }
    if (control.errors['min']) {
      return `${label} must be greater than 0.`;
    }
    return `${label} is invalid.`;
  }

  isSubmittingRequirement(requirementId: string) {
    return this.submittingRequirementIds().includes(requirementId);
  }

  private firstValidationError() {
    const fields: Array<[string, string]> = [
      ['title', 'Requirement title'],
      ['requirementType', 'Requirement type'],
      ['chipCategory', 'Chip category'],
      ['quantity', 'Quantity'],
      ['budget', 'Budget'],
      ['currency', 'Currency'],
      ['expectedTimeline', 'Expected timeline'],
      ['technicalSpecifications', 'Technical specifications']
    ];

    for (const [controlName, label] of fields) {
      const control = this.form.get(controlName);
      if (control?.invalid) {
        return this.validationMessage(controlName, label);
      }
    }

    return 'Please fix the highlighted validation errors before submitting.';
  }

  private loadRequirementForEdit(requirementId: string) {
    this.loading.set(true);
    this.buyerService.getRequirement(requirementId).subscribe({
      next: (requirement) => {
        this.form.patchValue({
          title: requirement.title ?? '',
          requirementType: requirement.requirementType ?? '',
          chipCategory: requirement.chipCategory ?? '',
          quantity: requirement.quantity ?? 0,
          budget: requirement.budget ?? 0,
          currency: requirement.currency ?? 'INR',
          expectedTimeline: (requirement.expectedTimeline ?? '').slice(0, 10),
          technicalSpecifications: requirement.technicalSpecifications ?? '',
          additionalNotes: requirement.additionalNotes ?? ''
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load requirement for editing.');
        this.loading.set(false);
      }
    });
  }

  private countByStatus(status: string) {
    return this.requirements().filter((item) => this.normalizeStatus(item.status) === status).length;
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }

  private resetForm() {
    this.form.reset({
      title: '',
      requirementType: 'PROCUREMENT',
      chipCategory: '',
      quantity: 0,
      budget: 0,
      currency: 'INR',
      expectedTimeline: '',
      technicalSpecifications: '',
      additionalNotes: ''
    });
    this.form.markAsPristine();
    this.form.markAsUntouched();
    this.form.updateValueAndValidity();
  }

  private setRequirementSubmitting(requirementId: string, isSubmitting: boolean) {
    const currentIds = new Set(this.submittingRequirementIds());
    if (isSubmitting) {
      currentIds.add(requirementId);
    } else {
      currentIds.delete(requirementId);
    }
    this.submittingRequirementIds.set([...currentIds]);
  }
}
