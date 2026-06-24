import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthPlatformMetrics, AuthService, RegisterRequest } from '../../../core/auth/auth.service';

function passwordStrengthValidator(control: AbstractControl): ValidationErrors | null {
  const value = String(control.value ?? '');

  if (!value) {
    return null;
  }

  const errors: Record<string, boolean> = {};

  if (value.length < 8) {
    errors['minLengthRule'] = true;
  }
  if (!/[A-Z]/.test(value)) {
    errors['uppercaseRule'] = true;
  }
  if (!/[0-9]/.test(value)) {
    errors['numberRule'] = true;
  }
  if (!/[!@#$%^&*]/.test(value)) {
    errors['specialRule'] = true;
  }

  return Object.keys(errors).length ? errors : null;
}

function passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;

  if (!password || !confirmPassword) {
    return null;
  }

  return password === confirmPassword ? null : { passwordMismatch: true };
}

interface PhoneCountry {
  label: string;
  code: string;
  digits: number | number[];
}

const PHONE_COUNTRIES: PhoneCountry[] = [
  { label: 'India', code: '+91', digits: 10 },
  { label: 'United States', code: '+1', digits: 10 },
  { label: 'Canada', code: '+1', digits: 10 },
  { label: 'United Kingdom', code: '+44', digits: 10 },
  { label: 'Germany', code: '+49', digits: [10, 11] },
  { label: 'France', code: '+33', digits: 9 },
  { label: 'Japan', code: '+81', digits: 10 },
  { label: 'China', code: '+86', digits: 11 },
  { label: 'South Korea', code: '+82', digits: [9, 10] },
  { label: 'Singapore', code: '+65', digits: 8 },
  { label: 'United Arab Emirates', code: '+971', digits: 9 },
  { label: 'Australia', code: '+61', digits: 9 },
  { label: 'Brazil', code: '+55', digits: [10, 11] }
];

function mobileNumberValidator(control: AbstractControl): ValidationErrors | null {
  const countryCode = String(control.get('phoneCountryCode')?.value ?? '');
  const phoneNumber = String(control.get('phoneNumber')?.value ?? '');

  if (!countryCode || !phoneNumber) {
    return null;
  }

  const country = PHONE_COUNTRIES.find((item) => item.code === countryCode);
  const allowedDigits = country?.digits ?? [7, 15];
  const allowedDigitList: number[] = Array.isArray(allowedDigits) ? allowedDigits : [allowedDigits];

  if (!/^\d+$/.test(phoneNumber) || !allowedDigitList.includes(phoneNumber.length)) {
    return { phoneNumberInvalid: true };
  }

  return null;
}

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent implements OnInit {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);

  currentStep = signal(1);
  selectedType = signal<string | null>(null);
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  showPassword = signal(false);
  showConfirmPassword = signal(false);
  selectedBusinessFile = signal<File | null>(null);
  registrationDraftId = signal<string | null>(null);
  uploadedDocumentName = signal<string | null>(null);
  isUploadingDocument = signal(false);
  isSendingEmailOtp = signal(false);
  isVerifyingEmailOtp = signal(false);
  isEmailOtpSent = signal(false);
  isEmailVerified = signal(false);
  emailOtpStatusMessage = signal<string | null>(null);
  platformMetrics = signal<AuthPlatformMetrics | null>(null);

  ngOnInit() {
    this.authService.getPlatformMetrics().subscribe({
      next: (metrics) => this.platformMetrics.set(metrics),
      error: () => this.platformMetrics.set(null)
    });
  }

  registerForm = this.fb.group(
    {
      companyName: ['', Validators.required],
      companyType: ['', Validators.required],
      companyWebsite: ['', Validators.required],
      companyCountry: ['', Validators.required],
      gstNumber: ['', Validators.required],
      fullName: ['', Validators.required],
      adminRole: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, passwordStrengthValidator]],
      confirmPassword: ['', Validators.required],
      phoneNumber: ['', [Validators.required, Validators.pattern(/^\d{7,15}$/)]],
      phoneCountryCode: ['+91', Validators.required],
      emailOtp: [''],
      mobileOtp: [''],
      termsAccepted: [false, Validators.requiredTrue]
    },
    {
      validators: [passwordMatchValidator, mobileNumberValidator]
    }
  );

  phoneCountries: readonly PhoneCountry[] = PHONE_COUNTRIES;

  passwordRuleState() {
    const password = String(this.registerForm.get('password')?.value ?? '');
    return {
      hasValue: password.length > 0,
      minLengthRule: password.length >= 8,
      uppercaseRule: /[A-Z]/.test(password),
      numberRule: /[0-9]/.test(password),
      specialRule: /[!@#$%^&*]/.test(password)
    };
  }

  mobileNumberHasError() {
    return !!this.registerForm.errors?.['phoneNumberInvalid']
      && (!!this.registerForm.get('phoneNumber')?.touched || this.registerForm.touched);
  }

  selectedPhoneCountry() {
    return this.phoneCountries.find((country) => country.code === this.registerForm.get('phoneCountryCode')?.value)
      ?? this.phoneCountries[0];
  }

  phoneNumberHint() {
    const digits = this.selectedPhoneCountry().digits;
    return Array.isArray(digits) ? `${digits.join(' or ')} digits` : `${digits} digits`;
  }

  normalizePhoneNumber(event: Event) {
    const input = event.target as HTMLInputElement;
    const digits = input.value.replace(/\D/g, '');
    this.registerForm.patchValue({ phoneNumber: digits }, { emitEvent: false });
    input.value = digits;
    this.registerForm.updateValueAndValidity();
  }

  formatMetric(value: number | null | undefined) {
    if (value === null || value === undefined) {
      return '--';
    }

    return new Intl.NumberFormat('en-US', {
      notation: value >= 10000 ? 'compact' : 'standard',
      maximumFractionDigits: 1
    }).format(value);
  }

  selectOrgType(type: string) {
    this.selectedType.set(type);
    this.registerForm.patchValue({ companyType: type });
  }

  nextStep() {
    this.errorMessage.set(null);

    if (this.currentStep() === 1 && !this.selectedType()) {
      return;
    }

    if (this.currentStep() === 2) {
      this.markControlsTouched(['companyName', 'companyWebsite', 'companyCountry', 'gstNumber', 'email']);
      if (this.hasInvalidControls(['companyName', 'companyWebsite', 'companyCountry', 'gstNumber', 'email'])) {
        return;
      }
    }

      if (this.currentStep() === 3) {
        if (!this.selectedBusinessFile()) {
          this.errorMessage.set('Upload a business verification document before continuing.');
          return;
        }

        if (!this.registrationDraftId()) {
          this.uploadBusinessDocument();
          return;
        }
      }

      if (this.currentStep() === 4) {
        this.markControlsTouched(['fullName', 'adminRole', 'phoneNumber', 'password', 'confirmPassword']);
        if (
          this.hasInvalidControls(['fullName', 'adminRole', 'phoneNumber', 'password', 'confirmPassword']) ||
          !!this.registerForm.errors?.['phoneNumberInvalid'] ||
          !!this.registerForm.errors?.['passwordMismatch']
        ) {
          if (this.registerForm.errors?.['phoneNumberInvalid']) {
            this.errorMessage.set(`Enter a valid ${this.phoneNumberHint()} mobile number for ${this.selectedPhoneCountry().label}.`);
          }
          return;
        }
      }

      if (this.currentStep() === 5 && !this.isEmailVerified()) {
        this.errorMessage.set('Verify your email OTP before continuing.');
        return;
      }

      this.currentStep.update((step) => Math.min(6, step + 1));
  }

  prevStep() {
    this.errorMessage.set(null);
    this.currentStep.update((step) => Math.max(1, step - 1));
  }

  togglePasswordVisibility() {
    this.showPassword.update((value) => !value);
  }

  toggleConfirmPasswordVisibility() {
    this.showConfirmPassword.update((value) => !value);
  }

  onSubmit() {
    this.registerForm.markAllAsTouched();

    if (this.registerForm.errors?.['phoneNumberInvalid']) {
      this.currentStep.set(4);
      this.errorMessage.set(`Enter a valid ${this.phoneNumberHint()} mobile number for ${this.selectedPhoneCountry().label}.`);
      return;
    }

    if (this.registerForm.invalid) {
      this.errorMessage.set('Please fix the highlighted fields before submitting registration.');
      return;
    }

    if (!this.registrationDraftId()) {
      this.errorMessage.set('Upload a business verification document before submitting registration.');
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    const formValue = this.registerForm.getRawValue();
    const request: RegisterRequest = {
      companyName: formValue.companyName ?? '',
      companyType: formValue.companyType ?? '',
      companyWebsite: formValue.companyWebsite ?? '',
      companyCountry: formValue.companyCountry ?? '',
      gstNumber: formValue.gstNumber ?? '',
      fullName: formValue.fullName ?? '',
      adminRole: formValue.adminRole ?? '',
      email: (formValue.email ?? '').toLowerCase(),
      phoneNumber: `${formValue.phoneCountryCode ?? ''} ${formValue.phoneNumber ?? ''}`.trim(),
      password: formValue.password ?? '',
      confirmPassword: formValue.confirmPassword ?? '',
      termsAccepted: !!formValue.termsAccepted,
      registrationDraftId: this.registrationDraftId() ?? undefined
    };

    this.authService.register(request).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.successMessage.set(
          'Organization and administrator registered successfully. Platform administrators will review your verification details soon.'
        );
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set(this.friendlyErrorMessage(err, 'An error occurred during registration. Please check your inputs and try again.'));
      }
    });
  }

  onBusinessDocSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedBusinessFile.set(file);
    this.registrationDraftId.set(null);
    this.uploadedDocumentName.set(null);
    this.isEmailOtpSent.set(false);
    this.isEmailVerified.set(false);
    this.emailOtpStatusMessage.set(null);
    this.errorMessage.set(null);
  }

  sendEmailOtp() {
    const draftId = this.registrationDraftId();
    const emailControl = this.registerForm.get('email');

    emailControl?.markAsTouched();
    if (!draftId || emailControl?.invalid) {
      this.errorMessage.set('A valid business email and uploaded registration document are required first.');
      return;
    }

    this.isSendingEmailOtp.set(true);
    this.errorMessage.set(null);
    this.emailOtpStatusMessage.set(null);

    this.authService.sendRegistrationEmailOtp(draftId, String(emailControl?.value ?? '').toLowerCase()).subscribe({
      next: (response) => {
        this.isSendingEmailOtp.set(false);
        this.isEmailOtpSent.set(response.emailOtpSent);
        this.isEmailVerified.set(response.emailVerified);
        this.emailOtpStatusMessage.set(response.message);
      },
      error: (err) => {
        this.isSendingEmailOtp.set(false);
        this.errorMessage.set(this.friendlyErrorMessage(err, 'Failed to generate email OTP. Please try again.'));
      }
    });
  }

  verifyEmailOtp() {
    const draftId = this.registrationDraftId();
    const email = String(this.registerForm.get('email')?.value ?? '').toLowerCase();
    const otp = String(this.registerForm.get('emailOtp')?.value ?? '').trim();

    this.registerForm.get('emailOtp')?.markAsTouched();

    if (!draftId || !email || !otp) {
      this.errorMessage.set('Enter the email OTP before verification.');
      return;
    }

    this.isVerifyingEmailOtp.set(true);
    this.errorMessage.set(null);
    this.emailOtpStatusMessage.set(null);

    this.authService.verifyRegistrationEmailOtp(draftId, email, otp).subscribe({
      next: (response) => {
        this.isVerifyingEmailOtp.set(false);
        this.isEmailOtpSent.set(response.emailOtpSent);
        this.isEmailVerified.set(response.emailVerified);
        this.emailOtpStatusMessage.set(response.message);
      },
      error: (err) => {
        this.isVerifyingEmailOtp.set(false);
        this.errorMessage.set(this.friendlyErrorMessage(err, 'Email OTP verification failed. Please try again.'));
      }
    });
  }

  private uploadBusinessDocument() {
    const file = this.selectedBusinessFile();
    if (!file) {
      return;
    }

    this.isUploadingDocument.set(true);
    this.errorMessage.set(null);

    this.authService.uploadRegistrationDocument(file).subscribe({
      next: (response) => {
        this.isUploadingDocument.set(false);
        this.registrationDraftId.set(response.registrationDraftId);
        this.uploadedDocumentName.set(response.document.documentName);
        this.currentStep.update((step) => Math.min(6, step + 1));
      },
      error: (err) => {
        this.isUploadingDocument.set(false);
        this.errorMessage.set(this.friendlyErrorMessage(err, 'Business document upload failed. Please try again.'));
      }
    });
  }

  private markControlsTouched(controlNames: string[]) {
    for (const controlName of controlNames) {
      this.registerForm.get(controlName)?.markAsTouched();
    }
  }

  private hasInvalidControls(controlNames: string[]) {
    return controlNames.some((controlName) => this.registerForm.get(controlName)?.invalid);
  }

  private friendlyErrorMessage(err: any, fallback: string) {
    const message = String(err?.error?.message || err?.message || '').trim();
    const lower = message.toLowerCase();

    if (!message) {
      return fallback;
    }

    if (lower.includes('could not execute') || lower.includes('duplicate entry') || lower.includes('constraint') || lower.includes('sql')) {
      if (lower.includes('contact_number') || lower.includes('mobile') || lower.includes('phone')) {
        return 'This mobile number is already registered. Use a different mobile number.';
      }
      if (lower.includes('email')) {
        return 'This email is already registered. Use a different business email.';
      }
      if (lower.includes('gst')) {
        return 'This GST / registration number is already registered.';
      }
      return 'This registration information already exists. Please check your details and try again.';
    }

    return message;
  }
}
