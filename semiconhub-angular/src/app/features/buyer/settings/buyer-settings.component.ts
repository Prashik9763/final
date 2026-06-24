import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { NotificationPreferencesService } from '../../../core/services/notification-preferences.service';
import { BuyerService } from '../buyer.service';

@Component({
  selector: 'app-buyer-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './buyer-settings.component.html',
  styleUrls: ['./buyer-settings.component.scss']
})
export class BuyerSettingsComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private buyerService = inject(BuyerService);
  private notificationPreferencesService = inject(NotificationPreferencesService);

  user = this.authService.currentUser;
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  lastPasswordUpdate = signal('15 June 2026');

  private nameParts = (this.user()?.fullName ?? '').split(' ');

  profileForm = this.fb.nonNullable.group({
    firstName: [this.nameParts[0] ?? '', Validators.required],
    lastName: [this.nameParts.slice(1).join(' ') ?? '', Validators.required],
    designation: [this.user()?.departmentName ?? 'Procurement Manager'],
    email: [this.user()?.email ?? '', [Validators.required, Validators.email]],
    phoneNumber: [this.user()?.phoneNumber ?? '', Validators.required]
  });

  companyForm = this.fb.nonNullable.group({
    companyName: [this.user()?.companyName ?? '', Validators.required],
    procurementEmail: [this.user()?.email ?? '', [Validators.required, Validators.email]],
    companyLocation: [''],
    companyWebsite: [''],
    companyDescription: ['']
  });

  notificationForm = this.fb.nonNullable.group({
    rfqUpdates: [true],
    supplierMessages: [true],
    contractRenewalAlerts: [true],
    productionDelayAlerts: [true],
    requirementApprovalUpdates: [true],
    documentNotifications: [true],
    systemAnnouncements: [true]
  });

  passwordForm = this.fb.nonNullable.group({
    currentPassword: ['', Validators.required],
    newPassword: ['', [Validators.required, Validators.minLength(8), this.strongPasswordValidator]],
    confirmPassword: ['', Validators.required]
  }, { validators: this.passwordMatchValidator });

  constructor() {
    const companyId = this.user()?.companyId;
    if (companyId) {
      this.buyerService.getCompany(companyId).subscribe({
        next: (company) => this.companyForm.patchValue({
          companyName: company.companyName ?? '',
          procurementEmail: company.email ?? this.user()?.email ?? '',
          companyLocation: [company.address, company.country].filter(Boolean).join(', ')
        })
      });
    }

    this.loadNotificationSettings();
  }

  saveProfile() {
    const currentUser = this.user();
    if (!currentUser?.userId || this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    const value = this.profileForm.getRawValue();
    this.buyerService.updateProfile(currentUser.userId, {
      fullName: `${value.firstName} ${value.lastName}`.trim(),
      email: value.email,
      phoneNumber: value.phoneNumber,
      departmentName: value.designation
    }).subscribe({
      next: () => this.showSuccess('Profile updated successfully.'),
      error: (err) => this.showError(err.message || 'Failed to update profile.')
    });
  }

  saveNotificationSettings() {
    this.notificationPreferencesService.saveCurrent(this.notificationForm.getRawValue()).subscribe({
      next: () => this.showSuccess('Notification settings saved successfully.'),
      error: (err) => this.showError(err.message || 'Failed to save notification settings.')
    });
  }

  changePassword() {
    const currentUser = this.user();
    if (!currentUser?.userId || this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    const value = this.passwordForm.getRawValue();
    this.buyerService.changePassword(currentUser.userId, {
      currentPassword: value.currentPassword,
      newPassword: value.newPassword
    }).subscribe({
      next: () => {
        this.passwordForm.reset();
        this.lastPasswordUpdate.set(new Date().toLocaleDateString('en-IN', { day: '2-digit', month: 'long', year: 'numeric' }));
        this.showSuccess('Password changed successfully.');
      },
      error: () => this.showError('Current password is incorrect.')
    });
  }

  cancelPasswordChange() {
    this.passwordForm.reset();
    this.error.set(null);
  }

  isInvalid(controlName: string): boolean {
    const control = this.passwordForm.get(controlName);
    return !!control && control.invalid && (control.dirty || control.touched);
  }

  private passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const newPassword = control.get('newPassword')?.value;
    const confirmPassword = control.get('confirmPassword')?.value;
    return newPassword && confirmPassword && newPassword !== confirmPassword ? { passwordMismatch: true } : null;
  }

  private strongPasswordValidator(control: AbstractControl): ValidationErrors | null {
    const value = String(control.value ?? '');
    return /[A-Z]/.test(value) && /[a-z]/.test(value) && /\d/.test(value) && /[^A-Za-z0-9]/.test(value)
      ? null
      : { weakPassword: true };
  }

  private loadNotificationSettings() {
    this.notificationPreferencesService.getCurrent().subscribe({
      next: (preferences) => this.notificationForm.patchValue(preferences as Partial<{
        rfqUpdates: boolean;
        supplierMessages: boolean;
        contractRenewalAlerts: boolean;
        productionDelayAlerts: boolean;
        requirementApprovalUpdates: boolean;
        documentNotifications: boolean;
        systemAnnouncements: boolean;
      }>),
      error: () => {
        // Defaults stay if nothing has been saved yet.
      }
    });
  }

  private showSuccess(message: string) {
    this.error.set(null);
    this.success.set(message);
  }

  private showError(message: string) {
    this.success.set(null);
    this.error.set(message);
  }
}
