import { Injectable, computed, effect, signal } from '@angular/core';
import { AuthService } from '../../core/auth/auth.service';
import { ChipMarketplaceItem } from './buyer.models';

export interface BuyerCartEntry {
  chip: ChipMarketplaceItem;
  quantity: number;
  selected: boolean;
}

const CART_STORAGE_PREFIX = 'semiconhub.buyer.cart';

@Injectable({
  providedIn: 'root'
})
export class BuyerCartService {
  private readonly cart = signal<BuyerCartEntry[]>([]);

  readonly items = computed(() => this.cart());
  readonly count = computed(() => this.cart().length);
  readonly selectedItems = computed(() => this.cart().filter((item) => item.selected));
  readonly selectedCount = computed(() => this.selectedItems().length);
  readonly selectedUnits = computed(() =>
    this.selectedItems().reduce((total, item) => total + Math.max(1, Number(item.quantity || 1)), 0)
  );
  readonly grandTotal = computed(() =>
    this.selectedItems().reduce(
      (total, item) => total + Number(item.chip.price || 0) * Math.max(1, Number(item.quantity || 1)),
      0
    )
  );

  constructor(private authService: AuthService) {
    effect(() => {
      const userId = this.currentUserKey();
      this.cart.set(this.loadCart(userId));
    });
  }

  add(item: ChipMarketplaceItem, quantity = 1): void {
    const userId = this.currentUserKey();
    const id = this.itemKey(item);
    const current = this.loadCart(userId);
    const nextQuantity = Math.max(1, Number(quantity || 1));
    const existing = current.find((entry) => this.itemKey(entry.chip) === id);
    const next = existing
      ? current.map((entry) =>
          this.itemKey(entry.chip) === id
            ? { ...entry, quantity: Math.max(1, entry.quantity + nextQuantity), selected: true }
            : entry
        )
      : [{ chip: item, quantity: nextQuantity, selected: true }, ...current];
    this.persist(userId, next);
    this.cart.set(next);
  }

  setQuantity(item: ChipMarketplaceItem, quantity: number): void {
    const userId = this.currentUserKey();
    const id = this.itemKey(item);
    const nextQuantity = Math.max(1, Number(quantity || 1));
    const next = this.cart()
      .map((entry) => (this.itemKey(entry.chip) === id ? { ...entry, quantity: nextQuantity } : entry))
      .filter((entry) => entry.quantity > 0);
    this.persist(userId, next);
    this.cart.set(next);
  }

  setSelected(item: ChipMarketplaceItem, selected: boolean): void {
    const userId = this.currentUserKey();
    const id = this.itemKey(item);
    const next = this.cart().map((entry) => (this.itemKey(entry.chip) === id ? { ...entry, selected } : entry));
    this.persist(userId, next);
    this.cart.set(next);
  }

  has(item: ChipMarketplaceItem): boolean {
    const id = this.itemKey(item);
    return this.cart().some((entry) => this.itemKey(entry.chip) === id);
  }

  remove(item: ChipMarketplaceItem): void {
    const userId = this.currentUserKey();
    const id = this.itemKey(item);
    const next = this.cart().filter((entry) => this.itemKey(entry.chip) !== id);
    this.persist(userId, next);
    this.cart.set(next);
  }

  clear(): void {
    const userId = this.currentUserKey();
    this.persist(userId, []);
    this.cart.set([]);
  }

  private currentUserKey(): string {
    return this.authService.currentUser()?.userId || 'guest';
  }

  private storageKey(userId: string): string {
    return `${CART_STORAGE_PREFIX}:${userId}`;
  }

  private loadCart(userId: string): BuyerCartEntry[] {
    if (typeof localStorage === 'undefined') {
      return [];
    }
    try {
      const raw = localStorage.getItem(this.storageKey(userId));
      if (!raw) {
        return [];
      }
      const parsed = JSON.parse(raw) as BuyerCartEntry[];
      if (!Array.isArray(parsed)) {
        return [];
      }
      return parsed
        .filter((entry) => !!entry?.chip)
        .map((entry) => ({
          chip: entry.chip,
          quantity: Math.max(1, Number(entry.quantity || 1)),
          selected: entry.selected !== false
        }));
    } catch {
      return [];
    }
  }

  private persist(userId: string, items: BuyerCartEntry[]): void {
    if (typeof localStorage === 'undefined') {
      return;
    }
    localStorage.setItem(this.storageKey(userId), JSON.stringify(items));
  }

  private itemKey(item: ChipMarketplaceItem): string {
    return item.inventoryId || item.chipId;
  }
}
