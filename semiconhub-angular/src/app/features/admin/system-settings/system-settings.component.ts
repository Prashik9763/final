import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-system-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './system-settings.component.html',
  styleUrls: ['../admin-page.shared.scss', './system-settings.component.scss']
})
export class SystemSettingsComponent implements OnInit {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private adminService = inject(AdminService);

  isLoading = signal(false);
  isSaving = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  companyId = signal<string | null>(null);

  readonly settingsForm = this.fb.group({
    companyName: ['', Validators.required],
    companyType: [{ value: '', disabled: true }],
    industry: [''],
    email: ['', [Validators.required, Validators.email]],
    contactNumber: [''],
    address: [''],
    country: [''],
    gstNumber: [''],
    status: [{ value: '', disabled: true }]
  });

  ngOnInit(): void {
    const companyId = this.authService.currentUser()?.companyId ?? null;
    this.companyId.set(companyId);

    if (!companyId) {
      this.errorMessage.set('Missing admin company context. Re-authenticate and try again.');
      return;
    }

    this.loadSettings(companyId);
  }

  loadSettings(companyId: string): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.adminService.getCurrentAdminCompany(companyId).subscribe({
      next: (company) => {
        this.settingsForm.patchValue({
          companyName: company.companyName ?? '',
          companyType: company.companyType ?? '',
          industry: company.industry ?? '',
          email: company.email ?? '',
          contactNumber: company.contactNumber ?? '',
          address: company.address ?? '',
          country: company.country ?? '',
          gstNumber: company.gstNumber ?? '',
          status: company.status ?? ''
        });
        this.isLoading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err.message || 'Failed to load system settings.');
        this.isLoading.set(false);
      }
    });
  }

  saveSettings(): void {
    if (this.settingsForm.invalid || !this.companyId()) {
      this.settingsForm.markAllAsTouched();
      return;
    }

    this.isSaving.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const formValue = this.settingsForm.getRawValue();
    this.adminService.updateCurrentAdminCompany(this.companyId()!, {
      companyName: formValue.companyName ?? '',
      companyType: formValue.companyType ?? '',
      industry: formValue.industry ?? '',
      email: formValue.email ?? '',
      contactNumber: formValue.contactNumber ?? '',
      address: formValue.address ?? '',
      country: formValue.country ?? '',
      gstNumber: formValue.gstNumber ?? '',
      status: formValue.status ?? ''
    }).subscribe({
      next: () => {
        this.successMessage.set('System settings updated successfully.');
        this.isSaving.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err.message || 'Failed to update system settings.');
        this.isSaving.set(false);
      }
    });
  }

  reloadSettings(): void {
    const companyId = this.companyId();
    if (companyId) {
      this.loadSettings(companyId);
    }
  }
}
