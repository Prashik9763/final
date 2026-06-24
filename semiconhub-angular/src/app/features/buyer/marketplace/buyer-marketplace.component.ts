import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { ChipMarketplaceItem } from '../buyer.models';
import { BuyerCartService } from '../buyer-cart.service';

interface ManufacturerSummary {
  companyId: string;
  name: string;
  components: number;
  initials: string;
}

@Component({
  selector: 'app-buyer-marketplace',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './buyer-marketplace.component.html',
  styleUrls: ['./buyer-marketplace.component.scss']
})
export class BuyerMarketplaceComponent {
  private buyerService = inject(BuyerService);
  readonly cartService = inject(BuyerCartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  categories = ['All', 'MCU', 'AI Chips', 'Power ICs', 'FPGA', 'Embedded'];
  sortOptions = [
    { label: 'Name A-Z', sortBy: 'chipName', direction: 'asc' as const },
    { label: 'Price Low-High', sortBy: 'price', direction: 'asc' as const },
    { label: 'Price High-Low', sortBy: 'price', direction: 'desc' as const },
    { label: 'Stock High-Low', sortBy: 'stockQuantity', direction: 'desc' as const }
  ];

  chips = signal<ChipMarketplaceItem[]>([]);
  private allMarketplaceItems = signal<ChipMarketplaceItem[]>([]);
  totalElements = signal(0);
  page = signal(0);
  size = signal(8);
  sortBy = signal('chipName');
  direction = signal<'asc' | 'desc'>('asc');
  keyword = signal('');
  activeCategory = signal('All');
  filterPanelOpen = signal(false);
  loading = signal(false);
  error = signal<string | null>(null);
  selectedProduct = signal<ChipMarketplaceItem | null>(null);
  checkoutQuantity = signal(1);
  checkoutShippingAddress = signal('');
  checkoutPaymentMethod = signal('CARD');
  placingOrder = signal(false);
  orderMessage = signal<string | null>(null);
  orderError = signal<string | null>(null);
  comparedIds = signal<string[]>([]);
  confirmedComparedIds = signal<string[]>([]);
  compareModalOpen = signal(false);
  compareKeyword = signal('');
  compareLimitMessage = signal<string | null>(null);
  compareView = signal<'select' | 'results'>('select');

  totalPages = computed(() => Math.max(1, Math.ceil(this.totalElements() / this.size())));
  orderTotalPrice = computed(() => {
    const chip = this.selectedProduct();
    const quantity = Math.max(1, Number(this.checkoutQuantity() || 1));
    return chip ? Number(chip.price || 0) * quantity : 0;
  });
  selectedSortLabel = computed(() =>
    this.sortOptions.find((item) => item.sortBy === this.sortBy() && item.direction === this.direction())?.label || this.sortOptions[0].label
  );
  selectedComparedProducts = computed(() => this.allMarketplaceItems().filter((chip) => this.comparedIds().includes(this.listingId(chip))));
  comparedProducts = computed(() => this.allMarketplaceItems().filter((chip) => this.confirmedComparedIds().includes(this.listingId(chip))));
  compareSearchResults = computed(() => {
    const keyword = this.compareKeyword().trim().toLowerCase();
    const source = this.allMarketplaceItems();
    if (!keyword) {
      return source;
    }
    return source.filter((chip) =>
      `${chip.chipName} ${chip.manufacturerCompanyName} ${chip.chipType} ${chip.warehouseLocation ?? ''}`.toLowerCase().includes(keyword)
    );
  });
  manufacturers = computed<ManufacturerSummary[]>(() => {
    const counts = new Map<string, ManufacturerSummary>();
    for (const chip of this.allMarketplaceItems()) {
      const id = chip.manufacturerCompanyId || chip.manufacturerCompanyName;
      const existing = counts.get(id);
      if (existing) {
        existing.components += Math.max(1, chip.stockQuantity || 1);
      } else {
        counts.set(id, {
          companyId: id,
          name: chip.manufacturerCompanyName || 'Semiconductor Supplier',
          components: Math.max(1, chip.stockQuantity || 1),
          initials: this.initials(chip.manufacturerCompanyName || 'SS')
        });
      }
    }
    return Array.from(counts.values()).slice(0, 6);
  });

  constructor() {
    this.route.queryParamMap.subscribe((params) => {
      const incomingKeyword = params.get('keyword') ?? '';
      if (incomingKeyword !== this.keyword()) {
        this.keyword.set(incomingKeyword);
        this.page.set(0);
      }
      this.loadMarketplace();
    });
  }

  loadMarketplace() {
    this.loading.set(true);
    this.error.set(null);

    this.buyerService.getMarketplace({
      page: this.page(),
      size: this.size(),
      sortBy: this.sortBy(),
      direction: this.direction(),
      keyword: this.keyword().trim(),
      chipType: this.backendCategory(this.activeCategory())
    }).subscribe({
      next: (response) => {
        const items = this.filterAndSortMarketplace(response.content ?? []);
        const start = this.page() * this.size();
        this.allMarketplaceItems.set(items);
        this.chips.set(items.slice(start, start + this.size()));
        this.totalElements.set(items.length);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err?.error?.message || err.message || 'Failed to load marketplace chips.');
        this.loading.set(false);
      }
    });
  }

  search() {
    this.page.set(0);
    this.router.navigate(['/buyer/marketplace'], {
      queryParams: this.keyword().trim() ? { keyword: this.keyword().trim() } : {}
    });
  }

  clearFilters() {
    this.keyword.set('');
    this.activeCategory.set('All');
    this.sortBy.set('chipName');
    this.direction.set('asc');
    this.page.set(0);
    this.filterPanelOpen.set(false);
    this.router.navigate(['/buyer/marketplace']);
  }

  toggleFilterPanel() {
    this.filterPanelOpen.update((value) => !value);
  }

  closeFilterPanel() {
    this.filterPanelOpen.set(false);
  }

  selectCategory(category: string) {
    this.activeCategory.set(category);
    this.page.set(0);
    this.loadMarketplace();
  }

  changeSort(value: string) {
    const option = this.sortOptions.find((item) => item.label === value);
    if (!option) {
      return;
    }
    this.sortBy.set(option.sortBy);
    this.direction.set(option.direction);
    this.page.set(0);
    this.loadMarketplace();
  }

  nextPage() {
    if (this.page() + 1 >= this.totalPages()) {
      return;
    }
    this.page.update((value) => value + 1);
    this.loadMarketplace();
  }

  previousPage() {
    if (this.page() === 0) {
      return;
    }
    this.page.update((value) => value - 1);
    this.loadMarketplace();
  }

  viewProduct(chip: ChipMarketplaceItem) {
    this.selectedProduct.set(chip);
    this.checkoutQuantity.set(this.minimumOrderQuantity(chip));
    this.checkoutShippingAddress.set('');
    this.checkoutPaymentMethod.set('CARD');
    this.orderMessage.set(null);
    this.orderError.set(null);
  }

  closeProduct() {
    this.selectedProduct.set(null);
    this.checkoutQuantity.set(1);
    this.checkoutShippingAddress.set('');
    this.checkoutPaymentMethod.set('CARD');
    this.orderMessage.set(null);
    this.orderError.set(null);
  }

  buyProduct(chip: ChipMarketplaceItem) {
    this.selectedProduct.set(chip);
    this.checkoutQuantity.set(this.minimumOrderQuantity(chip));
    this.checkoutShippingAddress.set('');
    this.checkoutPaymentMethod.set('CARD');
    this.orderMessage.set(null);
    this.orderError.set(null);
  }

  placeOrder() {
    const chip = this.selectedProduct();
    if (!chip) {
      return;
    }

    const quantity = Math.max(this.minimumOrderQuantity(chip), Number(this.checkoutQuantity() || 1));
    const shippingAddress = this.checkoutShippingAddress().trim();
    if (!shippingAddress) {
      this.orderError.set('Please enter a delivery address.');
      return;
    }
    if (!this.checkoutPaymentMethod().trim()) {
      this.orderError.set('Please choose a payment method.');
      return;
    }
    if (quantity > Number(chip.stockQuantity || 0)) {
      this.orderError.set('Requested quantity exceeds available stock.');
      return;
    }

    this.placingOrder.set(true);
    this.orderError.set(null);
    this.orderMessage.set(null);

    this.buyerService.createOrder({
      inventoryId: chip.inventoryId || chip.chipId,
      quantity,
      shippingAddress
    }).subscribe({
      next: (order) => {
        this.orderMessage.set(`Order ${order.orderNumber} placed successfully.`);
        this.placingOrder.set(false);
        this.cartService.remove(chip);
      },
      error: (err) => {
        this.orderError.set(err?.error?.message || err.message || 'Failed to place order.');
        this.placingOrder.set(false);
      }
    });
  }

  openRfq(chip: ChipMarketplaceItem) {
    this.selectedProduct.set(null);
    this.router.navigate(['/buyer/rfqs/create'], {
      queryParams: {
        chipName: chip.chipName,
        manufacturerCompanyId: chip.supplierType === 'MANUFACTURER' ? chip.manufacturerCompanyId || '' : '',
        distributorCompanyId: chip.supplierType === 'DISTRIBUTOR' ? chip.supplierCompanyId || chip.manufacturerCompanyId || '' : '',
        leadTime: chip.leadTime || '',
        budget: chip.price || '',
        technicalRequirements: chip.chipType || chip.chipName || ''
      }
    });
  }

  toggleCompare(chip: ChipMarketplaceItem) {
    const ids = this.comparedIds();
    const id = this.listingId(chip);
    if (ids.includes(id)) {
      this.comparedIds.set(ids.filter((item) => item !== id));
      this.compareLimitMessage.set(null);
      return;
    }
    if (ids.length >= 3) {
      this.compareLimitMessage.set('You can compare up to 3 chips only. Remove one chip to select another.');
      return;
    }
    this.comparedIds.set([...ids, id]);
    this.compareLimitMessage.set(null);
  }

  compareChips() {
    this.compareKeyword.set('');
    this.compareLimitMessage.set(null);
    this.compareView.set('select');
    this.compareModalOpen.set(true);
  }

  closeCompareModal() {
    this.compareModalOpen.set(false);
    this.compareView.set('select');
    this.compareLimitMessage.set(null);
  }

  removeComparedChip(chip: ChipMarketplaceItem) {
    const id = this.listingId(chip);
    this.comparedIds.set(this.comparedIds().filter((item) => item !== id));
    if (this.comparedIds().length < 3) {
      this.compareLimitMessage.set(null);
    }
  }

  generateComparison() {
    if (this.comparedIds().length < 2) {
      this.compareLimitMessage.set('Select at least 2 chips to compare.');
      return;
    }
    this.confirmedComparedIds.set([...this.comparedIds()]);
    this.compareView.set('results');
    this.compareLimitMessage.set(null);
  }

  backToCompareSelection() {
    this.compareView.set('select');
  }

  isCompared(chip: ChipMarketplaceItem): boolean {
    return this.comparedIds().includes(this.listingId(chip));
  }

  canSelectMoreForComparison(chip: ChipMarketplaceItem): boolean {
    return this.isCompared(chip) || this.comparedIds().length < 3;
  }

  statusLabel(chip: ChipMarketplaceItem): string {
    if (chip.status) {
      if (chip.status === 'OUT_OF_STOCK') {
        return 'Coming Soon';
      }
      return chip.status.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());
    }
    if (chip.stockQuantity <= 0) {
      return 'Coming Soon';
    }
    if (chip.stockQuantity < this.minimumOrderQuantity(chip)) {
      return 'Limited';
    }
    return 'Available';
  }

  statusClass(chip: ChipMarketplaceItem): string {
    const label = this.statusLabel(chip).toLowerCase();
    if (label.includes('coming soon') || label.includes('pre')) {
      return 'preorder';
    }
    return label.replace(/\s+/g, '-');
  }

  productDescription(chip: ChipMarketplaceItem): string {
    return `${chip.chipType || 'Semiconductor'} component in ${chip.packageType || 'standard'} package, ${chip.technologyNode || 'production'} node, ${chip.voltage || 'multi-voltage'} operation.`;
  }

  productImageClass(chip: ChipMarketplaceItem): string {
    const type = (chip.chipType || '').toLowerCase();
    if (type.includes('micro') || type.includes('mcu')) return 'mcu';
    if (type.includes('sensor') || type.includes('rf')) return 'rf';
    if (type.includes('asic') || type.includes('ai')) return 'ai';
    if (type.includes('soc') || type.includes('power')) return 'power';
    if (type.includes('fpga')) return 'fpga';
    return 'embedded';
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

  listingId(chip: ChipMarketplaceItem): string {
    return chip.inventoryId || chip.chipId;
  }

  addToCart(chip: ChipMarketplaceItem): void {
    this.cartService.add(chip, this.minimumOrderQuantity(chip));
  }

  isInCart(chip: ChipMarketplaceItem): boolean {
    return this.cartService.has(chip);
  }

  minimumOrderQuantity(chip: ChipMarketplaceItem): number {
    return Math.max(500, Number(chip.moq || 500));
  }

  private backendCategory(category: string): string {
    if (category === 'All') {
      return '';
    }
    const mapping: Record<string, string> = {
      'MCU': 'MCU',
      'AI Chips': 'AI',
      'Power ICs': 'POWER',
      'FPGA': 'FPGA',
      'Embedded': 'EMBEDDED'
    };
    return mapping[category] || category;
  }

  private filterAndSortMarketplace(items: ChipMarketplaceItem[]): ChipMarketplaceItem[] {
    const keyword = this.keyword().trim().toLowerCase();
    const category = this.backendCategory(this.activeCategory()).toLowerCase();
    const filtered = items.filter((chip) => {
      const haystack = [
        chip.chipName,
        chip.manufacturerCompanyName,
        chip.supplierCompanyName,
        chip.chipType,
        chip.warehouseLocation,
        chip.status,
        this.statusLabel(chip)
      ]
        .filter(Boolean)
        .join(' ')
        .replace(/_/g, ' ')
        .toLowerCase();
      const matchesKeyword = !keyword || haystack.includes(keyword);
      const matchesCategory = !category || haystack.includes(category.replace(/_/g, ' ').toLowerCase()) || haystack.includes(category);
      return matchesKeyword && matchesCategory;
    });

    return [...filtered].sort((a, b) => {
      const direction = this.direction() === 'asc' ? 1 : -1;
      if (this.sortBy() === 'price') {
        return (Number(a.price || 0) - Number(b.price || 0)) * direction;
      }
      if (this.sortBy() === 'stockQuantity') {
        return (Number(a.stockQuantity || 0) - Number(b.stockQuantity || 0)) * direction;
      }
      return String(a.chipName || '').localeCompare(String(b.chipName || '')) * direction;
    });
  }

  private initials(name: string): string {
    return name
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join('');
  }
}
