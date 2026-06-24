import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignProject, DesignProposal, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-management-projects-overview',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './design-management-projects-overview.component.html',
  styleUrls: ['./design-management-projects-overview.component.scss']
})
export class DesignManagementProjectsOverviewComponent {
  private readonly designService = inject(DesignService);
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  todayIso = signal(this.toDateInputValue(new Date()));
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc', keyword: '' });
  projects = signal<DesignProject[]>([]);
  proposals = signal<DesignProposal[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  showForm = signal(false);
  selectedProjectId = signal<string | null>(null);
  selectedProject = computed(() => this.projects().find((project) => project.projectId === this.selectedProjectId()) ?? null);

  inProgressCount = computed(() => this.projects().filter((item) => (item.projectStatus || '').toUpperCase() === 'IN_PROGRESS').length);
  completedCount = computed(() => this.projects().filter((item) => (item.projectStatus || '').toUpperCase() === 'COMPLETED').length);
  pendingCount = computed(() => this.projects().filter((item) => (item.projectStatus || '').toUpperCase() === 'PENDING').length);

  form = this.fb.nonNullable.group({
    proposalId: ['', Validators.required],
    projectName: ['', [Validators.required, Validators.minLength(3)]],
    projectDescription: ['', Validators.required],
    startDate: ['', [Validators.required, this.notPastDateValidator()]],
    endDate: ['', [Validators.required, this.notPastDateValidator()]],
    projectStatus: ['IN_PROGRESS', Validators.required]
  });

  constructor() {
    effect(() => {
      const companyId = this.authService.currentUser()?.companyId;
      if (!companyId) {
        this.projects.set([]);
        this.proposals.set([]);
        this.totalElements.set(0);
        this.totalPages.set(0);
        return;
      }

      this.load();
      this.loadProposals();
    });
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
        this.error.set(err.message || 'Failed to load projects overview.');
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

  updateSearch(value: string) {
    this.query.update((query) => ({ ...query, page: 0, keyword: value }));
    this.load();
  }

  openProjectModal() {
    this.showForm.set(true);
    this.selectedProjectId.set(null);
    this.form.reset({
      proposalId: '',
      projectName: '',
      projectDescription: '',
      startDate: '',
      endDate: '',
      projectStatus: 'IN_PROGRESS'
    });
  }

  closeProjectModal() {
    this.showForm.set(false);
    this.selectedProjectId.set(null);
  }

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    const value = this.form.getRawValue();
    this.designService.createProject({
      proposalId: value.proposalId,
      projectName: value.projectName,
      projectDescription: value.projectDescription,
      startDate: value.startDate || undefined,
      endDate: value.endDate || undefined,
      projectStatus: value.projectStatus
    }).subscribe({
      next: () => {
        this.success.set('Project created successfully.');
        this.saving.set(false);
        this.closeProjectModal();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to create project.');
        this.saving.set(false);
      }
    });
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

  showProjectDetails(projectId: string) {
    this.success.set(null);
    this.error.set(null);
    this.selectedProjectId.set(projectId);
    this.showForm.set(false);
  }

  closeProjectDetails() {
    this.selectedProjectId.set(null);
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  projectCode(projectId: string) {
    const compact = (projectId || '').replace(/-/g, '').toUpperCase();
    return `PRJ-${compact.slice(0, 8)}`;
  }

  selectedProjectCode() {
    const project = this.selectedProject();
    return project ? this.projectCode(project.projectId) : '';
  }

  dateError(controlName: 'startDate' | 'endDate') {
    const control = this.form.get(controlName);
    if (!control || !control.touched || !control.errors) {
      return '';
    }

    if (control.errors['required']) {
      return 'This date is required.';
    }

    if (control.errors['pastDate']) {
      return 'Previous dates are not allowed.';
    }

    return '';
  }

  private notPastDateValidator(): ValidatorFn {
    return (control: AbstractControl<string | null>): ValidationErrors | null => {
      const value = control.value;
      if (!value) {
        return null;
      }

      const selectedDate = new Date(`${value}T00:00:00`);
      const today = new Date();
      today.setHours(0, 0, 0, 0);

      return selectedDate < today ? { pastDate: true } : null;
    };
  }

  private toDateInputValue(date: Date): string {
    const year = date.getFullYear();
    const month = `${date.getMonth() + 1}`.padStart(2, '0');
    const day = `${date.getDate()}`.padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}
