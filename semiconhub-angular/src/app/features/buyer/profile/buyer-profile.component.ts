import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerService } from '../buyer.service';

@Component({
  selector: 'app-buyer-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './buyer-profile.component.html',
  styleUrls: ['./buyer-profile.component.scss']
})
export class BuyerProfileComponent {
  private authService = inject(AuthService);
  private buyerService = inject(BuyerService);
  private fb = inject(FormBuilder);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  user = this.authService.currentUser();

  form = this.fb.nonNullable.group({
    fullName: [this.user?.fullName ?? '', [Validators.required, Validators.minLength(2)]],
    phoneNumber: [this.user?.phoneNumber ?? ''],
    status: [this.user?.status ?? 'ACTIVE', Validators.required]
  });

  save() {
    if (!this.user?.userId) return;
    this.buyerService.updateProfile(this.user.userId, this.form.getRawValue()).subscribe({
      next: () => this.success.set('Buyer profile updated successfully.'),
      error: (err) => this.error.set(err.message || 'Failed to update buyer profile.')
    });
  }
}
