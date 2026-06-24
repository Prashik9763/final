import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { DesignFeasibility, DesignProject, DesignProposal, DesignRequirement, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-project-coordinator-projects',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './project-coordinator-projects.component.html',
  styleUrls: ['./project-coordinator-projects.component.scss']
})
export class ProjectCoordinatorProjectsComponent {
  private readonly designService = inject(DesignService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc', keyword: '' });
  projects = signal<DesignProject[]>([]);
  proposals = signal<DesignProposal[]>([]);
  requirements = signal<DesignRequirement[]>([]);
  feasibility = signal<DesignFeasibility[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  editingProjectId = signal<string | null>(null);
  showForm = signal(false);

  ongoingProjects = computed(() => this.projects().filter((project) => project.projectStatus?.toUpperCase() === 'IN_PROGRESS').length);
  completedProjects = computed(() => this.projects().filter((project) => project.projectStatus?.toUpperCase() === 'COMPLETED').length);
  delayedProjects = computed(() => this.projects().filter((project) => !project.endDate).length);

  form = this.fb.nonNullable.group({
    requirementId: ['', Validators.required],
    proposalId: ['', Validators.required],
    projectName: ['', [Validators.required, Validators.minLength(3)]],
    projectDescription: [''],
    startDate: [''],
    endDate: [''],
    projectStatus: ['PENDING', Validators.required]
  });

  constructor() {
    this.loadProposals();
    this.loadRequirements();
    this.loadFeasibility();
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getProjects(this.query()).subscribe({
      next: (response) => {
        this.projects.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load projects.');
        this.loading.set(false);
      }
    });
  }

  loadProposals() {
    this.designService.getProposals({ page: 0, size: 50, sortBy: 'proposalId', direction: 'desc' }).subscribe({
      next: (response) => this.proposals.set(response.content ?? []),
      error: () => this.proposals.set([])
    });
  }

  loadRequirements() {
    this.designService.getRequirements({ page: 0, size: 100, sortBy: 'requirementId', direction: 'desc' }).subscribe({
      next: (response) => this.requirements.set(response.content ?? []),
      error: () => this.requirements.set([])
    });
  }

  loadFeasibility() {
    this.designService.getFeasibility({ page: 0, size: 100, sortBy: 'feasibilityId', direction: 'desc' }).subscribe({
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
    const nextPage = this.query().page + offset;
    if (nextPage < 0 || nextPage >= this.totalPages()) {
      return;
    }
    this.query.update((query) => ({ ...query, page: nextPage }));
    this.load();
  }

  openCreate() {
    this.showForm.set(true);
    this.editingProjectId.set(null);
    this.success.set(null);
    this.form.reset({
      requirementId: '',
      proposalId: '',
      projectName: '',
      projectDescription: '',
      startDate: '',
      endDate: '',
      projectStatus: 'PENDING'
    });
  }

  edit(project: DesignProject) {
    this.showForm.set(true);
    this.editingProjectId.set(project.projectId);
    this.form.setValue({
      requirementId: this.requirementIdForProposal(project.proposalId || ''),
      proposalId: project.proposalId || '',
      projectName: project.projectName || '',
      projectDescription: project.projectDescription || '',
      startDate: project.startDate || '',
      endDate: project.endDate || '',
      projectStatus: project.projectStatus || 'PENDING'
    });
  }

  onRequirementChange(requirementId: string) {
    const linkedProposal = this.proposalForRequirement(requirementId);
    this.form.controls.proposalId.setValue(linkedProposal?.proposalId ?? '');
  }

  cancelForm() {
    this.showForm.set(false);
    this.editingProjectId.set(null);
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);
    const raw = this.form.getRawValue();
    const linkedProposal = this.proposalForRequirement(raw.requirementId);
    const proposalId = raw.proposalId || linkedProposal?.proposalId || '';

    if (!proposalId) {
      this.saving.set(false);
      this.error.set('Select a requirement with a linked proposal, or choose a proposal manually.');
      return;
    }

    const request = this.editingProjectId()
      ? this.designService.updateProject(this.editingProjectId()!, {
          projectName: raw.projectName,
          projectDescription: raw.projectDescription,
          startDate: raw.startDate || undefined,
          endDate: raw.endDate || undefined,
          projectStatus: raw.projectStatus
        })
      : this.designService.createProject({
          requirementId: raw.requirementId || undefined,
          proposalId,
          projectName: raw.projectName,
          projectDescription: raw.projectDescription,
          startDate: raw.startDate || undefined,
          endDate: raw.endDate || undefined,
          projectStatus: raw.projectStatus
        });

    request.subscribe({
      next: () => {
        this.success.set(this.editingProjectId() ? 'Project updated successfully.' : 'Project created successfully.');
        this.saving.set(false);
        this.cancelForm();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save project.');
        this.saving.set(false);
      }
    });
  }

  complete(projectId: string) {
    this.designService.completeProject(projectId).subscribe({
      next: () => {
        this.success.set('Project marked as completed.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to complete project.')
    });
  }

  remove(projectId: string) {
    this.designService.deleteProject(projectId).subscribe({
      next: () => {
        this.success.set('Project deleted successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete project.')
    });
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  projectCode(projectId: string) {
    const compact = (projectId || '').replace(/-/g, '').toUpperCase();
    return `PRJ-${compact.slice(0, 8)}`;
  }

  trackByProject(_: number, item: DesignProject) {
    return item.projectId;
  }

  requirementLabel(requirementId: string) {
    return this.requirements().find((item) => item.requirementId === requirementId)?.title || 'Requirement';
  }

  requirementDetails(requirementId: string) {
    const requirement = this.requirements().find((item) => item.requirementId === requirementId);
    if (!requirement) {
      return '';
    }

    const feasibility = this.feasibility().find((item) => item.requirementId === requirementId);
    const proposal = feasibility ? this.proposals().find((item) => item.feasibilityId === feasibility.feasibilityId) : null;
    return [requirement.requirementId, feasibility ? `Feasibility ${feasibility.feasibilityId}` : 'No feasibility yet', proposal ? `Proposal ${proposal.proposalTitle}` : 'No proposal linked']
      .join(' · ');
  }

  proposalForRequirement(requirementId: string) {
    if (!requirementId) {
      return null;
    }

    const feasibility = this.feasibility().find((item) => item.requirementId === requirementId);
    if (!feasibility) {
      return null;
    }

    return this.proposals().find((proposal) => proposal.feasibilityId === feasibility.feasibilityId) ?? null;
  }

  requirementIdForProposal(proposalId: string) {
    if (!proposalId) {
      return '';
    }

    const proposal = this.proposals().find((item) => item.proposalId === proposalId);
    if (!proposal?.feasibilityId) {
      return '';
    }

    return this.feasibility().find((item) => item.feasibilityId === proposal.feasibilityId)?.requirementId ?? '';
  }

  manualProposalNeeded(requirementId: string) {
    return !this.proposalForRequirement(requirementId);
  }
}
