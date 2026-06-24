import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom, forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignService } from '../../design/design.service';
import { BuyerCollaborationHub, BuyerCompany, Requirement } from '../buyer.models';
import { BuyerService } from '../buyer.service';

@Component({
  selector: 'app-buyer-custom-design',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './buyer-custom-design.component.html',
  styleUrls: ['./buyer-custom-design.component.scss']
})
export class BuyerCustomDesignComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly buyerService = inject(BuyerService);
  private readonly designService = inject(DesignService);
  private readonly router = inject(Router);

  designCompanies = signal<BuyerCompany[]>([]);
  requirements = signal<Requirement[]>([]);
  requests = signal<BuyerCollaborationHub[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  mode = signal<'create' | 'history'>('history');
  search = signal('');
  selectedAttachment = signal<File | null>(null);
  selectedAttachmentName = signal<string | null>(null);

  totalRequests = computed(() => this.requests().length);
  activeRequests = computed(() => this.requests().filter((request) => this.normalizeStatus(request.collaborationStatus).includes('ACTIVE')).length);
  pendingRequests = computed(() => this.requests().filter((request) => this.normalizeStatus(request.collaborationStatus).includes('PENDING') || this.normalizeStatus(request.collaborationStatus).includes('REQUEST')).length);
  approvedRequests = computed(() => this.requests().filter((request) => this.normalizeStatus(request.collaborationStatus).includes('APPROVED') || this.normalizeStatus(request.ndaStatus).includes('SIGNED')).length);
  filteredRequests = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    if (!keyword) return this.requests();
    return this.requests().filter((request) => {
      const haystack = [
        request.projectName,
        request.manufacturerCompanyName,
        request.requestTitle,
        request.quantity,
        request.leadTime,
        request.ndaStatus,
        request.collaborationStatus,
        request.communicationNotes,
        request.additionalNotes,
        request.requestNote
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return haystack.includes(keyword);
    });
  });
  filteredRequirements = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    if (!keyword) return this.requirements();
    return this.requirements().filter((item) => {
      const haystack = [
        item.title,
        item.requirementType,
        item.chipCategory,
        item.quantity,
        item.expectedTimeline,
        item.status,
        item.technicalSpecifications,
        item.additionalNotes
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return haystack.includes(keyword);
    });
  });

  form = this.fb.nonNullable.group({
    requestTitle: ['', [Validators.required, Validators.minLength(3)]],
    designCompanyId: ['', Validators.required],
    quantity: [1, [Validators.required, Validators.min(1)]],
    leadTime: ['', [Validators.required, Validators.minLength(2)]],
    estimatedBudget: [0, [Validators.required, Validators.min(1)]],
    technicalRequirements: ['', [Validators.required, Validators.minLength(10)]],
    additionalNotes: [''],
    requestNote: ['', [Validators.required, Validators.minLength(5)]]
  });

  constructor() {
    const companyId = this.authService.currentUser()?.companyId;
    if (!companyId) {
      this.error.set('Missing company context.');
      return;
    }
    this.load(companyId);
  }

  openCreateForm() {
    this.mode.set('create');
    this.error.set(null);
    this.success.set(null);
    this.selectedAttachment.set(null);
    this.selectedAttachmentName.set(null);
    this.form.reset({
      requestTitle: '',
      designCompanyId: '',
      quantity: 1,
      leadTime: '',
      estimatedBudget: 0,
      technicalRequirements: '',
      additionalNotes: '',
      requestNote: ''
    });
  }

  closeCreateForm() {
    this.mode.set('history');
    this.error.set(null);
    this.success.set(null);
    this.selectedAttachment.set(null);
    this.selectedAttachmentName.set(null);
    this.form.reset({
      requestTitle: '',
      designCompanyId: '',
      quantity: 1,
      leadTime: '',
      estimatedBudget: 0,
      technicalRequirements: '',
      additionalNotes: '',
      requestNote: ''
    });
  }

  onAttachmentChange(event: Event) {
    const file = (event.target as HTMLInputElement | null)?.files?.[0] ?? null;
    this.selectedAttachment.set(file);
    this.selectedAttachmentName.set(file?.name ?? null);
  }

  async createRequest() {
    const currentUser = this.authService.currentUser();
    if (!currentUser?.companyId || !currentUser.userId || this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      this.error.set(this.customDesignValidationMessage());
      return;
    }

    const designCompanyId = this.form.controls.designCompanyId.value;
    const designCompany = this.designCompanies().find((company) => company.companyId === designCompanyId);
    if (!designCompany) {
      this.error.set('Please select a design company.');
      return;
    }

    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    try {
      const raw = this.form.getRawValue();
      const requirement = await firstValueFrom(this.buyerService.createRequirement({
        buyerCompanyId: currentUser.companyId,
        createdBy: currentUser.userId,
        title: raw.requestTitle.trim(),
        requirementType: 'CUSTOM_DESIGN',
        chipCategory: 'CUSTOM DESIGN',
        quantity: raw.quantity,
        budget: raw.estimatedBudget,
        currency: 'USD',
        expectedTimeline: raw.leadTime.trim(),
        technicalSpecifications: raw.technicalRequirements.trim(),
        additionalNotes: [raw.additionalNotes?.trim(), raw.requestNote?.trim()].filter(Boolean).join('\n\n'),
        designCompanyId: designCompanyId,
        requestNote: raw.requestNote.trim(),
        attachmentName: this.selectedAttachmentName() ?? undefined
      }));

      const uploadedDocument = this.selectedAttachment()
        ? await firstValueFrom(this.buyerService.uploadDocument(this.selectedAttachment()!, 'REQUIREMENT', requirement.requirementId, currentUser.userId))
        : null;

      const project = await firstValueFrom(this.designService.createProject({
        requirementId: requirement.requirementId,
        projectName: raw.requestTitle.trim(),
        projectDescription: [raw.technicalRequirements.trim(), raw.additionalNotes?.trim(), raw.requestNote?.trim()].filter(Boolean).join(' '),
        projectStatus: 'PENDING'
      }));

      await firstValueFrom(this.buyerService.createCollaborationHub({
        projectId: project.projectId,
        manufacturerCompanyId: designCompany.companyId,
        requestTitle: raw.requestTitle.trim(),
        quantity: raw.quantity,
        leadTime: raw.leadTime.trim(),
        technicalRequirements: raw.technicalRequirements.trim(),
        additionalNotes: raw.additionalNotes?.trim(),
        requestNote: raw.requestNote.trim(),
        attachmentName: uploadedDocument?.documentName ?? this.selectedAttachmentName() ?? undefined,
        ndaStatus: 'PENDING',
        secureFilePath: uploadedDocument?.filePath,
        communicationNotes: [raw.requestNote.trim(), raw.additionalNotes?.trim()].filter(Boolean).join(' '),
        collaborationStatus: 'REQUESTED'
      }));

      this.success.set('Custom design requirement sent successfully. The designer will review it shortly.');
      this.closeCreateForm();
      this.load(currentUser.companyId);
      this.router.navigate(['/buyer/custom-design', project.projectId]);
    } catch (err: any) {
      this.error.set(err?.message || 'Failed to send custom design requirement.');
    } finally {
      this.saving.set(false);
    }
  }

  load(companyId: string) {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      designCompanies: this.buyerService.getDesignCompanies(0, 100),
      requirements: this.buyerService.getRequirementsByCompany(companyId, 0, 100),
      requests: this.buyerService.getCollaborationHubsByCompany(companyId)
    }).subscribe({
      next: ({ designCompanies, requirements, requests }) => {
        this.designCompanies.set((designCompanies.content ?? []).filter((company) => company.companyType === 'DESIGN_HOUSE'));
        this.requirements.set(requirements.content ?? []);
        this.requests.set(requests ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load custom design requests.');
        this.loading.set(false);
      }
    });
  }

  projectName(projectId: string) {
    return this.requests().find((item) => item.projectId === projectId)?.projectName || projectId;
  }

  designCompanyName(companyId: string) {
    return this.designCompanies().find((company) => company.companyId === companyId)?.companyName || companyId;
  }

  statusClass(status: string) {
    const normalized = this.normalizeStatus(status);
    if (normalized.includes('ACTIVE') || normalized.includes('APPROVED') || normalized.includes('SIGNED')) return 'approved';
    if (normalized.includes('REJECTED')) return 'rejected';
    if (normalized.includes('HOLD')) return 'hold';
    if (normalized.includes('REQUEST') || normalized.includes('PENDING')) return 'pending';
    if (normalized.includes('FINAL')) return 'review';
    if (normalized.includes('COMPLETED')) return 'completed';
    return 'draft';
  }

  workflowStage(status: string, ndaStatus: string) {
    const combined = `${this.normalizeStatus(status)} ${this.normalizeStatus(ndaStatus)}`;
    if (combined.includes('REJECTED')) return 'Proposal Rejected';
    if (combined.includes('ACTIVE')) return 'Active';
    if (combined.includes('FINAL_APPROVAL_PENDING')) return 'Final Review';
    if (combined.includes('HOLD')) return 'On Hold';
    if (combined.includes('NDA_SIGNED') || combined.includes('SIGNED')) return 'NDA Signed';
    if (combined.includes('PROPOSAL_APPROVED')) return 'Proposal Approved';
    if (combined.includes('PROPOSAL')) return 'Proposal Received';
    return 'Request Sent';
  }

  requestReference(requirementId: string) {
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

  private customDesignValidationMessage() {
    if (!this.designCompanies().length) {
      return 'No design companies are available yet.';
    }
    return 'Please complete the highlighted fields before sending the request.';
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }
}

