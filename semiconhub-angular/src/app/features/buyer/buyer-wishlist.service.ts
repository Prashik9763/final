import { Injectable, computed, effect, signal } from '@angular/core';
import { ChipMarketplaceItem } from './buyer.models';
import { AuthService } from '../../core/auth/auth.service';

const WISHLIST_STORAGE_PREFIX = 'semiconhub.buyer.wishlist';

@Injectable({
  providedIn: 'root'
})
export class BuyerWishlistService {
  private readonly wishlist = signal<ChipMarketplaceItem[]>([]);
  readonly items = computed(() => this.wishlist());
  readonly count = computed(() => this.wishlist().length);

  constructor(private authService: AuthService) {
    effect(() => {
      const userId = this.currentUserKey();
      this.wishlist.set(this.loadWishlist(userId));
    });
  }

  toggle(item: ChipMarketplaceItem): void {
    const userId = this.currentUserKey();
    const id = this.itemKey(item);
    const current = this.loadWishlist(userId);
    const exists = current.some((chip) => this.itemKey(chip) === id);
    const next = exists
      ? current.filter((chip) => this.itemKey(chip) !== id)
      : [item, ...current];
    this.persist(userId, next);
    this.wishlist.set(next);
  }

  isSaved(item: ChipMarketplaceItem): boolean {
    const id = this.itemKey(item);
    return this.wishlist().some((chip) => this.itemKey(chip) === id);
  }

  remove(item: ChipMarketplaceItem): void {
    const userId = this.currentUserKey();
    const next = this.wishlist().filter((chip) => this.itemKey(chip) !== this.itemKey(item));
    this.persist(userId, next);
    this.wishlist.set(next);
  }

  private currentUserKey(): string {
    return this.authService.currentUser()?.userId || 'guest';
  }

  private storageKey(userId: string): string {
    return `${WISHLIST_STORAGE_PREFIX}:${userId}`;
  }

  private loadWishlist(userId: string): ChipMarketplaceItem[] {
    if (typeof localStorage === 'undefined') {
      return [];
    }
    try {
      const raw = localStorage.getItem(this.storageKey(userId));
      if (!raw) {
        return [];
      }
      const parsed = JSON.parse(raw) as ChipMarketplaceItem[];
      return Array.isArray(parsed) ? parsed : [];
    } catch {
      return [];
    }
  }

  private persist(userId: string, items: ChipMarketplaceItem[]): void {
    if (typeof localStorage === 'undefined') {
      return;
    }
    localStorage.setItem(this.storageKey(userId), JSON.stringify(items));
  }

  private itemKey(item: ChipMarketplaceItem): string {
    return item.inventoryId || item.chipId;
  }
}
