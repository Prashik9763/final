import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';
import { finalize, Observable, of, switchMap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerService } from '../buyer.service';
import { BuyerChip, BuyerCompany, Rfq, Requirement } from '../buyer.models';

@Component({
  selector: 'app-buyer-rfqs',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './buyer-rfqs.component.html',
  styleUrls: ['./buyer-rfqs.component.scss']
})
export class BuyerRfqsComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private buyerService = inject(BuyerService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  rfqs = signal<Rfq[]>([]);
  requirements = signal<Requirement[]>([]);
  manufacturers = signal<BuyerCompany[]>([]);
  distributors = signal<BuyerCompany[]>([]);
  manufacturerChips = signal<BuyerChip[]>([]);
  loadingManufacturerChips = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  loading = signal(false);
  saving = signal(false);
  mode = signal<'create' | 'history'>('history');
  editRfqId = signal<string | null>(null);
  search = signal('');
  requirementDropdownOpen = signal(false);
  currencies = [
    { value: 'INR', label: 'INR (Rs)' },
    { value: 'USD', label: 'USD ($)' }
  ];

  totalCount = computed(() => this.rfqs().length);
  approvedCount = computed(() => this.rfqs().filter((rfq) => this.statusClass(rfq.status) === 'approved').length);
  pendingCount = computed(() => this.rfqs().filter((rfq) => this.statusClass(rfq.status) === 'pending').length);
  draftCount = computed(() => this.rfqs().filter((rfq) => this.statusClass(rfq.status) === 'draft').length);
  filteredRfqs = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    if (!keyword) return this.rfqs();
    return this.rfqs().filter((rfq) => {
      const haystack = [
        rfq.rfqId,
        rfq.chipName,
        rfq.rfqType,
        rfq.requirementTitle,
        rfq.supplierCompanyName,
        rfq.status
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return haystack.includes(keyword);
    });
  });
  requirementSuggestions = computed(() => {
    const keyword = this.form.controls.requirementText.value.trim().toLowerCase();
    if (!keyword) {
      return this.requirements();
    }
    return this.requirements().filter((requirement) => {
      const haystack = `${requirement.title} ${requirement.requirementId}`.toLowerCase();
      return haystack.includes(keyword);
    });
  });

  form = this.fb.nonNullable.group({
    requirementText: ['', Validators.required],
    chipName: ['', Validators.required],
    manufacturerCompanyId: [''],
    distributorCompanyId: [''],
    quantity: [0, [Validators.required, Validators.min(1)]],
    leadTime: ['', Validators.required],
    technicalRequirements: ['', [Validators.required, Validators.minLength(10)]],
    additionalNotes: [''],
    budget: [0, [Validators.required, Validators.min(1)]],
    currency: ['INR', Validators.required],
    attachmentName: [''],
    priority: ['MEDIUM', Validators.required]
  });

  constructor() {
    this.mode.set(this.router.url.includes('/edit') || this.router.url.includes('/create') ? 'create' : 'history');
    this.editRfqId.set(this.router.url.includes('/edit') ? this.route.snapshot.paramMap.get('rfqId') : null);
    this.loadSeedData();
    this.loadRfqs();
    this.form.controls.manufacturerCompanyId.valueChanges.subscribe((companyId) => this.loadManufacturerChips(companyId));
    this.route.queryParamMap.subscribe((params) => this.applyMarketplacePrefill(params));
    if (this.editRfqId()) {
      this.loadRfqForEdit(this.editRfqId()!);
    }
  }

  loadSeedData() {
    this.buyerService.getRequirements({ page: 0, size: 100, sortBy: 'title', direction: 'asc' }).subscribe({
      next: (response) => this.requirements.set(response.content ?? [])
    });
    this.buyerService.getCompaniesByType('MANUFACTURER', 0, 100).subscribe({
      next: (response) => this.manufacturers.set((response.content ?? []).filter((company) => company.companyType === 'MANUFACTURER'))
    });
    this.buyerService.getCompaniesByType('DISTRIBUTOR', 0, 100).subscribe({
      next: (response) => this.distributors.set((response.content ?? []).filter((company) => company.companyType === 'DISTRIBUTOR'))
    });
  }

  loadRfqs() {
    this.loading.set(true);
    this.buyerService.getRfqs({ page: 0, size: 20, sortBy: 'rfqId', direction: 'desc' }).subscribe({
      next: (response) => {
        this.rfqs.set(response.content ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load RFQs.');
        this.loading.set(false);
      }
    });
  }

  save() {
    this.saveRfq('submit');
  }

  saveDraft() {
    this.saveRfq('draft');
  }

  openCreateForm() {
    this.mode.set('create');
    this.editRfqId.set(null);
    this.resetForm();
    this.error.set(null);
    this.success.set(null);
    this.requirementDropdownOpen.set(false);
  }

  closeCreateForm() {
    this.mode.set('history');
    this.error.set(null);
    this.success.set(null);
    this.resetForm();
    this.requirementDropdownOpen.set(false);
  }

  private saveRfq(action: 'draft' | 'submit') {
    const user = this.authService.currentUser();
    if (this.form.invalid || !user?.companyId) {
      this.form.markAllAsTouched();
      this.error.set(!user?.companyId ? 'Your buyer company session is missing. Please login again.' : this.validationMessage());
      return;
    }

    this.error.set(null);
    this.success.set(null);
    this.saving.set(true);

    const raw = this.form.getRawValue();
    const supplierCompanyId = raw.distributorCompanyId || raw.manufacturerCompanyId;
    if (!this.isAllowedRecipient(supplierCompanyId)) {
      this.error.set('Select a manufacturer before submitting the RFQ.');
      this.saving.set(false);
      return;
    }

    const editId = this.editRfqId();
    const request = this.resolveOrCreateRequirement(raw, user).pipe(
      switchMap((requirement) => {
        const payload = {
          buyerCompanyId: user.companyId,
          requirementId: requirement.requirementId,
          supplierCompanyId,
          rfqType: raw.chipName,
          priority: raw.priority,
          chipName: raw.chipName,
          quantity: raw.quantity,
          leadTime: raw.leadTime,
          technicalRequirements: raw.technicalRequirements,
          additionalNotes: raw.additionalNotes,
          budget: raw.budget,
          currency: raw.currency,
          attachmentName: raw.attachmentName
        };

        const saveRequest = editId
          ? this.buyerService.updateRequirement(requirement.requirementId, {
              title: raw.requirementText.trim() || raw.chipName.trim(),
              requirementType: 'RFQ',
              chipCategory: raw.chipName,
              quantity: raw.quantity,
              budget: raw.budget,
              expectedTimeline: raw.leadTime,
              technicalSpecifications: raw.technicalRequirements
            }).pipe(
              switchMap((updatedRequirement) => this.buyerService.updateRfq(editId, {
                requirementId: updatedRequirement.requirementId,
                rfqType: payload.rfqType,
                priority: payload.priority,
                status: action === 'draft' ? 'DRAFT' : undefined
              }))
            )
          : this.buyerService.createRfq(payload);

        return action === 'submit'
          ? saveRequest.pipe(switchMap((rfq) => this.buyerService.submitRfq(rfq.rfqId)))
          : saveRequest;
      })
    );

    request.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set(action === 'draft' ? 'RFQ saved as draft successfully.' : 'RFQ submitted successfully.');
        this.resetForm();
        this.loadSeedData();
        this.loadRfqs();
        this.closeCreateForm();
      },
      error: (err) => {
        this.error.set(this.cleanError(err.message || (action === 'submit' ? 'Failed to submit RFQ.' : 'Failed to create RFQ.')));
      }
    });
  }

  submit(rfqId: string) {
    this.buyerService.submitRfq(rfqId).subscribe({
      next: () => {
        this.success.set('RFQ submitted successfully.');
        this.loadRfqs();
      },
      error: (err) => this.error.set(err.message)
    });
  }

  cancel(rfqId: string) {
    this.buyerService.cancelRfq(rfqId).subscribe({ next: () => this.loadRfqs(), error: (err) => this.error.set(err.message) });
  }

  chatSupplier(rfq: Rfq) {
    if (this.normalizeStatus(rfq.status) !== 'APPROVED') return;
    this.router.navigate(['/buyer/communication'], { queryParams: { supplierId: rfq.supplierCompanyId, rfqId: rfq.rfqId } });
  }

  statusClass(status: string) {
    const normalized = this.normalizeStatus(status);
    if (normalized === 'APPROVED') return 'approved';
    if (normalized === 'DRAFT') return 'draft';
    if (normalized === 'REJECTED' || normalized === 'CANCELLED') return 'rejected';
    return 'pending';
  }

  responseLabel(status: string) {
    const normalized = this.normalizeStatus(status);
    if (normalized === 'APPROVED') return 'Approved response';
    if (normalized === 'REJECTED') return 'Rejected';
    if (normalized === 'DRAFT') return 'Not sent';
    return 'Awaiting response';
  }

  rfqReference(index: number) {
    return `RFQ-${String(index + 1).padStart(3, '0')}`;
  }

  requirementOptions() {
    return this.requirements();
  }

  openRequirementDropdown() {
    this.requirementDropdownOpen.set(true);
  }

  closeRequirementDropdown() {
    this.requirementDropdownOpen.set(false);
  }

  selectRequirement(requirement: Requirement) {
    this.form.patchValue({ requirementText: requirement.title });
    this.requirementDropdownOpen.set(false);
  }

  selectedSupplierName() {
    const raw = this.form.getRawValue();
    const supplierId = raw.distributorCompanyId || raw.manufacturerCompanyId;
    return this.findAllowedRecipient(supplierId)?.companyName ?? '';
  }

  private loadRfqForEdit(rfqId: string) {
    this.loading.set(true);
    this.buyerService.getRfq(rfqId).subscribe({
      next: (rfq) => {
        const isDistributor = this.distributors().some((company) => company.companyId === rfq.supplierCompanyId);
        this.form.patchValue({
          requirementText: rfq.requirementTitle ?? '',
          chipName: rfq.chipName ?? rfq.rfqType ?? '',
          manufacturerCompanyId: isDistributor ? '' : rfq.supplierCompanyId,
          distributorCompanyId: isDistributor ? rfq.supplierCompanyId : '',
          quantity: rfq.quantity ?? 1,
          leadTime: rfq.leadTime ?? '',
          technicalRequirements: rfq.technicalRequirements ?? '',
          additionalNotes: rfq.additionalNotes ?? '',
          budget: rfq.budget ?? 1,
          currency: rfq.currency ?? 'INR',
          attachmentName: rfq.attachmentName ?? '',
          priority: rfq.priority ?? 'MEDIUM'
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load RFQ for editing.');
        this.loading.set(false);
      }
    });
  }

  private loadManufacturerChips(companyId: string) {
    this.manufacturerChips.set([]);
    if (!companyId) {
      return;
    }

    this.loadingManufacturerChips.set(true);
    this.buyerService.getChipsByCompany(companyId, 0, 100).pipe(
      finalize(() => this.loadingManufacturerChips.set(false))
    ).subscribe({
      next: (response) => {
        const chips = (response.content ?? []).filter((chip) => (chip.status ?? 'ACTIVE') === 'ACTIVE');
        this.manufacturerChips.set(chips);
        const selectedChip = this.form.controls.chipName.value;
        if (selectedChip && !chips.some((chip) => chip.chipName === selectedChip)) {
          this.form.controls.chipName.setValue('');
        }
      },
      error: () => {
        this.manufacturerChips.set([]);
      }
    });
  }

  private isAllowedRecipient(companyId: string) {
    return Boolean(this.findAllowedRecipient(companyId));
  }

  private findAllowedRecipient(companyId: string) {
    return [...this.manufacturers(), ...this.distributors()].find((company) => company.companyId === companyId);
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }

  private resetForm() {
    this.editRfqId.set(null);
    this.form.reset({
      requirementText: '',
      chipName: '',
      manufacturerCompanyId: '',
      distributorCompanyId: '',
      quantity: 0,
      leadTime: '',
      technicalRequirements: '',
      additionalNotes: '',
      budget: 0,
      currency: 'INR',
      attachmentName: '',
      priority: 'MEDIUM'
    });
    this.requirementDropdownOpen.set(false);
  }

  private applyMarketplacePrefill(params: ParamMap) {
    if (this.mode() !== 'create') {
      return;
    }

    const chipName = params.get('chipName') ?? '';
    const manufacturerCompanyId = params.get('manufacturerCompanyId') ?? '';
    const distributorCompanyId = params.get('distributorCompanyId') ?? '';
    const technicalRequirements = params.get('technicalRequirements') ?? '';
    const leadTime = params.get('leadTime') ?? '';
    const budget = Number(params.get('budget') ?? 0);
    const requirementId = params.get('requirementId') ?? '';

    if (!chipName && !manufacturerCompanyId && !distributorCompanyId && !technicalRequirements && !leadTime && !budget && !requirementId) {
      return;
    }

    this.form.patchValue({
      requirementText: requirementId,
      chipName,
      manufacturerCompanyId,
      distributorCompanyId,
      leadTime,
      technicalRequirements,
      budget: Number.isFinite(budget) ? budget : 0
    });

    if (chipName) {
      this.form.controls.chipName.markAsDirty();
      this.form.controls.chipName.markAsTouched();
    }
  }

  private resolveRequirement(requirementText: string) {
    const value = (requirementText ?? '').trim();
    if (!value) {
      return null;
    }

    const byId = this.requirements().find((requirement) => requirement.requirementId === value);
    if (byId) {
      return byId;
    }

    const normalized = value.toLowerCase();
    return this.requirements().find((requirement) => requirement.title.trim().toLowerCase() === normalized) ?? null;
  }

  private resolveOrCreateRequirement(
    raw: ReturnType<typeof this.form.getRawValue>,
    user: NonNullable<ReturnType<AuthService['currentUser']>>
  ): Observable<Requirement> {
    const existingRequirement = this.resolveRequirement(raw.requirementText);
    if (existingRequirement) {
      return of(existingRequirement);
    }

    const requirementTitle = raw.requirementText.trim() || raw.chipName.trim();
    return this.buyerService.createRequirement({
      buyerCompanyId: user.companyId,
      createdBy: user.userId,
      title: requirementTitle,
      requirementType: 'RFQ',
      chipCategory: raw.chipName,
      quantity: raw.quantity,
      budget: raw.budget,
      currency: raw.currency,
      expectedTimeline: raw.leadTime,
      technicalSpecifications: raw.technicalRequirements,
      additionalNotes: raw.additionalNotes
    });
  }

  private validationMessage() {
    if (this.form.controls.quantity.invalid) {
      return 'Enter a quantity greater than 0.';
    }
    if (this.form.controls.budget.invalid) {
      return 'Enter a budget greater than 0.';
    }
    if (this.form.controls.technicalRequirements.invalid) {
      return 'Technical requirements must be at least 10 characters.';
    }
    if (!this.form.controls.manufacturerCompanyId.value && !this.form.controls.distributorCompanyId.value) {
      return 'Select a manufacturer before submitting the RFQ.';
    }
    if (!this.form.controls.requirementText.value.trim()) {
      return 'Enter the requirement title.';
    }
    if (!this.form.controls.chipName.value.trim()) {
      return 'Enter the chip name.';
    }
    if (!this.form.controls.leadTime.value.trim()) {
      return 'Enter the lead time.';
    }
    return 'Please fill all required RFQ details before submitting.';
  }

  private cleanError(message: string) {
    if (!message) {
      return 'Unable to submit RFQ. Please check the details and try again.';
    }
    if (message.toLowerCase().includes('sql') || message.toLowerCase().includes('could not execute')) {
      return 'Unable to submit RFQ. Please check the details and try again.';
    }
    return message;
  }
}
