import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { getManufacturerRoleKind } from '../../../core/auth/role-routing.util';
import { AuthService } from '../../../core/auth/auth.service';
import { User } from '../../../core/models';
import { NotificationPreferencesService } from '../../../core/services/notification-preferences.service';
import { ManufacturerCompanyProfile } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

function matchingPasswords(control: AbstractControl): ValidationErrors | null {
  const newPassword = control.get('newPassword')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  if (!newPassword || !confirmPassword) {
    return null;
  }
  return newPassword === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  selector: 'app-manufacturer-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './manufacturer-settings.component.html',
  styleUrls: ['./manufacturer-settings.component.scss']
})
export class ManufacturerSettingsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly manufacturerService = inject(ManufacturerService);
  private readonly authService = inject(AuthService);
  private readonly notificationPreferencesService = inject(NotificationPreferencesService);

  company = signal<ManufacturerCompanyProfile | null>(null);
  success = signal<string | null>(null);
  error = signal<string | null>(null);
  preferenceMessage = signal<string | null>(null);
  currentUser = this.authService.currentUser;
  isCompanyAdmin = computed(() => getManufacturerRoleKind(this.currentUser()?.roleName || this.currentUser()?.role) === 'company-admin');

  profileForm = this.fb.nonNullable.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: [''],
    role: [{ value: '', disabled: true }],
    departmentName: [{ value: '', disabled: true }],
    companyName: [{ value: '', disabled: true }]
  });

  companyForm = this.fb.nonNullable.group({
    companyName: ['', Validators.required],
    companyType: ['MANUFACTURER', Validators.required],
    industry: [''],
    email: ['', Validators.email],
    contactNumber: [''],
    address: [''],
    country: ['']
  });

  preferencesForm = this.fb.nonNullable.group({
    emailNotifications: [true],
    qcAlerts: [true],
    productionUpdates: [true],
    rfqNotifications: [false],
    darkMode: [false],
    autoReportExport: [false]
  });

  passwordForm = this.fb.nonNullable.group(
    {
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    },
    { validators: matchingPasswords }
  );

  passwordMismatch = computed(() => this.passwordForm.hasError('passwordMismatch'));

  constructor() {
    this.loadProfile();
    this.loadPreferences();
    if (this.isCompanyAdmin()) {
      this.loadCompany();
    }
  }

  loadProfile(): void {
    const user = this.currentUser();
    if (!user) {
      return;
    }

    this.profileForm.patchValue({
      fullName: user.fullName || '',
      email: user.email || '',
      phoneNumber: user.phoneNumber || '',
      role: user.roleName || user.role || '',
      departmentName: user.departmentName || 'Not assigned',
      companyName: user.companyName || ''
    });
  }

  saveProfile(): void {
    const user = this.currentUser();
    if (!user?.userId || this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const { fullName, email, phoneNumber } = this.profileForm.getRawValue();
    this.error.set(null);
    this.success.set(null);

    this.manufacturerService.updateMyProfile({
      fullName,
      email,
      phoneNumber
    }).subscribe({
      next: (updated) => {
        const mergedUser: User = {
          ...user,
          ...updated,
          role: updated.roleName || updated.role || user.role,
          roleName: updated.roleName || updated.role || user.roleName
        };
        this.authService.currentUser.set(mergedUser);
        this.loadProfile();
        this.success.set('Profile updated successfully.');
      },
      error: (err) => this.error.set(err.message || 'Failed to update profile.')
    });
  }

  loadCompany(): void {
    const user = this.authService.currentUser();
    if (!user?.companyId || !this.isCompanyAdmin()) {
      return;
    }

    this.manufacturerService.getCompany(user.companyId).subscribe({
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
      error: (err) => this.error.set(err.message || 'Failed to load company settings.')
    });
  }

  saveCompany(): void {
    const company = this.company();
    if (!this.isCompanyAdmin() || !company || this.companyForm.invalid) {
      this.companyForm.markAllAsTouched();
      return;
    }

    this.manufacturerService.updateCompany(company.companyId, this.companyForm.getRawValue()).subscribe({
      next: (updated) => {
        this.company.set(updated);
        this.success.set('Company settings updated successfully.');
      },
      error: (err) => this.error.set(err.message || 'Failed to update company settings.')
    });
  }

  savePreferences(): void {
    this.error.set(null);
    this.success.set(null);
    this.notificationPreferencesService.saveCurrent(this.preferencesForm.getRawValue()).subscribe({
      next: () => {
        this.preferenceMessage.set('Notification preferences saved.');
        this.success.set('Notification preferences updated successfully.');
      },
      error: (err) => this.error.set(err.message || 'Failed to save notification preferences.')
    });
  }

  changePassword(): void {
    const user = this.authService.currentUser();
    if (!user?.userId || this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const { oldPassword, newPassword } = this.passwordForm.getRawValue();

    this.manufacturerService.changePassword(user.userId, { oldPassword, newPassword }).subscribe({
      next: () => {
        this.passwordForm.reset({ oldPassword: '', newPassword: '', confirmPassword: '' });
        this.success.set('Password updated successfully.');
        this.preferenceMessage.set(null);
      },
      error: (err) => this.error.set(err.message || 'Failed to update password.')
    });
  }

  private loadPreferences(): void {
    this.notificationPreferencesService.getCurrent().subscribe({
      next: (preferences) => this.preferencesForm.patchValue(preferences as Partial<{
        emailNotifications: boolean;
        qcAlerts: boolean;
        productionUpdates: boolean;
        rfqNotifications: boolean;
        darkMode: boolean;
        autoReportExport: boolean;
      }>),
      error: () => {
        // Keep defaults when the user has no saved preferences yet.
      }
    });
  }
}
