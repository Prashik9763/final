import { CommonModule, CurrencyPipe, DatePipe, NgClass } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { DistributorService } from '../distributor.service';
import { DistributorOrder } from '../distributor.models';

type OrderStatusDraft = {
  orderStatus: DistributorOrder['currentStatus'];
  trackingNumber: string;
  logisticsPartner: string;
  trackingLocation: string;
  trackingUrl: string;
  shippingNotes: string;
};

@Component({
  selector: 'app-distributor-orders',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe, NgClass],
  templateUrl: './distributor-orders.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-orders.component.scss']
})
export class DistributorOrdersComponent {
  private distributorService = inject(DistributorService);

  orders = this.distributorService.orders;
  selectedOrder = signal<DistributorOrder | null>(null);
  statusDraft = signal<OrderStatusDraft | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);
  searchTerm = signal('');
  activeTab = signal<'ALL' | DistributorOrder['currentStatus']>('ALL');
  pageIndex = signal(0);
  pageSize = signal(10);

  totalOrders = computed(() => this.orders().length);

  filteredOrders = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    return this.orders().filter((order) => {
      const matchesTab = this.activeTab() === 'ALL' || order.currentStatus === this.activeTab();
      const haystack = [
        order.orderNumber,
        order.chipName,
        order.chipType,
        order.buyerCompanyName,
        order.distributorCompanyName,
        order.trackingNumber,
        order.currentStatus
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      const matchesSearch = !term || haystack.includes(term);
      return matchesTab && matchesSearch;
    });
  });

  totalFilteredOrders = computed(() => this.filteredOrders().length);
  totalPages = computed(() => Math.max(1, Math.ceil(this.totalFilteredOrders() / this.pageSize())));
  pageNumbers = computed(() => Array.from({ length: this.totalPages() }, (_, index) => index));
  visibleFrom = computed(() => (this.totalFilteredOrders() === 0 ? 0 : this.pageIndex() * this.pageSize() + 1));
  visibleTo = computed(() => Math.min((this.pageIndex() + 1) * this.pageSize(), this.totalFilteredOrders()));
  pagedOrders = computed(() => {
    const start = this.pageIndex() * this.pageSize();
    return this.filteredOrders().slice(start, start + this.pageSize());
  });

  tabLabels = [
    { key: 'ALL', label: 'All Orders' },
    { key: 'PROCESSING', label: 'Processing' },
    { key: 'DISPATCHED', label: 'Dispatched' },
    { key: 'DELIVERED', label: 'Delivered' },
    { key: 'CANCELLED', label: 'Cancelled' }
  ] as const;

  statusOptions: DistributorOrder['currentStatus'][] = [
    'ORDER_RECEIVED',
    'PROCESSING',
    'PACKED',
    'DISPATCHED',
    'OUT_FOR_DELIVERY',
    'DELIVERED',
    'CANCELLED'
  ];

  statusFlow: Array<{ key: DistributorOrder['currentStatus']; label: string }> = [
    { key: 'ORDER_RECEIVED', label: 'Order Received' },
    { key: 'PROCESSING', label: 'Processing' },
    { key: 'PACKED', label: 'Packed' },
    { key: 'DISPATCHED', label: 'Dispatched' },
    { key: 'OUT_FOR_DELIVERY', label: 'Out for Delivery' },
    { key: 'DELIVERED', label: 'Delivered' }
  ];

  openStatusModal(order: DistributorOrder) {
    this.error.set(null);
    this.selectedOrder.set(order);
    this.statusDraft.set(this.createDraft(order));
  }

  closeStatusModal() {
    this.selectedOrder.set(null);
    this.statusDraft.set(null);
    this.loading.set(false);
  }

  setSearch(value: string) {
    this.searchTerm.set(value);
    this.pageIndex.set(0);
  }

  setTab(tab: 'ALL' | DistributorOrder['currentStatus']) {
    this.activeTab.set(tab);
    this.pageIndex.set(0);
  }

  nextPage() {
    if (this.pageIndex() + 1 >= this.totalPages()) {
      return;
    }
    this.pageIndex.update((value) => value + 1);
  }

  previousPage() {
    if (this.pageIndex() === 0) {
      return;
    }
    this.pageIndex.update((value) => value - 1);
  }

  updateStatus() {
    const order = this.selectedOrder();
    const draft = this.statusDraft();
    if (!order || !draft || this.loading()) {
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.distributorService.updateOrderStatus(order.id, {
      orderStatus: draft.orderStatus,
      trackingNumber: draft.trackingNumber,
      logisticsPartner: draft.logisticsPartner,
      trackingLocation: draft.trackingLocation,
      trackingUrl: draft.trackingUrl,
      shippingNotes: draft.shippingNotes
    }).subscribe({
      next: () => {
        this.closeStatusModal();
      },
      error: (err) => {
        this.error.set(err?.error?.message || err.message || 'Failed to update order.');
        this.loading.set(false);
      }
    });
  }

  statusClass(status: DistributorOrder['currentStatus']) {
    return `status-${this.statusTone(status)}`;
  }

  statusTone(status: DistributorOrder['currentStatus']) {
    if (status === 'DELIVERED') return 'success';
    if (status === 'CANCELLED') return 'danger';
    if (status === 'PROCESSING') return 'processing';
    if (status === 'PACKED') return 'packed';
    if (status === 'DISPATCHED') return 'dispatched';
    if (status === 'OUT_FOR_DELIVERY') return 'delivery';
    return 'received';
  }

  displayStatus(status: DistributorOrder['currentStatus']) {
    return status
      .replace(/_/g, ' ')
      .toLowerCase()
      .replace(/\b\w/g, (letter) => letter.toUpperCase());
  }

  orderChipInitials(order: DistributorOrder) {
    return (order.chipName || 'OR')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join('');
  }

  isModalOpen() {
    return this.selectedOrder() !== null;
  }

  stepClass(step: DistributorOrder['currentStatus'], currentStatus: DistributorOrder['currentStatus']) {
    const stepIndex = this.statusFlow.findIndex((item) => item.key === step);
    const currentIndex = this.statusFlow.findIndex((item) => item.key === currentStatus);
    if (stepIndex === currentIndex) {
      return 'active';
    }
    if (stepIndex < currentIndex) {
      return 'complete';
    }
    return 'upcoming';
  }

  setDraftField<K extends keyof OrderStatusDraft>(field: K, value: OrderStatusDraft[K]) {
    const draft = this.statusDraft();
    if (!draft) {
      return;
    }

    this.statusDraft.set({
      ...draft,
      [field]: value
    });
  }

  currentStepLabel(status: DistributorOrder['currentStatus']) {
    return this.statusFlow.find((item) => item.key === status)?.label || this.displayStatus(status);
  }

  private createDraft(order: DistributorOrder): OrderStatusDraft {
    const trackingNumber = order.trackingNumber || this.generateTrackingNumber(order.orderNumber);
    const trackingUrl = order.trackingUrl || this.generateTrackingUrl(trackingNumber);

    return {
      orderStatus: order.currentStatus,
      trackingNumber,
      logisticsPartner: order.logisticsPartner || this.defaultLogisticsPartner(order),
      trackingLocation: order.latestTrackingLocation || '',
      trackingUrl,
      shippingNotes: order.shippingNotes || order.latestTrackingNotes || `Auto-generated fulfillment for ${order.orderNumber}`
    };
  }

  private generateTrackingNumber(orderNumber: string) {
    const suffix = orderNumber.replace(/[^A-Za-z0-9]/g, '').slice(-6).toUpperCase() || '000000';
    return `TRK-${suffix}`;
  }

  private generateTrackingUrl(trackingNumber: string) {
    return trackingNumber ? `https://tracking.semiconhub.local/${trackingNumber}` : '';
  }

  private defaultLogisticsPartner(order: DistributorOrder) {
    return order.distributorCompanyName ? `${order.distributorCompanyName} Logistics` : 'Distributor Logistics';
  }
}
