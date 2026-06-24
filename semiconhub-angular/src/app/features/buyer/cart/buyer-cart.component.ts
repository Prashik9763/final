import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BuyerCartService } from '../buyer-cart.service';
import { BuyerService } from '../buyer.service';
import { BuyerCartEntry } from '../buyer-cart.service';
import { ChipMarketplaceItem } from '../buyer.models';

@Component({
  selector: 'app-buyer-cart',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './buyer-cart.component.html',
  styleUrls: ['./buyer-cart.component.scss']
})
export class BuyerCartComponent {
  private buyerService = inject(BuyerService);
  readonly cartService = inject(BuyerCartService);
  private router = inject(Router);

  items = computed(() => this.cartService.items());
  selectedItems = computed(() => this.cartService.selectedItems());
  grandTotal = computed(() => this.cartService.grandTotal());
  checkoutAddress = signal('');
  paymentMethod = signal('CARD');
  placingOrder = signal(false);
  successMessage = signal<string | null>(null);
  errorMessage = signal<string | null>(null);

  trackItem(_: number, entry: BuyerCartEntry): string {
    return entry.chip.inventoryId || entry.chip.chipId;
  }

  openMarketplace(chip?: ChipMarketplaceItem): void {
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: chip ? { keyword: chip.chipName } : {}
    });
  }

  clearCart(): void {
    this.cartService.clear();
    this.successMessage.set(null);
    this.errorMessage.set(null);
  }

  remove(entry: BuyerCartEntry): void {
    this.cartService.remove(entry.chip);
  }

  toggleSelected(entry: BuyerCartEntry, selected: boolean): void {
    this.cartService.setSelected(entry.chip, selected);
  }

  setQuantity(entry: BuyerCartEntry, quantity: number): void {
    this.cartService.setQuantity(entry.chip, quantity);
  }

  minimumOrderQuantity(chip: ChipMarketplaceItem): number {
    return Math.max(500, Number(chip.moq || 500));
  }

  productImageUrl(chip: ChipMarketplaceItem): string {
    if (chip.imageUrl) {
      return chip.imageUrl;
    }
    const type = (chip.chipType || '').toLowerCase();
    if (type.includes('rf') || type.includes('sensor') || type.includes('power') || type.includes('soc')) {
      return '/assets/chips/Designer2.png';
    }
    return '/assets/chips/Designer1.png';
  }

  checkout(): void {
    const selected = this.selectedItems();
    const address = this.checkoutAddress().trim();
    const paymentMethod = this.paymentMethod().trim();

    if (!selected.length) {
      this.errorMessage.set('Select at least one cart item before checkout.');
      return;
    }
    if (!address) {
      this.errorMessage.set('Please enter a delivery address.');
      return;
    }
    if (!paymentMethod) {
      this.errorMessage.set('Please choose a payment method.');
      return;
    }

    this.placingOrder.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    forkJoin(
      selected.map((entry) =>
        this.buyerService.createOrder({
          inventoryId: entry.chip.inventoryId || entry.chip.chipId,
          quantity: Math.max(this.minimumOrderQuantity(entry.chip), Number(entry.quantity || 1)),
          shippingAddress: address
        })
      )
    ).subscribe({
      next: (orders) => {
        selected.forEach((entry) => this.cartService.remove(entry.chip));
        this.successMessage.set(`${orders.length} order${orders.length === 1 ? '' : 's'} placed successfully.`);
        this.placingOrder.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err?.error?.message || err.message || 'Failed to place cart order.');
        this.placingOrder.set(false);
      }
    });
  }
}


