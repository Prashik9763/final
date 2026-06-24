import { CommonModule } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { BuyerWishlistService } from '../buyer-wishlist.service';
import { ChipMarketplaceItem } from '../buyer.models';

@Component({
  selector: 'app-buyer-wishlist',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './buyer-wishlist.component.html',
  styleUrls: ['./buyer-wishlist.component.scss']
})
export class BuyerWishlistComponent {
  readonly wishlistService = inject(BuyerWishlistService);
  private router = inject(Router);

  items = computed(() => this.wishlistService.items());

  trackItem(_: number, chip: ChipMarketplaceItem): string {
    return chip.inventoryId || chip.chipId;
  }

  remove(chip: ChipMarketplaceItem): void {
    this.wishlistService.remove(chip);
  }

  openMarketplace(chip?: ChipMarketplaceItem): void {
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: chip ? { keyword: chip.chipName } : {}
    });
  }

  openRfq(chip: ChipMarketplaceItem): void {
    this.router.navigate(['/buyer/rfqs/create'], {
      queryParams: {
        chipName: chip.chipName,
        manufacturerCompanyId: chip.manufacturerCompanyId || '',
        distributorCompanyId: chip.supplierCompanyId || '',
        leadTime: chip.leadTime || '',
        budget: chip.price || '',
        technicalRequirements: chip.chipType || chip.chipName || ''
      }
    });
  }

  buyChip(chip: ChipMarketplaceItem): void {
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: { keyword: chip.chipName }
    });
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
}
