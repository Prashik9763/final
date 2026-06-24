import { Component, inject, signal } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { ManufacturerInventoryRecord } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-inventory',
  standalone: true,
  imports: [CommonModule, CurrencyPipe],
  templateUrl: './manufacturer-inventory.component.html',
  styleUrls: ['./manufacturer-inventory.component.scss']
})
export class ManufacturerInventoryComponent {
  private manufacturerService = inject(ManufacturerService);

  inventory = signal<ManufacturerInventoryRecord[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);

  constructor() {
    this.loadInventory();
  }

  loadInventory(): void {
    this.loading.set(true);
    this.manufacturerService.getInventory({ page: 0, size: 20, sortBy: 'inventoryId', direction: 'desc' }).subscribe({
      next: (response) => {
        this.inventory.set(response.content ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load inventory.');
        this.loading.set(false);
      }
    });
  }
}
