import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterOutlet } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerCartService } from '../../../features/buyer/buyer-cart.service';
import { BuyerCartEntry } from '../../../features/buyer/buyer-cart.service';
import { ChipMarketplaceItem } from '../../../features/buyer/buyer.models';

@Component({
  selector: 'app-marketplace-layout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterOutlet],
  templateUrl: './marketplace-layout.component.html',
  styleUrls: ['./marketplace-layout.component.scss']
})
export class MarketplaceLayoutComponent {
  private authService = inject(AuthService);
  readonly cartService = inject(BuyerCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  searchTerm = signal('');
  cartOpen = signal(false);

  constructor() {
    this.route.queryParamMap.subscribe((params) => {
      this.searchTerm.set(params.get('keyword') ?? '');
    });
  }

  searchMarketplace() {
    const keyword = this.searchTerm().trim();
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: keyword ? { keyword } : {}
    });
  }

  openDashboard() {
    this.router.navigate(['/buyer/dashboard']);
  }

  openCart() {
    this.cartOpen.update((value) => !value);
  }

  closeCart() {
    this.cartOpen.set(false);
  }

  openCartPage() {
    this.closeCart();
    this.router.navigate(['/buyer/cart']);
  }

  goMarketplace(chip?: ChipMarketplaceItem) {
    this.closeCart();
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: chip ? { keyword: chip.chipName } : {}
    });
  }

  removeCartItem(entry: BuyerCartEntry) {
    this.cartService.remove(entry.chip);
  }

  toggleSelected(entry: BuyerCartEntry, selected: boolean) {
    this.cartService.setSelected(entry.chip, selected);
  }

  updateQuantity(entry: BuyerCartEntry, quantity: number) {
    this.cartService.setQuantity(entry.chip, quantity);
  }

  logout() {
    this.authService.logout().subscribe({
      complete: () => this.router.navigate(['/auth/login'])
    });
  }

  trackCartItem(_: number, entry: BuyerCartEntry): string {
    return entry.chip.inventoryId || entry.chip.chipId;
  }
}

