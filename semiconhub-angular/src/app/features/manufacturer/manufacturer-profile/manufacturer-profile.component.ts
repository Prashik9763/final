import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './manufacturer-profile.component.html',
  styleUrls: ['./manufacturer-profile.component.scss']
})
export class ManufacturerProfileComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);

  success = signal<string | null>(null);
  error = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: ['']
  });

  constructor() {
    const user = this.authService.currentUser();
    if (user) {
      this.form.patchValue({
        fullName: user.fullName,
        email: user.email,
        phoneNumber: user.phoneNumber || ''
      });
    }
  }

  save(): void {
    const user = this.authService.currentUser();
    if (!user?.userId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.manufacturerService.updateProfile(user.userId, this.form.getRawValue()).subscribe({
      next: () => this.success.set('Manufacturer profile updated successfully.'),
      error: (err) => this.error.set(err.message || 'Failed to update manufacturer profile.')
    });
  }
}
