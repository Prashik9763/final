import { CommonModule } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DocumentMediaService } from '../../../core/services/document-media.service';
import { AdminRegistrationApprovalService } from '../admin-registration-approval.service';
import { RegistrationApprovalDetail } from '../../../core/models';

@Component({
  selector: 'app-registration-approval-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './registration-approval-detail.component.html',
  styleUrls: ['./registration-approval-detail.component.scss']
})
export class RegistrationApprovalDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private fb = inject(FormBuilder);
  private approvalService = inject(AdminRegistrationApprovalService);
  private documentMediaService = inject(DocumentMediaService);

  detail = signal<RegistrationApprovalDetail | null>(null);
  isLoading = signal(false);
  isSubmitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  reviewForm = this.fb.group({
    reviewNotes: ['', [Validators.maxLength(2000)]]
  });

  isPendingReview = computed(() => this.detail()?.status === 'PENDING_REVIEW');

  ngOnInit(): void {
    this.loadDetail();
  }

  loadDetail(): void {
    const registrationDraftId = this.route.snapshot.paramMap.get('registrationDraftId');
    if (!registrationDraftId) {
      this.errorMessage.set('Registration draft id is missing.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.approvalService.getRegistrationDetail(registrationDraftId).subscribe({
      next: (detail) => {
        this.detail.set(detail);
        this.reviewForm.patchValue({
          reviewNotes: detail.reviewNotes || ''
        });
        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(err.message || 'Failed to load registration detail.');
      }
    });
  }

  approve(): void {
    const registrationDraftId = this.detail()?.registrationDraftId;
    if (!registrationDraftId) {
      return;
    }

    this.submitAction(() =>
      this.approvalService.approveRegistration(registrationDraftId, this.reviewForm.value.reviewNotes || undefined)
    , 'Registration approved successfully.');
  }

  reject(): void {
    const registrationDraftId = this.detail()?.registrationDraftId;
    const reviewNotes = (this.reviewForm.value.reviewNotes || '').trim();

    if (!registrationDraftId) {
      return;
    }

    if (!reviewNotes) {
      this.errorMessage.set('Review notes are required before rejecting a registration.');
      this.reviewForm.get('reviewNotes')?.markAsTouched();
      return;
    }

    this.submitAction(() =>
      this.approvalService.rejectRegistration(registrationDraftId, reviewNotes)
    , 'Registration rejected successfully.');
  }

  backToQueue(): void {
    this.router.navigate(['/admin/registrations']);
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

  getStatusClass(status?: string | null): string {
    return (status || 'unknown').toLowerCase();
  }

  documentUrl(documentId: string): string {
    return this.documentMediaService.documentUrl(documentId);
  }

  private submitAction(action: () => any, successMessage: string): void {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    action().subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.successMessage.set(successMessage);
        this.loadDetail();
      },
      error: (err: any) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.message || 'Failed to submit review action.');
      }
    });
  }
}
