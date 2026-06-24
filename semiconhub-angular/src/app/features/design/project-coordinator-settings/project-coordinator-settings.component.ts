import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { formatRoleLabelForUser } from '../../../core/auth/role-routing.util';
import { User } from '../../../core/models';
import { DesignCompanyProfile } from '../design.models';
import { DesignService } from '../design.service';

function matchingPasswords(control: AbstractControl): ValidationErrors | null {
  const newPassword = control.get('newPassword')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  if (!newPassword || !confirmPassword) {
    return null;
  }
  return newPassword === confirmPassword ? null : { passwordMismatch: true };
}

@Component({
  selector: 'app-project-coordinator-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './project-coordinator-settings.component.html',
  styleUrls: ['./project-coordinator-settings.component.scss']
})
export class ProjectCoordinatorSettingsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly designService = inject(DesignService);

  currentUser = this.authService.currentUser;
  company = signal<DesignCompanyProfile | null>(null);
  success = signal<string | null>(null);
  error = signal<string | null>(null);
  passwordMismatch = computed(() => this.passwordForm.hasError('passwordMismatch'));
  roleLabel = computed(() => formatRoleLabelForUser(this.currentUser()));

  profileForm = this.fb.nonNullable.group({
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: [''],
    role: [{ value: '', disabled: true }],
    departmentName: [{ value: '', disabled: true }],
    companyName: [{ value: '', disabled: true }]
  });

  passwordForm = this.fb.nonNullable.group(
    {
      currentPassword: ['', [Validators.required, Validators.minLength(6)]],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    },
    { validators: matchingPasswords }
  );

  constructor() {
    this.loadProfile();
    this.loadCompany();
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
      role: this.roleLabel(),
      departmentName: user.departmentName || 'Project Coordinator',
      companyName: user.companyName || ''
    });
  }

  saveProfile(): void {
    const currentUser = this.currentUser();
    if (!currentUser?.userId || this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const { fullName, email, phoneNumber } = this.profileForm.getRawValue();
    this.error.set(null);
    this.success.set(null);

    this.designService.updateProfile(currentUser.userId, { fullName, email, phoneNumber }).subscribe({
      next: (updated) => {
        const mergedUser: User = {
          ...currentUser,
          ...updated,
          role: currentUser.role || updated.role || 'DESIGN_HOUSE',
          roleName: this.roleLabel(),
          departmentName: currentUser.departmentName || updated.departmentName || 'Project Coordinator'
        };
        this.authService.currentUser.set(mergedUser);
        this.loadProfile();
        this.success.set('Profile updated successfully.');
      },
      error: (err) => this.error.set(err.message || 'Failed to update profile.')
    });
  }

  loadCompany(): void {
    const user = this.currentUser();
    if (!user?.companyId) {
      return;
    }

    this.designService.getCompany(user.companyId).subscribe({
      next: (company) => this.company.set(company),
      error: () => this.company.set(null)
    });
  }

  changePassword(): void {
    const currentUser = this.currentUser();
    const raw = this.passwordForm.getRawValue();
    if (!currentUser?.userId || this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }
    this.error.set(null);
    this.success.set(null);

    this.designService.changePassword(currentUser.userId, {
      currentPassword: raw.currentPassword,
      newPassword: raw.newPassword
    }).subscribe({
      next: () => {
        this.passwordForm.reset({ currentPassword: '', newPassword: '', confirmPassword: '' });
        this.success.set('Password changed successfully.');
        this.error.set(null);
      },
      error: (err) => this.error.set(err.message || 'Failed to change password.')
    });
  }
}
