import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignCompanyProfile } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-management-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './design-management-settings.component.html',
  styleUrls: ['./design-management-settings.component.scss']
})
export class DesignManagementSettingsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly designService = inject(DesignService);

  company = signal<DesignCompanyProfile | null>(null);
  success = signal<string | null>(null);
  error = signal<string | null>(null);
  search = signal('');
  platformSettings = signal({
    rfqExpiryDuration: '14 days',
    maxFileUpload: '25 MB',
    passwordPolicy: 'Strong password required'
  });

  companyForm = this.fb.nonNullable.group({
    companyName: ['', Validators.required],
    companyType: ['DESIGN_HOUSE', Validators.required],
    industry: [''],
    email: ['', Validators.email],
    contactNumber: [''],
    address: [''],
    country: ['']
  });

  passwordForm = this.fb.nonNullable.group({
    oldPassword: ['', Validators.required],
    newPassword: ['', [Validators.required, Validators.minLength(6)]]
  });

  constructor() {
    this.load();
  }

  load() {
    const user = this.authService.currentUser();
    if (!user?.companyId) {
      return;
    }
    this.designService.getCompany(user.companyId).subscribe({
      next: (company) => {
        this.company.set(company);
        this.companyForm.patchValue({
          companyName: company.companyName,
          companyType: company.companyType,
          industry: company.industry || '',
          email: company.email || '',
          contactNumber: company.contactNumber || '',
          address: company.address || '',
          country: company.country || ''
        });
      },
      error: (err) => this.error.set(err.message || 'Failed to load design company settings.')
    });
  }

  saveCompany() {
    const company = this.company();
    if (!company || this.companyForm.invalid) {
      this.companyForm.markAllAsTouched();
      return;
    }
    this.designService.updateCompany(company.companyId, this.companyForm.getRawValue()).subscribe({
      next: (updated) => {
        this.company.set(updated);
        this.success.set('Platform settings updated successfully.');
        this.error.set(null);
      },
      error: (err) => this.error.set(err.message || 'Failed to update company settings.')
    });
  }

  changePassword() {
    const user = this.authService.currentUser();
    if (!user?.userId || this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    this.designService.changePassword(user.userId, this.passwordForm.getRawValue()).subscribe({
      next: () => {
        this.passwordForm.reset({ oldPassword: '', newPassword: '' });
        this.success.set('Password changed successfully.');
        this.error.set(null);
      },
      error: (err) => this.error.set(err.message || 'Failed to change password.')
    });
  }

  quickAction(label: string) {
    this.success.set(`${label} request captured.`);
    this.error.set(null);
  }

  deleteAccount() {
    this.error.set('Account deletion is not exposed through the current Design House API surface.');
  }

  updatePlatformSetting(key: 'rfqExpiryDuration' | 'maxFileUpload' | 'passwordPolicy', value: string) {
    this.platformSettings.update((state) => ({ ...state, [key]: value }));
  }

  matchesSearch(...values: string[]) {
    const filter = this.search().trim().toLowerCase();
    if (!filter) {
      return true;
    }
    return values.some((value) => value.toLowerCase().includes(filter));
  }
}
