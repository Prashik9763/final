import { Component, inject, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { DistributorService } from '../distributor.service';

@Component({
  selector: 'app-distributor-settings',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './distributor-settings.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-settings.component.scss']
})
export class DistributorSettingsComponent {
  private fb = inject(FormBuilder);
  private distributorService = inject(DistributorService);

  saved = false;

  constructor() {
    effect(() => {
      const settings = this.distributorService.settings();
      if (settings) {
        this.form.patchValue({
          organizationName: settings.organizationName,
          registrationId: settings.registrationId,
          businessEmail: settings.businessEmail,
          region: settings.region
        });
      }
    });
  }

  form = this.fb.nonNullable.group({
    organizationName: [this.distributorService.settings()?.organizationName || '', Validators.required],
    registrationId: [this.distributorService.settings()?.registrationId || '', Validators.required],
    businessEmail: [this.distributorService.settings()?.businessEmail || '', [Validators.required, Validators.email]],
    region: [this.distributorService.settings()?.region || '', Validators.required]
  });

  save() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.distributorService.updateSettings(this.form.getRawValue());
    this.saved = true;
  }
}
