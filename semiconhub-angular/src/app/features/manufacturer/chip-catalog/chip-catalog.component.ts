import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerChip } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-chip-catalog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CurrencyPipe],
  templateUrl: './chip-catalog.component.html',
  styleUrls: ['./chip-catalog.component.scss']
})
export class ChipCatalogComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);

  chips = signal<ManufacturerChip[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  keyword = signal('');
  totalElements = signal(0);
  page = signal(0);
  size = signal(10);
  sortBy = signal('chipName');
  direction = signal<'asc' | 'desc'>('asc');
  editingChipId = signal<string | null>(null);

  readonly chipTypes = ['MICROCONTROLLER', 'PROCESSOR', 'FPGA', 'ASIC', 'SOC', 'MEMORY', 'SENSOR'];
  readonly statuses = ['ACTIVE', 'INACTIVE', 'PENDING', 'COMPLETED'];

  form = this.fb.nonNullable.group({
    chipName: ['', [Validators.required, Validators.minLength(2)]],
    chipType: ['MICROCONTROLLER', Validators.required],
    voltage: [''],
    packageType: [''],
    stockQuantity: [0, [Validators.required, Validators.min(0)]],
    moq: [1, [Validators.required, Validators.min(1)]],
    leadTime: [''],
    price: [0, [Validators.required, Validators.min(0)]],
    status: ['ACTIVE', Validators.required]
  });

  constructor() {
    this.loadChips();
  }

  loadChips(): void {
    this.loading.set(true);
    this.error.set(null);

    const request = {
      page: this.page(),
      size: this.size(),
      sortBy: this.sortBy(),
      direction: this.direction(),
      keyword: this.keyword().trim()
    };

    const source = request.keyword
      ? this.manufacturerService.searchChips(request.keyword, request.page, request.size)
      : this.manufacturerService.getChips(request);

    source.subscribe({
      next: (response) => {
        const chips = (response.content ?? []).filter((chip) => (chip.status ?? 'ACTIVE') === 'ACTIVE');
        this.chips.set(chips);
        this.totalElements.set(response.totalElements ?? chips.length);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load chip catalog.');
        this.loading.set(false);
      }
    });
  }

  saveChip(): void {
    const user = this.authService.currentUser();
    if (!user?.companyId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const payload = this.form.getRawValue();
    const request = this.editingChipId()
      ? this.manufacturerService.updateChip(this.editingChipId()!, payload)
      : this.manufacturerService.createChip({
          manufacturerCompanyId: user.companyId,
          chipName: payload.chipName,
          chipType: payload.chipType,
          voltage: payload.voltage,
          packageType: payload.packageType,
          stockQuantity: payload.stockQuantity,
          moq: payload.moq,
          leadTime: payload.leadTime,
          price: payload.price
        });

    request.subscribe({
      next: () => {
        this.success.set(this.editingChipId() ? 'Chip updated successfully.' : 'Chip created successfully.');
        this.resetForm();
        this.loadChips();
      },
      error: (err) => this.error.set(err.message || 'Failed to save chip.')
    });
  }

  editChip(chip: ManufacturerChip): void {
    this.editingChipId.set(chip.chipId);
    this.form.setValue({
      chipName: chip.chipName,
      chipType: chip.chipType,
      voltage: chip.voltage || '',
      packageType: chip.packageType || '',
      stockQuantity: chip.stockQuantity,
      moq: chip.moq,
      leadTime: chip.leadTime || '',
      price: chip.price,
      status: chip.status || 'ACTIVE'
    });
  }

  deleteChip(chipId: string): void {
    this.manufacturerService.deleteChip(chipId).subscribe({
      next: () => {
        this.success.set('Chip deleted successfully.');
        this.chips.update((chips) => chips.filter((chip) => chip.chipId !== chipId));
        this.totalElements.update((value) => Math.max(0, value - 1));
        this.loadChips();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete chip.')
    });
  }

  resetForm(): void {
    this.editingChipId.set(null);
    this.form.reset({
      chipName: '',
      chipType: 'MICROCONTROLLER',
      voltage: '',
      packageType: '',
      stockQuantity: 0,
      moq: 1,
      leadTime: '',
      price: 0,
      status: 'ACTIVE'
    });
  }

  nextPage(): void {
    this.page.update((value) => value + 1);
    this.loadChips();
  }

  prevPage(): void {
    if (this.page() === 0) {
      return;
    }
    this.page.update((value) => value - 1);
    this.loadChips();
  }
}
