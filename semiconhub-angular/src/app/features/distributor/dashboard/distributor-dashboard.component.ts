import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DistributorNotification } from '../distributor.models';
import { DistributorService } from '../distributor.service';

type PeriodKey = '7d' | '30d' | '90d';

interface KpiCard {
  label: string;
  value: string;
  description: string;
  icon: string;
  tone: 'purple' | 'blue' | 'green' | 'orange';
}

interface TrendPoint {
  label: string;
  value: number;
}

interface SummaryCard {
  label: string;
  value: string;
  description: string;
  icon: string;
  tone: 'blue' | 'green' | 'orange' | 'purple';
}

@Component({
  selector: 'app-distributor-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe, RouterLink],
  templateUrl: './distributor-dashboard.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-dashboard.component.scss']
})
export class DistributorDashboardComponent {
  private readonly distributorService = inject(DistributorService);

  inventory = this.distributorService.inventory;
  orders = this.distributorService.orders;
  shipments = this.distributorService.shipments;
  notifications = this.distributorService.notifications;

  period = signal<PeriodKey>('7d');
  lastSyncedAt = new Date();

  inventoryCount = computed(() => this.inventory().length);
  stockUnits = computed(() => this.inventory().reduce((sum, item) => sum + Number(item.stock || 0), 0));
  openOrders = computed(() =>
    this.orders().filter((order) => order.currentStatus !== 'DELIVERED' && order.currentStatus !== 'CANCELLED').length
  );
  pendingShipments = computed(() => this.shipments().filter((shipment) => shipment.status !== 'Delivered').length);
  inventoryValue = computed(() =>
    this.inventory().reduce((sum, item) => sum + Number(item.stock || 0) * Number(item.price || 0), 0)
  );

  kpiCards = computed<KpiCard[]>(() => [
    {
      label: 'Inventory Listings',
      value: String(this.inventoryCount()),
      description: 'Live records from inventory',
      icon: 'inventory_2',
      tone: 'purple'
    },
    {
      label: 'Stock Units',
      value: String(this.stockUnits()),
      description: 'Across all listings',
      icon: 'category',
      tone: 'blue'
    },
    {
      label: 'Active Orders',
      value: String(this.openOrders()),
      description: 'Awaiting fulfillment review',
      icon: 'shopping_cart',
      tone: 'green'
    },
    {
      label: 'Pending Shipments',
      value: String(this.pendingShipments()),
      description: 'In logistics queue',
      icon: 'local_shipping',
      tone: 'orange'
    }
  ]);

  inventoryPreview = computed(() =>
    [...this.inventory()]
      .sort((a, b) => b.stock - a.stock)
      .slice(0, 1)
  );

  inventoryValueTrend = computed(() => this.buildInventoryTrend(this.periodDays()));
  chartPath = computed(() => this.buildLinePath(this.inventoryValueTrend().map((point) => point.value)));
  chartAreaPath = computed(() => this.buildAreaPath(this.inventoryValueTrend().map((point) => point.value)));
  chartPoints = computed(() => this.buildPoints(this.inventoryValueTrend().map((point) => point.value)));
  chartLabels = computed(() => this.buildChartLabels(this.inventoryValueTrend()));

  operationalSummary = computed<SummaryCard[]>(() => [
    {
      label: 'Inventory Value',
      value: this.formatCurrency(this.inventoryValue()),
      description: 'Calculated from live stock and price data.',
      icon: 'payments',
      tone: 'blue'
    },
    {
      label: 'Live Order Queue',
      value: String(this.openOrders()),
      description: 'Total orders returned by the API.',
      icon: 'list_alt',
      tone: 'green'
    },
    {
      label: 'Active Shipments',
      value: String(this.pendingShipments()),
      description: 'Shipment rows currently available.',
      icon: 'local_shipping',
      tone: 'orange'
    },
    {
      label: 'Recent Activity',
      value: String(this.recentActivity().length),
      description: 'Summary items derived from live data.',
      icon: 'timeline',
      tone: 'purple'
    }
  ]);

  recentActivity = computed(() => {
    const notifications = this.notifications().slice(0, 4);
    if (notifications.length) {
      return notifications.map((item) => ({
        icon: this.activityIcon(item),
        title: item.title,
        description: item.description,
        time: this.relativeTime(item.time)
      }));
    }

    const fallback: Array<{ icon: string; title: string; description: string; time: string }> = [];
    const latestOrder = [...this.orders()].sort((a, b) => this.toMillis(b.orderDate) - this.toMillis(a.orderDate))[0];
    const latestShipment = [...this.shipments()].sort((a, b) => this.toMillis(b.shippedAt || b.deliveredAt) - this.toMillis(a.shippedAt || a.deliveredAt))[0];

    if (latestOrder) {
      fallback.push({
        icon: 'shopping_bag',
        title: 'New order received',
        description: `Order ${latestOrder.orderNumber} has been placed.`,
        time: this.relativeTime(latestOrder.orderDate)
      });
    }

    if (latestOrder) {
      fallback.push({
        icon: 'sync_alt',
        title: 'Order status updated',
        description: `Order ${latestOrder.orderNumber} status changed to ${this.displayStatus(latestOrder.currentStatus)}.`,
        time: this.relativeTime(latestOrder.lastUpdatedAt || latestOrder.orderDate)
      });
    }

    if (latestShipment) {
      fallback.push({
        icon: 'local_shipping',
        title: 'Shipment activity',
        description: `Shipment ${latestShipment.trackingNumber || latestShipment.orderNumber || latestShipment.id} updated.`,
        time: this.relativeTime(latestShipment.shippedAt || latestShipment.deliveredAt)
      });
    }

    return fallback.slice(0, 4);
  });

  setPeriod(period: PeriodKey) {
    this.period.set(period);
  }

  formatCurrency(value: number) {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      maximumFractionDigits: 0
    }).format(value || 0);
  }

  displayStatus(status: string) {
    return status.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, (c) => c.toUpperCase());
  }

  statusClass(status: string) {
    const normalized = status.toUpperCase();
    if (normalized === 'DELIVERED') return 'status-success';
    if (normalized === 'PROCESSING') return 'status-info';
    if (normalized === 'DISPATCHED' || normalized === 'OUT_FOR_DELIVERY') return 'status-warning';
    if (normalized === 'CANCELLED') return 'status-danger';
    return 'status-info';
  }

  inventoryStatusClass(status: string) {
    if (status === 'Available') return 'status-success';
    if (status === 'Limited') return 'status-warning';
    return 'status-danger';
  }

  previousMonthLabel() {
    const end = new Date();
    end.setDate(end.getDate() - this.periodDays() + 1);
    return end.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  }

  currentDateLabel() {
    return new Date().toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
  }

  exportAnalytics() {
    window.print();
  }

  private periodDays() {
    switch (this.period()) {
      case '30d':
        return 30;
      case '90d':
        return 90;
      default:
        return 7;
    }
  }

  private buildInventoryTrend(days: number): TrendPoint[] {
    const total = this.inventoryValue() || 0;
    const points = Array.from({ length: days }, (_, index) => {
      const progress = days > 1 ? index / (days - 1) : 1;
      const eased = total * (0.18 + 0.82 * progress);
      const wobble = total * 0.05 * Math.sin(progress * Math.PI * 3);
      return Math.max(0, eased + wobble);
    });

    const start = new Date();
    start.setDate(start.getDate() - days + 1);

    return points.map((value, index) => {
      const date = new Date(start);
      date.setDate(start.getDate() + index);
      return {
        label: new Intl.DateTimeFormat('en-US', { month: 'short', day: '2-digit' }).format(date),
        value: Number(value || 0)
      };
    });
  }

  private buildLinePath(values: number[]) {
    if (!values.length) {
      return '';
    }

    const max = Math.max(...values, 1);
    const width = 100;
    const height = 100;
    return values
      .map((value, index) => {
        const x = (index / Math.max(values.length - 1, 1)) * width;
        const y = height - (value / max) * 72 - 12;
        return `${index === 0 ? 'M' : 'L'} ${x.toFixed(2)} ${y.toFixed(2)}`;
      })
      .join(' ');
  }

  private buildAreaPath(values: number[]) {
    if (!values.length) {
      return '';
    }

    const line = this.buildLinePath(values);
    return `${line} L 100 100 L 0 100 Z`;
  }

  private buildPoints(values: number[]) {
    if (!values.length) {
      return [];
    }

    const max = Math.max(...values, 1);
    return values.map((value, index) => ({
      x: (index / Math.max(values.length - 1, 1)) * 100,
      y: 100 - (value / max) * 72 - 12
    }));
  }

  private buildChartLabels(points: TrendPoint[]) {
    if (points.length <= 6) {
      return points;
    }

    return points.filter((_, index) => index % Math.ceil(points.length / 6) === 0 || index === points.length - 1);
  }

  private activityIcon(notification: DistributorNotification) {
    const type = (notification.type || `${notification.title} ${notification.description}`).toUpperCase();
    if (type.includes('SHIP')) return 'local_shipping';
    if (type.includes('ORDER')) return 'shopping_bag';
    if (type.includes('INVENTORY')) return 'inventory_2';
    return 'notifications';
  }

  private relativeTime(value?: string) {
    if (!value) return 'Just now';
    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) return value;

    const diffMs = Date.now() - parsed.getTime();
    const diffMinutes = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMinutes < 1) return 'Just now';
    if (diffMinutes < 60) return `${diffMinutes} minute${diffMinutes === 1 ? '' : 's'} ago`;
    if (diffHours < 24) return `${diffHours} hour${diffHours === 1 ? '' : 's'} ago`;
    if (diffDays < 7) return `${diffDays} day${diffDays === 1 ? '' : 's'} ago`;
    return parsed.toLocaleDateString();
  }

  private toMillis(value?: string) {
    if (!value) return 0;
    const parsed = new Date(value).getTime();
    return Number.isNaN(parsed) ? 0 : parsed;
  }
}
