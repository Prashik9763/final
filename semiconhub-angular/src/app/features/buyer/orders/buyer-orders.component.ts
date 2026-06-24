import { CommonModule, CurrencyPipe, DatePipe, TitleCasePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { BuyerService } from '../buyer.service';
import { BuyerOrder, BuyerOrderTracking } from '../buyer.models';

@Component({
  selector: 'app-buyer-orders',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe, TitleCasePipe],
  templateUrl: './buyer-orders.component.html',
  styleUrls: ['./buyer-orders.component.scss']
})
export class BuyerOrdersComponent {
  private buyerService = inject(BuyerService);
  private route = inject(ActivatedRoute);
  private refreshHandle: ReturnType<typeof setInterval> | null = null;

  orders = signal<BuyerOrder[]>([]);
  selectedOrder = signal<BuyerOrder | null>(null);
  tracking = signal<BuyerOrderTracking[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);

  constructor() {
    this.loadOrders();
    this.refreshHandle = setInterval(() => this.loadOrders(), 15000);
  }

  ngOnDestroy() {
    if (this.refreshHandle) {
      clearInterval(this.refreshHandle);
      this.refreshHandle = null;
    }
  }

  loadOrders() {
    this.loading.set(true);
    this.buyerService.getOrders({ page: 0, size: 50, sortBy: 'orderDate', direction: 'desc' }).subscribe({
      next: (response) => {
        const orders = response.content ?? [];
        this.orders.set(orders);
        this.loading.set(false);
        const requestedOrderId = this.selectedOrder()?.orderId || this.route.snapshot.queryParamMap.get('orderId');
        const selected = requestedOrderId ? orders.find((order) => order.orderId === requestedOrderId) : null;
        if (selected) {
          this.openOrder(selected);
        } else if (!this.selectedOrder() && orders.length) {
          this.openOrder(orders[0]);
        }
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load orders.');
        this.loading.set(false);
      }
    });
  }

  openOrder(order: BuyerOrder) {
    this.selectedOrder.set(order);
    this.buyerService.getOrderTracking(order.orderId).subscribe({
      next: (updates) => this.tracking.set(updates),
      error: () => this.tracking.set([])
    });
  }

  statusSteps(order: BuyerOrder): Array<{ key: string; label: string; complete: boolean }> {
    const sequence = [
      { key: 'ORDER_RECEIVED', label: 'Order Received' },
      { key: 'PROCESSING', label: 'Processing' },
      { key: 'PACKED', label: 'Packed' },
      { key: 'DISPATCHED', label: 'Dispatched' },
      { key: 'OUT_FOR_DELIVERY', label: 'Out for Delivery' },
      { key: 'DELIVERED', label: 'Delivered' }
    ];
    const currentIndex = sequence.findIndex((item) => item.key === order.currentStatus);
    return sequence.map((item, index) => ({ ...item, complete: currentIndex >= index }));
  }
}
