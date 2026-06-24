import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { DesignMilestone, DesignProject, DesignTableQuery } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-milestone-tracking',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './design-milestone-tracking.component.html',
  styleUrls: ['./design-milestone-tracking.component.scss']
})
export class DesignMilestoneTrackingComponent {
  private readonly designService = inject(DesignService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  query = signal<DesignTableQuery>({ page: 0, size: 10, sortBy: 'milestoneId', direction: 'desc', keyword: '' });
  milestones = signal<DesignMilestone[]>([]);
  projects = signal<DesignProject[]>([]);
  totalElements = signal(0);
  totalPages = signal(0);
  editingId = signal<string | null>(null);
  showCreateContainer = signal(false);

  form = this.fb.nonNullable.group({
    projectId: ['', Validators.required],
    milestoneName: ['', [Validators.required, Validators.minLength(3)]],
    milestoneStatus: ['PENDING', Validators.required],
    targetDate: [''],
    milestoneDescription: ['', [Validators.required, Validators.minLength(5)]]
  });

  totalMilestones = computed(() => this.totalElements());
  completedCount = computed(() => this.milestones().filter((item) => item.milestoneStatus?.toUpperCase() === 'COMPLETED').length);
  ongoingCount = computed(() => this.milestones().filter((item) => ['IN_PROGRESS', 'STARTED'].includes(item.milestoneStatus?.toUpperCase() ?? '')).length);
  delayedCount = computed(() => this.milestones().filter((item) => ['DELAYED', 'PENDING'].includes(item.milestoneStatus?.toUpperCase() ?? '')).length);

  constructor() {
    this.loadProjects();
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    this.designService.getMilestones(this.query()).subscribe({
      next: (response) => {
        this.milestones.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.totalPages.set(response.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load milestones.');
        this.loading.set(false);
      }
    });
  }

  loadProjects() {
    this.designService.getProjects({ page: 0, size: 50, sortBy: 'projectId', direction: 'desc' }).subscribe({
      next: (response) => this.projects.set(response.content ?? []),
      error: () => this.projects.set([])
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
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    const request = this.editingId()
      ? this.designService.updateMilestone(this.editingId()!, {
          milestoneName: raw.milestoneName,
          milestoneDescription: raw.milestoneDescription,
          targetDate: raw.targetDate || undefined,
          milestoneStatus: raw.milestoneStatus
        })
      : this.designService.createMilestone({
          projectId: raw.projectId,
          milestoneName: raw.milestoneName,
          milestoneDescription: raw.milestoneDescription,
          targetDate: raw.targetDate || undefined,
          milestoneStatus: raw.milestoneStatus
        });

    request.subscribe({
      next: () => {
        this.success.set(this.editingId() ? 'Milestone updated successfully.' : 'Milestone created successfully.');
        this.saving.set(false);
        this.reset();
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save milestone.');
        this.saving.set(false);
      }
    });
  }

  edit(item: DesignMilestone) {
    this.editingId.set(item.milestoneId);
    this.showCreateContainer.set(true);
    this.form.setValue({
      projectId: item.projectId,
      milestoneName: item.milestoneName || '',
      milestoneStatus: item.milestoneStatus || 'PENDING',
      targetDate: item.targetDate || '',
      milestoneDescription: item.milestoneDescription || ''
    });
  }

  start(milestoneId: string) {
    this.designService.startMilestone(milestoneId).subscribe({
      next: () => {
        this.success.set('Milestone started successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to start milestone.')
    });
  }

  complete(milestoneId: string) {
    this.designService.completeMilestone(milestoneId).subscribe({
      next: () => {
        this.success.set('Milestone completed successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to complete milestone.')
    });
  }

  remove(milestoneId: string) {
    this.designService.deleteMilestone(milestoneId).subscribe({
      next: () => {
        this.success.set('Milestone deleted successfully.');
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete milestone.')
    });
  }

  reset() {
    this.editingId.set(null);
    this.showCreateContainer.set(false);
    this.form.reset({
      projectId: '',
      milestoneName: '',
      milestoneStatus: 'PENDING',
      targetDate: '',
      milestoneDescription: ''
    });
  }

  openCreateContainer() {
    this.editingId.set(null);
    this.success.set(null);
    this.error.set(null);
    this.form.reset({
      projectId: '',
      milestoneName: '',
      milestoneStatus: 'PENDING',
      targetDate: '',
      milestoneDescription: ''
    });
    this.showCreateContainer.set(true);
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  projectCode(projectId: string) {
    const compact = (projectId || '').replace(/-/g, '').toUpperCase();
    return `PRJ-${compact.slice(0, 8)}`;
  }

  trackByMilestone(_: number, item: DesignMilestone) {
    return item.milestoneId;
  }
}
