import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { User } from '../../../core/models';
import { DesignFeasibility, DesignProposal, DesignRequirement, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-project-coordinator-proposals',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, ReactiveFormsModule],
  templateUrl: './project-coordinator-proposals.component.html',
  styleUrls: ['./project-coordinator-proposals.component.scss']
})
export class ProjectCoordinatorProposalsComponent {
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
  requirements = signal<DesignRequirement[]>([]);
  engineers = signal<User[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  showForm = signal(false);
  selectedFeasibilityId = signal('');
  selectedRequirementId = signal('');

  form = this.fb.nonNullable.group({
    feasibilityId: ['', Validators.required],
    designerId: ['', Validators.required],
    proposalTitle: ['', Validators.required],
    estimatedBudget: [0, [Validators.required, Validators.min(0)]],
    proposalStatus: ['PENDING', Validators.required],
    proposalDescription: ['']
  });

  totalProposals = computed(() => this.totalElements());
  approvedCount = computed(() => this.proposals().filter((item) => item.proposalStatus?.toUpperCase() === 'APPROVED').length);
  pendingCount = computed(() => this.proposals().filter((item) => ['PENDING', 'UNDER_REVIEW', 'IN_REVIEW'].includes(item.proposalStatus?.toUpperCase() ?? '')).length);
  rejectedCount = computed(() => this.proposals().filter((item) => item.proposalStatus?.toUpperCase() === 'REJECTED').length);
  selectedFeasibility = computed(() => this.feasibility().find((item) => item.feasibilityId === this.selectedFeasibilityId()) ?? null);
  selectedRequirement = computed(() => {
    const requirementId = this.selectedFeasibility()?.requirementId || this.selectedRequirementId();
    return this.requirements().find((item) => item.requirementId === requirementId) ?? null;
  });
  selectedBuyerName = computed(() => this.selectedRequirement()?.buyerCompanyName || this.selectedFeasibility()?.buyerCompanyName || '');
  proposalRequirementOptions = computed(() => {
    const requirementById = new Map(this.requirements().map((item) => [item.requirementId, item]));
    const feasibilityRequirementIds = new Set(this.feasibility().map((item) => item.requirementId));
    const options = this.feasibility().map((item) => {
      const requirement = requirementById.get(item.requirementId);
      return {
        feasibilityId: item.feasibilityId,
        requirementId: item.requirementId,
        disabled: false,
        label: `${requirement?.title || item.requirementTitle || 'Requirement'} - ${item.feasibilityStatus || 'Feasibility'}`
      };
    });
    this.requirements()
      .filter((item) => !feasibilityRequirementIds.has(item.requirementId))
      .forEach((item) => {
        options.push({
          feasibilityId: '',
          requirementId: item.requirementId,
          disabled: true,
          label: `${item.title || 'Requirement'} - feasibility not created`
        });
      });

    return options.sort((first, second) => first.label.localeCompare(second.label));
  });

  constructor() {
    this.loadFeasibility();
    this.loadRequirements();
    this.loadEngineers();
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
        this.error.set(err.message || 'Failed to load coordinator proposals.');
        this.loading.set(false);
      }
    });
  }

  loadFeasibility() {
    this.designService.getFeasibility({ page: 0, size: 50, sortBy: 'feasibilityId', direction: 'desc' }).subscribe({
      next: (response) => {
        this.feasibility.set(response.content ?? []);
        this.syncSelectedRequirement();
        this.hydrateFeasibilityFromRequirements();
      },
      error: (err) => {
        this.feasibility.set([]);
        this.error.set(err.message || 'Failed to load feasibility records for proposal creation.');
        this.hydrateFeasibilityFromRequirements();
      }
    });
  }

  loadRequirements() {
    this.designService.getRequirements({ page: 0, size: 100, sortBy: 'requirementId', direction: 'desc' }).subscribe({
      next: (response) => {
        this.requirements.set(response.content ?? []);
        this.syncSelectedRequirement();
        this.hydrateFeasibilityFromRequirements();
      },
      error: (err) => {
        this.requirements.set([]);
        this.error.set(err.message || 'Failed to load buyer requirements.');
      }
    });
  }

  loadEngineers() {
    const companyId = this.authService.currentUser()?.companyId;
    if (!companyId) {
      this.engineers.set([]);
      return;
    }

    this.designService.getUsers(0, 100, 'fullName,asc', companyId).subscribe({
      next: (response) => {
        const engineers = (response.content ?? []).filter((user) => this.isEngineer(user));
        this.engineers.set(engineers);
        if (!this.form.controls.designerId.value) {
          this.form.patchValue({ designerId: this.defaultDesignerId() });
        }
      },
      error: () => this.engineers.set([])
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

  updateStatus(proposal: DesignProposal, status: string) {
    this.designService.updateProposal(proposal.proposalId, { proposalStatus: status }).subscribe({
      next: () => {
        this.success.set(`Proposal marked as ${status.toLowerCase().replace('_', ' ')}.`);
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to update proposal status.')
    });
  }

  openCreate() {
    this.showForm.set(true);
    this.success.set(null);
    this.error.set(null);
    this.form.reset({
      feasibilityId: '',
      designerId: this.defaultDesignerId(),
      proposalTitle: '',
      estimatedBudget: 0,
      proposalStatus: 'PENDING',
      proposalDescription: ''
    });
    this.selectedFeasibilityId.set('');
    this.selectedRequirementId.set('');
  }

  cancelForm() {
    this.showForm.set(false);
  }

  selectFeasibility(feasibilityId: string) {
    this.selectedFeasibilityId.set(feasibilityId);
    this.syncSelectedRequirement();
    const item = this.feasibility().find((entry) => entry.feasibilityId === feasibilityId);
    if (!item) {
      return;
    }

    const patch: Partial<typeof this.form.value> = {};
    if (!this.form.controls.proposalTitle.value) {
      patch.proposalTitle = item.requirementTitle ? `${item.requirementTitle} Proposal` : '';
    }
    if (!this.form.controls.estimatedBudget.value && item.estimatedCost != null) {
      patch.estimatedBudget = item.estimatedCost;
    }
    if (!this.form.controls.proposalDescription.value && item.remarks) {
      patch.proposalDescription = item.remarks;
    }
    this.form.patchValue(patch);
  }

  save() {
    const title = this.form.controls.proposalTitle.value.trim();
    this.form.patchValue({ proposalTitle: title });

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set(this.validationMessage());
      return;
    }

    const raw = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    this.designService.createProposal({
      feasibilityId: raw.feasibilityId,
      designerId: raw.designerId,
      proposalTitle: raw.proposalTitle.trim(),
      proposalDescription: raw.proposalDescription?.trim(),
      estimatedBudget: raw.estimatedBudget,
      proposalStatus: raw.proposalStatus
    }).subscribe({
      next: () => {
        this.success.set('Proposal submitted successfully.');
        this.saving.set(false);
        this.cancelForm();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save proposal.');
        this.saving.set(false);
      }
    });
  }

  engineerOptions() {
    const currentUser = this.authService.currentUser();
    const engineers = this.engineers();
    if (engineers.length || !currentUser?.userId) {
      return engineers;
    }
    return [currentUser];
  }

  private defaultDesignerId() {
    return this.engineers()[0]?.userId ?? this.authService.currentUser()?.userId ?? '';
  }

  private syncSelectedRequirement() {
    const requirementId = this.selectedFeasibility()?.requirementId || '';
    this.selectedRequirementId.set(requirementId);
  }

  private hydrateFeasibilityFromRequirements() {
    if (this.feasibility().length || !this.requirements().length) {
      return;
    }

    forkJoin(
      this.requirements().map((requirement) =>
        this.designService.getFeasibilityByRequirement(requirement.requirementId).pipe(catchError(() => of(null)))
      )
    ).subscribe((items) => {
      const feasibility = items.filter((item): item is DesignFeasibility => !!item);
      this.feasibility.set(feasibility);
      this.syncSelectedRequirement();
    });
  }

  private validationMessage() {
    if (this.form.controls.feasibilityId.invalid) {
      return this.proposalRequirementOptions().length
        ? 'Select a requirement before submitting the proposal.'
        : 'No feasibility records are available for proposal creation. Create a feasibility analysis for the buyer requirement first.';
    }
    if (this.form.controls.designerId.invalid) {
      return 'Select an engineer before submitting the proposal.';
    }
    if (this.form.controls.proposalTitle.invalid) {
      return 'Enter a proposal title before submitting the proposal.';
    }
    return 'Complete the required proposal fields before submitting.';
  }

  private isEngineer(user: User) {
    const value = `${user.departmentName ?? ''} ${user.roleName ?? ''} ${user.role ?? ''}`.toUpperCase();
    return value.includes('ENGINEER') || value.includes('DESIGN_HOUSE');
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  trackByProposal(_: number, item: DesignProposal) {
    return item.proposalId;
  }
}
