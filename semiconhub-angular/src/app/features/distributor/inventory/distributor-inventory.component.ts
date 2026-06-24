import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { DistributorChipOption, DistributorInventoryItem } from '../distributor.models';
import { DistributorService } from '../distributor.service';

@Component({
  selector: 'app-distributor-inventory',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './distributor-inventory.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-inventory.component.scss']
})
export class DistributorInventoryComponent {
  private readonly fb = inject(FormBuilder);
  private readonly distributorService = inject(DistributorService);
  private readonly authService = inject(AuthService);

  loading = signal(false);
  saving = signal(false);
  errorMessage = signal('');
  formErrorMessage = signal('');
  successMessage = signal('');
  formVisible = signal(false);
  detailsVisible = signal(false);
  chipDropdownOpen = signal(false);
  chipSearchTerm = signal('');
  editingId = signal<string | null>(null);
  selectedInventory = signal<DistributorInventoryItem | null>(null);
  searchTerm = signal('');
  statusFilter = signal<'All Status' | DistributorInventoryItem['status']>('All Status');
  warehouseFilter = signal('All Warehouse');
  pageIndex = signal(0);
  pageSize = signal(8);
  totalPages = signal(1);
  totalElements = signal(0);
  inventory = signal<DistributorInventoryItem[]>([]);
  chips = signal<DistributorChipOption[]>([]);
  imagePreview = signal('');
  availableStatuses = computed(() => {
    const statuses = new Set<DistributorInventoryItem['status']>();
    this.inventory().forEach((item) => statuses.add(item.status));
    return ['All Status', ...Array.from(statuses).sort()] as const;
  });
  availableWarehouses = computed(() => {
    const warehouses = new Set(
      this.inventory()
        .map((item) => item.warehouseLocation.trim())
        .filter(Boolean)
    );
    return ['All Warehouse', ...Array.from(warehouses).sort()];
  });
  filteredChips = computed(() => {
    const term = this.chipSearchTerm().trim().toLowerCase();
    if (!term) {
      return this.chips();
    }

    return this.chips().filter((chip) =>
      [chip.chipName, chip.manufacturerCompanyName]
        .filter(Boolean)
        .some((value) => value!.toLowerCase().includes(term))
    );
  });

  filteredInventory = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    const selectedStatus = this.statusFilter();
    const selectedWarehouse = this.warehouseFilter();

    return this.inventory().filter((item) => {
      const matchesSearch = !term || [
        item.chipName,
        item.chipId,
        item.distributorCompanyName,
        item.warehouseLocation,
        item.status
      ].some((value) => value.toLowerCase().includes(term));

      const matchesStatus = selectedStatus === 'All Status' || item.status === selectedStatus;
      const matchesWarehouse = selectedWarehouse === 'All Warehouse' || item.warehouseLocation === selectedWarehouse;

      return matchesSearch && matchesStatus && matchesWarehouse;
    });
  });

  form = this.fb.nonNullable.group({
    chipId: ['', Validators.required],
    warehouseLocation: ['', Validators.required],
    stock: [0, [Validators.required, Validators.min(0)]],
    price: [0, [Validators.required, Validators.min(0)]],
    status: this.fb.nonNullable.control<'Available' | 'Limited' | 'Out of Stock'>('Available', Validators.required),
    imageUrl: ['']
  });

  constructor() {
    this.loadChips();
    this.loadInventory(0);
  }

  setSearch(value: string) {
    this.searchTerm.set(value);
    this.pageIndex.set(0);
  }

  setStatusFilter(value: string) {
    this.statusFilter.set(
      value === 'Available' || value === 'Limited' || value === 'Out of Stock'
        ? value
        : 'All Status'
    );
    this.pageIndex.set(0);
  }

  setWarehouseFilter(value: string) {
    this.warehouseFilter.set(value || 'All Warehouse');
    this.pageIndex.set(0);
  }

  resetFilters() {
    this.searchTerm.set('');
    this.statusFilter.set('All Status');
    this.warehouseFilter.set('All Warehouse');
    this.pageIndex.set(0);
  }

  applyFilters() {
    this.pageIndex.set(0);
    this.loadInventory(0);
  }

  openCreateForm() {
    this.editingId.set(null);
    this.selectedInventory.set(null);
    this.errorMessage.set('');
    this.formErrorMessage.set('');
    this.successMessage.set('');
    this.chipDropdownOpen.set(false);
    this.form.reset({
      chipId: '',
      warehouseLocation: '',
      stock: 0,
      price: 0,
      status: 'Available',
      imageUrl: ''
    });
    this.imagePreview.set('');
    this.chipSearchTerm.set('');
    this.chipDropdownOpen.set(false);
    this.formVisible.set(true);
  }

  openEditForm(item: DistributorInventoryItem) {
    this.editingId.set(item.id);
    this.selectedInventory.set(item);
    this.errorMessage.set('');
    this.formErrorMessage.set('');
    this.successMessage.set('');
    this.chipDropdownOpen.set(false);
    this.form.reset({
      chipId: item.chipId,
      warehouseLocation: item.warehouseLocation,
      stock: item.stock,
      price: item.price,
      status: item.status,
      imageUrl: item.imageUrl || ''
    });
    this.imagePreview.set(item.imageUrl || '');
    this.chipSearchTerm.set('');
    this.chipDropdownOpen.set(false);
    this.formVisible.set(true);
  }

  openDetails(item: DistributorInventoryItem) {
    this.selectedInventory.set(item);
    this.detailsVisible.set(true);
  }

  closeDetails() {
    this.detailsVisible.set(false);
  }

  cancelForm() {
    this.formVisible.set(false);
    this.editingId.set(null);
    this.form.reset({
      chipId: '',
      warehouseLocation: '',
      stock: 0,
      price: 0,
      status: 'Available',
      imageUrl: ''
    });
    this.imagePreview.set('');
    this.chipSearchTerm.set('');
    this.chipDropdownOpen.set(false);
  }

  toggleChipDropdown() {
    this.chipDropdownOpen.update((value) => {
      const nextValue = !value;
      if (nextValue) {
        this.chipSearchTerm.set('');
      }
      return nextValue;
    });
  }

  closeChipDropdown() {
    this.chipDropdownOpen.set(false);
    this.chipSearchTerm.set('');
  }

  chooseChip(chipId: string) {
    this.form.patchValue({ chipId });
    this.form.get('chipId')?.markAsDirty();
    this.form.get('chipId')?.markAsTouched();
    this.formErrorMessage.set('');
    this.chipSearchTerm.set('');
    this.chipDropdownOpen.set(false);
  }

  submitForm() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.formErrorMessage.set('Please complete the required fields before creating the inventory item.');
      return;
    }

    const currentCompanyId = this.authService.currentUser()?.companyId;
    if (!currentCompanyId) {
      this.errorMessage.set('Unable to save inventory without a distributor account.');
      return;
    }

    const value = this.form.getRawValue();
    const payload = {
      distributorCompanyId: currentCompanyId,
      chipId: value.chipId,
      warehouseLocation: value.warehouseLocation,
      quantity: value.stock,
      unitPrice: value.price,
      inventoryStatus: this.mapStatusToBackend(value.status),
      imageUrl: value.imageUrl || ''
    };
    const isEditing = !!this.editingId();

    this.saving.set(true);
    const request$ = isEditing
      ? this.distributorService.updateInventory(this.editingId()!, payload)
      : this.distributorService.createInventory(payload);

    request$
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.loadInventory(this.pageIndex());
          this.formVisible.set(false);
          this.editingId.set(null);
          this.imagePreview.set('');
          this.chipSearchTerm.set('');
          this.chipDropdownOpen.set(false);
          this.form.reset({
            chipId: '',
            warehouseLocation: '',
            stock: 0,
            price: 0,
            status: 'Available',
            imageUrl: ''
          });
          this.successMessage.set(isEditing ? 'Inventory item updated successfully.' : 'Inventory item created successfully.');
        },
        error: (err) => {
          this.errorMessage.set(err?.error?.message || err.message || 'Failed to save inventory item.');
          this.formErrorMessage.set('');
        }
      });
  }

  deleteInventory(item: DistributorInventoryItem) {
    if (!window.confirm(`Delete ${item.chipName}?`)) {
      return;
    }

    this.distributorService.deleteInventory(item.id).subscribe({
      next: () => {
        const nextPage = Math.min(this.pageIndex(), Math.max(this.totalPages() - 1, 0));
        this.loadInventory(nextPage);
        this.successMessage.set('Inventory item deleted.');
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || err.message || 'Failed to delete inventory item.');
      }
    });
  }

  goToPage(offset: number) {
    const nextPage = this.pageIndex() + offset;
    if (nextPage < 0 || nextPage >= this.totalPages()) {
      return;
    }
    this.loadInventory(nextPage);
  }

  exportCatalog() {
    const rows = this.filteredInventory();
    const csvLines = [
      ['Chip', 'Company', 'Warehouse', 'Stock', 'Price', 'Status'],
      ...rows.map((item) => [
        item.chipName,
        item.distributorCompanyName,
        item.warehouseLocation,
        String(item.stock),
        String(item.price),
        item.status
      ])
    ].map((row) => row.map((value) => `"${String(value).replace(/"/g, '""')}"`).join(','));

    const blob = new Blob([csvLines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = 'inventory-catalog.csv';
    anchor.click();
    window.setTimeout(() => URL.revokeObjectURL(url), 0);
  }

  onImageSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) {
      this.form.patchValue({ imageUrl: '' });
      this.imagePreview.set('');
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      const result = typeof reader.result === 'string' ? reader.result : '';
      this.form.patchValue({ imageUrl: result });
      this.imagePreview.set(result);
    };
    reader.readAsDataURL(file);
  }

  chipNameFor(chipId: string) {
    return this.chips().find((chip) => chip.chipId === chipId)?.chipName || 'Selected chip';
  }

  shortCodeFor(chipId: string) {
    return chipId ? chipId.slice(0, 8).toUpperCase() : 'SKU';
  }

  statusClass(status: string) {
    return {
      'status-success': status === 'Available',
      'status-warning': status === 'Limited',
      'status-danger': status === 'Out of Stock'
    };
  }

  cardStatusClass(status: string) {
    return {
      'card-status-success': status === 'Available',
      'card-status-warning': status === 'Limited',
      'card-status-danger': status === 'Out of Stock'
    };
  }

  private loadChips() {
    this.distributorService.getActiveChips().subscribe({
      next: (chips) => this.chips.set(chips ?? []),
      error: () => this.chips.set([])
    });
  }

  private loadInventory(page: number) {
    this.loading.set(true);
    this.distributorService.getInventoryPage(page, this.pageSize(), 'inventoryId', 'desc').subscribe({
      next: (response) => {
        const items = (response.content ?? []).map((dto: any): DistributorInventoryItem => ({
          id: dto.inventoryId,
          chipId: dto.chipId || '',
          chipName: dto.chipName || '',
          distributorCompanyName: dto.distributorCompanyName || '',
          warehouseLocation: dto.warehouseLocation || '',
          stock: dto.quantity || 0,
          price: dto.unitPrice || 0,
          status: dto.inventoryStatus === 'AVAILABLE'
            ? 'Available'
            : dto.inventoryStatus === 'OUT_OF_STOCK'
              ? 'Out of Stock'
              : 'Limited',
          imageUrl: dto.imageUrl || ''
        }));

        this.inventory.set(items);
        this.pageIndex.set(response.number ?? page);
        this.totalPages.set(response.totalPages || 1);
        this.totalElements.set(response.totalElements || items.length);
        this.loading.set(false);
      },
      error: () => {
        this.inventory.set([]);
        this.totalPages.set(1);
        this.totalElements.set(0);
        this.loading.set(false);
      }
    });
  }

  private mapStatusToBackend(status: DistributorInventoryItem['status']) {
    return status === 'Out of Stock'
      ? 'OUT_OF_STOCK'
      : status === 'Limited'
        ? 'LIMITED'
        : 'AVAILABLE';
  }
}
