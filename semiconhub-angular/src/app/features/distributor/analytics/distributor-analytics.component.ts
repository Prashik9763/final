import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { DistributorService } from '../distributor.service';

type PeriodKey = '7d' | '30d' | '90d';

interface KpiCard {
  label: string;
  value: string;
  icon: string;
  tone: 'purple' | 'blue' | 'green' | 'orange';
  trendSign: 'up' | 'down';
  trendText: string;
}

interface TrendPoint {
  label: string;
  value: number;
}

@Component({
  selector: 'app-distributor-analytics',
  standalone: true,
  imports: [CommonModule, CurrencyPipe, DatePipe],
  templateUrl: './distributor-analytics.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-analytics.component.scss']
})
export class DistributorAnalyticsComponent {
  private readonly distributorService = inject(DistributorService);

  inventory = this.distributorService.inventory;
  orders = this.distributorService.orders;
  shipments = this.distributorService.shipments;

  period = signal<PeriodKey>('30d');

  periodDays = computed(() => {
    switch (this.period()) {
      case '7d':
        return 7;
      case '90d':
        return 90;
      default:
        return 30;
    }
  });

  currentWindow = computed(() => this.buildWindow(this.periodDays(), 0));
  previousWindow = computed(() => this.buildWindow(this.periodDays(), this.periodDays()));

  currentOrders = computed(() => this.orders().filter((order) => this.isWithin(order.orderDate, this.currentWindow())));
  previousOrders = computed(() => this.orders().filter((order) => this.isWithin(order.orderDate, this.previousWindow())));

  currentRevenue = computed(() => this.sumRevenue(this.currentOrders()));
  previousRevenue = computed(() => this.sumRevenue(this.previousOrders()));

  currentDelivered = computed(() => this.currentOrders().filter((order) => order.currentStatus === 'DELIVERED').length);
  previousDelivered = computed(() => this.previousOrders().filter((order) => order.currentStatus === 'DELIVERED').length);

  currentActiveShipments = computed(() =>
    this.shipments().filter((shipment) =>
      this.isWithin(shipment.shippedAt || shipment.deliveredAt || '', this.currentWindow()) &&
      shipment.status !== 'Delivered'
    ).length
  );
  previousActiveShipments = computed(() =>
    this.shipments().filter((shipment) =>
      this.isWithin(shipment.shippedAt || shipment.deliveredAt || '', this.previousWindow()) &&
      shipment.status !== 'Delivered'
    ).length
  );

  currentSuccessRate = computed(() => this.rate(this.currentDelivered(), this.currentOrders().length));
  previousSuccessRate = computed(() => this.rate(this.previousDelivered(), this.previousOrders().length));

  revenueTrend = computed(() => this.buildRevenueTrend(this.currentWindow()));
  smoothedRevenueTrend = computed(() => this.smoothSeries(this.revenueTrend().map((point) => point.value)));
  revenuePath = computed(() => this.buildLinePath(this.smoothedRevenueTrend()));
  revenueAreaPath = computed(() => this.buildAreaPath(this.smoothedRevenueTrend()));
  chartPoints = computed(() => this.buildChartPoints(this.smoothedRevenueTrend()));
  chartLabels = computed(() => this.buildChartLabels(this.revenueTrend()));

  orderStatusDistribution = computed(() => {
    const orders = this.currentOrders();
    const total = orders.length || 1;
    const delivered = orders.filter((order) => order.currentStatus === 'DELIVERED').length;
    const processing = orders.filter((order) => order.currentStatus === 'PROCESSING').length;
    const dispatched = orders.filter((order) => order.currentStatus === 'DISPATCHED').length;
    const outForDelivery = orders.filter((order) => order.currentStatus === 'OUT_FOR_DELIVERY').length;
    const cancelled = orders.filter((order) => order.currentStatus === 'CANCELLED').length;

    return [
      { label: 'Delivered', value: delivered, color: '#3cc17d' },
      { label: 'Processing', value: processing, color: '#3b82f6' },
      { label: 'Dispatched', value: dispatched, color: '#8b5cf6' },
      { label: 'Out for Delivery', value: outForDelivery, color: '#f59e0b' },
      { label: 'Cancelled', value: cancelled, color: '#f87171' }
    ]
      .map((item) => ({
        ...item,
        percent: Math.round((item.value / total) * 100)
      }))
      .filter((item) => item.value > 0 || total === 0);
  });

  statusRing = computed(() => {
    let offset = 0;

    return this.orderStatusDistribution().map((item) => {
      const stroke = item.percent;
      const segment = {
        ...item,
        dash: `${stroke} 100`,
        offset
      };
      offset -= stroke;
      return segment;
    });
  });

  topProducts = computed(() =>
    [...this.inventory()]
      .sort((a, b) => b.stock - a.stock)
      .slice(0, 5)
      .map((item) => ({
        name: item.chipName,
        orders: Math.max(1, Math.round(item.stock / 10)),
        revenue: item.stock * Number(item.price || 0)
      }))
  );

  recentOrders = computed(() => [...this.currentOrders()].sort((a, b) => this.toMillis(b.orderDate) - this.toMillis(a.orderDate)).slice(0, 5));

  shipmentPerformance = computed(() => {
    const orders = this.currentOrders();
    const total = orders.length || 1;

    const processing = orders.filter((order) => order.currentStatus === 'PROCESSING').length;
    const packed = orders.filter((order) => order.currentStatus === 'PACKED').length;
    const dispatched = orders.filter((order) => order.currentStatus === 'DISPATCHED').length;
    const outForDelivery = orders.filter((order) => order.currentStatus === 'OUT_FOR_DELIVERY').length;
    const delivered = orders.filter((order) => order.currentStatus === 'DELIVERED').length;

    return [
      { label: 'Processing', orders: processing, color: '#2563eb' },
      { label: 'Packed', orders: packed, color: '#f59e0b' },
      { label: 'Dispatched', orders: dispatched, color: '#8b5cf6' },
      { label: 'Out for Delivery', orders: outForDelivery, color: '#f97316' },
      { label: 'Delivered', orders: delivered, color: '#22c55e' }
    ].map((item) => ({
      ...item,
      percent: Math.max(5, Math.round((item.orders / total) * 100))
    }));
  });

  kpiCards = computed<KpiCard[]>(() => [
    {
      label: 'Total Revenue',
      value: this.formatCurrency(this.currentRevenue()),
      icon: 'payments',
      tone: 'purple',
      trendSign: this.trendSign(this.currentRevenue(), this.previousRevenue()),
      trendText: this.percentTrend(this.currentRevenue(), this.previousRevenue(), 'vs previous period')
    },
    {
      label: 'Total Orders',
      value: String(this.currentOrders().length),
      icon: 'shopping_bag',
      tone: 'blue',
      trendSign: this.trendSign(this.currentOrders().length, this.previousOrders().length),
      trendText: this.percentTrend(this.currentOrders().length, this.previousOrders().length, 'vs previous period')
    },
    {
      label: 'Active Shipments',
      value: String(this.currentActiveShipments()),
      icon: 'local_shipping',
      tone: 'green',
      trendSign: this.trendSign(this.currentActiveShipments(), this.previousActiveShipments()),
      trendText: this.percentTrend(this.currentActiveShipments(), this.previousActiveShipments(), 'vs previous period')
    },
    {
      label: 'Delivery Success Rate',
      value: `${this.currentSuccessRate()}%`,
      icon: 'verified',
      tone: 'orange',
      trendSign: this.trendSign(this.currentSuccessRate(), this.previousSuccessRate()),
      trendText: this.percentTrend(this.currentSuccessRate(), this.previousSuccessRate(), 'vs previous period')
    }
  ]);

  exportAnalytics() {
    window.print();
  }

  setPeriod(period: PeriodKey) {
    this.period.set(period);
  }

  displayStatus(status: string) {
    return status.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, (c) => c.toUpperCase());
  }

  customerLabel(order: { buyerCompanyName?: string }) {
    return order.buyerCompanyName || 'Customer';
  }

  statusClass(status: string) {
    const normalized = status.toUpperCase();
    if (normalized === 'DELIVERED') return 'status-success';
    if (normalized === 'PROCESSING') return 'status-info';
    if (normalized === 'DISPATCHED' || normalized === 'OUT_FOR_DELIVERY') return 'status-warning';
    if (normalized === 'CANCELLED') return 'status-danger';
    return 'status-info';
  }

  formatCurrency(value: number) {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      maximumFractionDigits: 0
    }).format(value || 0);
  }

  private percentTrend(current: number, previous: number, suffix: string) {
    if (!previous) {
      return `0.0% ${suffix}`;
    }

    const delta = ((current - previous) / previous) * 100;
    const rounded = Math.abs(delta).toFixed(1);
    return `${rounded}% ${suffix}`;
  }

  private trendSign(current: number, previous: number) {
    return current >= previous ? 'up' : 'down';
  }

  private buildWindow(days: number, offsetDays: number) {
    const end = new Date();
    end.setHours(23, 59, 59, 999);
    end.setDate(end.getDate() - offsetDays);

    const start = new Date(end);
    start.setDate(start.getDate() - (days - 1));
    start.setHours(0, 0, 0, 0);

    return { start, end };
  }

  private buildRevenueTrend(window: { start: Date; end: Date }): TrendPoint[] {
    const days = this.periodDays();
    const buckets = Array.from({ length: days }, (_, index) => {
      const date = new Date(window.start);
      date.setDate(window.start.getDate() + index);
      return {
        key: this.dayKey(date),
        label: new Intl.DateTimeFormat('en-US', { month: 'short', day: '2-digit' }).format(date),
        value: 0
      };
    });

    this.currentOrders().forEach((order) => {
      const key = this.dayKey(order.orderDate);
      const bucket = buckets.find((item) => item.key === key);
      if (bucket) {
        bucket.value += Number(order.totalAmount || 0);
      }
    });

    return buckets;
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
        const y = height - (value / max) * 78 - 10;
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

  private buildChartPoints(values: number[]) {
    if (!values.length) {
      return [];
    }

    const max = Math.max(...values, 1);
    return values.map((value, index) => ({
      x: (index / Math.max(values.length - 1, 1)) * 100,
      y: 100 - (value / max) * 78 - 10
    }));
  }

  private smoothSeries(values: number[]) {
    if (values.length <= 2) {
      return values;
    }

    return values.map((value, index) => {
      const prev = values[index - 1] ?? value;
      const next = values[index + 1] ?? value;
      return (prev + value + next) / 3;
    });
  }

  private buildChartLabels(points: TrendPoint[]) {
    if (points.length <= 6) {
      return points;
    }

    return points.filter((_, index) => index % 5 === 0 || index === points.length - 1);
  }

  private sumRevenue(orders: { totalAmount: number }[]) {
    return orders.reduce((sum, order) => sum + Number(order.totalAmount || 0), 0);
  }

  private rate(done: number, total: number) {
    if (!total) {
      return 0;
    }
    return Math.round((done / total) * 100);
  }

  private isWithin(dateValue: string | undefined, window: { start: Date; end: Date }) {
    const value = this.toMillis(dateValue);
    if (!value) {
      return false;
    }

    return value >= window.start.getTime() && value <= window.end.getTime();
  }

  private toMillis(dateValue?: string) {
    if (!dateValue) {
      return 0;
    }

    const value = new Date(dateValue).getTime();
    return Number.isNaN(value) ? 0 : value;
  }

  private dayKey(dateValue: string | Date) {
    const date = typeof dateValue === 'string' ? new Date(dateValue) : dateValue;
    date.setHours(0, 0, 0, 0);
    return date.toDateString();
  }
}
