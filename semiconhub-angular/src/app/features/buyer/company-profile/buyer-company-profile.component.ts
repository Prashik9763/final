import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerService } from '../buyer.service';
import { BuyerCompany } from '../buyer.models';

@Component({
  selector: 'app-buyer-company-profile',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './buyer-company-profile.component.html',
  styleUrls: ['./buyer-company-profile.component.scss']
})
export class BuyerCompanyProfileComponent {
  private authService = inject(AuthService);
  private buyerService = inject(BuyerService);
  private fb = inject(FormBuilder);

  company = signal<BuyerCompany | null>(null);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    companyName: ['', Validators.required],
    industry: [''],
    email: ['', Validators.email],
    contactNumber: [''],
    address: [''],
    country: ['']
  });

  constructor() {
    const companyId = this.authService.currentUser()?.companyId;
    if (!companyId) {
      this.error.set('Missing company context.');
      return;
    }
    this.buyerService.getCompany(companyId).subscribe({
      next: (company) => {
        this.company.set(company);
        this.form.patchValue(company);
      },
      error: (err) => this.error.set(err.message || 'Failed to load company profile.')
    });
  }

  save() {
    const companyId = this.company()?.companyId;
    if (!companyId) return;
    this.buyerService.updateCompany(companyId, this.form.getRawValue()).subscribe({
      next: (company) => {
        this.company.set(company);
        this.success.set('Company profile updated successfully.');
      },
      error: (err) => this.error.set(err.message || 'Failed to update company profile.')
    });
  }
}
