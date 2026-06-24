import { effect, inject, Injectable, signal } from '@angular/core';
import { tap } from 'rxjs';
import { PaginatedResponse } from '../../core/models';
import {
  DistributorAnalyticsReport,
  DistributorChipOption,
  DistributorInventoryItem,
  DistributorNotification,
  DistributorOrder,
  DistributorSettingsProfile,
  DistributorShipment
} from './distributor.models';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/auth/auth.service';

@Injectable({ providedIn: 'root' })
export class DistributorService {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  inventory = signal<DistributorInventoryItem[]>([]);
  shipments = signal<DistributorShipment[]>([]);
  orders = signal<DistributorOrder[]>([]);
  rfqs = this.orders;
  notifications = signal<DistributorNotification[]>([]);
  analyticsReports = signal<DistributorAnalyticsReport[]>([]);
  settings = signal<DistributorSettingsProfile | null>(null);

  constructor() {
    effect(() => {
      const user = this.auth.currentUser();
      const companyId = user?.companyId;
      const isDistributor = (user?.roleName || user?.role || '').toUpperCase() === 'DISTRIBUTOR';

      if (!companyId || !isDistributor) {
        this.inventory.set([]);
        this.shipments.set([]);
        this.orders.set([]);
        this.notifications.set([]);
        this.analyticsReports.set([]);
        this.settings.set(null);
        return;
      }

      this.inventory.set([]);
      this.shipments.set([]);
      this.orders.set([]);
      this.notifications.set([]);
      this.analyticsReports.set([]);
      this.settings.set(null);

      this.loadInventory();
      this.loadShipments();
      this.loadOrders();
      this.loadNotifications();
      this.loadAnalyticsReports();
      this.loadSettings();
    });
  }

  loadInventory() {
    this.getInventoryPage(0, 10).subscribe({
      next: (res) => {
        const items = (res.content ?? []).map((dto: any): DistributorInventoryItem => ({
          id: dto.inventoryId,
          chipId: dto.chipId || '',
          chipName: dto.chipName || '',
          distributorCompanyName: dto.distributorCompanyName || '',
          warehouseLocation: dto.warehouseLocation || '',
          stock: dto.quantity || 0,
          price: dto.unitPrice || 0,
          imageUrl: dto.imageUrl || '',
          status: dto.inventoryStatus === 'AVAILABLE'
            ? 'Available'
            : dto.inventoryStatus === 'OUT_OF_STOCK'
              ? 'Out of Stock'
              : 'Limited'
        }));
        this.inventory.set(items);
      },
      error: () => this.inventory.set([])
    });
  }

  getInventoryPage(page: number, size: number, sortBy = 'inventoryId', direction = 'desc') {
    return this.api.get<PaginatedResponse<any>>('/inventory/paged', { page, size, sortBy, direction });
  }

  getActiveChips() {
    return this.api.get<DistributorChipOption[]>('/chips/active');
  }

  createInventory(payload: any) {
    return this.api.post<any>('/inventory', payload);
  }

  updateInventory(inventoryId: string, payload: any) {
    return this.api.put<any>(`/inventory/${inventoryId}`, payload);
  }

  loadShipments() {
    this.api.get<any>('/shipments/paged').subscribe({
      next: (res) => {
        const items = (res.content ?? []).map((dto: any) => ({
          id: dto.shipmentId,
          orderId: dto.orderId || dto.rfqId,
          orderNumber: dto.orderNumber || dto.rfqId,
          trackingNumber: dto.trackingNumber || '',
          logisticsPartner: dto.logisticsPartner || '',
          status: dto.shipmentStatus === 'DELIVERED'
            ? 'Delivered'
            : dto.shipmentStatus === 'IN_TRANSIT'
              ? 'In Transit'
              : 'Processing',
          shippedAt: dto.shippedAt,
          deliveredAt: dto.deliveredAt
        }));
        this.shipments.set(items);
      },
      error: () => this.shipments.set([])
    });
  }

  loadOrders() {
    this.api.get<any>('/orders/paged').subscribe({
      next: (res) => {
        const items = (res.content ?? []).map((dto: any) => ({
          id: dto.orderId,
          orderNumber: dto.orderNumber || dto.orderId,
          buyerCompanyName: dto.buyerCompanyName || '',
          distributorCompanyName: dto.distributorCompanyName || '',
          chipName: dto.chipName || '',
          chipType: dto.chipType || '',
          quantity: Number(dto.quantity || 0),
          unitPrice: Number(dto.unitPrice || 0),
          totalAmount: Number(dto.totalAmount || 0),
          currentStatus: dto.currentStatus || 'ORDER_RECEIVED',
          trackingNumber: dto.trackingNumber || '',
          logisticsPartner: dto.logisticsPartner || '',
          trackingUrl: dto.trackingUrl || '',
          shippingNotes: dto.shippingNotes || '',
          orderDate: dto.orderDate || '',
          lastUpdatedAt: dto.lastUpdatedAt || '',
          deliveredAt: dto.deliveredAt || '',
          latestTrackingStatus: dto.latestTrackingStatus || '',
          latestTrackingLocation: dto.latestTrackingLocation || '',
          latestTrackingNotes: dto.latestTrackingNotes || '',
          latestTrackingAt: dto.latestTrackingAt || ''
        }));
        this.orders.set(items);
      },
      error: () => this.orders.set([])
    });
  }

  loadNotifications() {
    this.api.get<any>('/notifications/paged', { page: 0, size: 50, sort: 'createdAt,desc' }).subscribe({
      next: (res) => {
        const items = (res.content ?? []).map((dto: any) => this.mapNotification(dto));
        this.notifications.set(items);
      },
      error: () => this.notifications.set([])
    });
  }

  markNotificationAsRead(notificationId: string) {
    return this.api.put<any>(`/notifications/${notificationId}/read`, {}).pipe(
      tap((dto: any) => {
        const updated = this.mapNotification(dto);
        this.notifications.update((items) =>
          items.map((item) => (item.id === notificationId ? { ...item, ...updated } : item))
        );
      })
    );
  }

  markAllNotificationsAsRead() {
    const unread = this.notifications().filter((item) => !item.isRead);

    if (!unread.length) {
      return;
    }

    unread.forEach((item) => {
      this.markNotificationAsRead(item.id).subscribe({
        error: () => undefined
      });
    });
  }

  loadAnalyticsReports() {
    const user = this.auth.currentUser();
    if (!user?.companyId) {
      this.analyticsReports.set([]);
      return;
    }

    this.api.get<any>(`/analytics-reports/company/${user.companyId}`).subscribe({
      next: (reports) => {
        const items = (reports ?? []).map((dto: any) => ({
          analyticsId: dto.analyticsId,
          companyId: dto.companyId,
          companyName: dto.companyName || '',
          reportType: dto.reportType || '',
          metricValue: dto.metricValue || '',
          generatedAt: dto.generatedAt || ''
        }));
        this.analyticsReports.set(items);
      },
      error: () => this.analyticsReports.set([])
    });
  }

  loadSettings() {
    const user = this.auth.currentUser();
    if (user?.companyId) {
      this.api.get<any>(`/companies/${user.companyId}`).subscribe({
        next: (company) => {
          this.settings.set({
            organizationName: company.companyName || '',
            registrationId: company.gstNumber || '',
            businessEmail: company.email || '',
            region: company.country || ''
          });
        },
        error: () => this.settings.set(null)
      });
    }
  }

  addInventory(item: Partial<DistributorInventoryItem>) {
    const user = this.auth.currentUser();
    if (!user?.companyId) {
      return;
    }
    if (!item.chipId) {
      return;
    }

    const payload = {
      distributorCompanyId: user.companyId,
      chipId: item.chipId || '',
      warehouseLocation: item.warehouseLocation || '',
      quantity: item.stock ?? 0,
      unitPrice: item.price ?? 0,
      inventoryStatus:
        item.status === 'Out of Stock'
          ? 'OUT_OF_STOCK'
          : item.status === 'Limited'
            ? 'LIMITED'
            : 'AVAILABLE',
      imageUrl: item.imageUrl || ''
    };
    this.createInventory(payload).subscribe({
      next: () => this.loadInventory()
    });
  }

  deleteInventory(id: string) {
    return this.api.delete<any>(`/inventory/${id}`);
  }

  deleteShipment(id: string) {
    // Backend doesn't have delete shipment, so we just reload for now
    this.loadShipments();
  }

  updateOrderStatus(orderId: string, payload: {
    orderStatus: DistributorOrder['currentStatus'];
    trackingNumber?: string;
    logisticsPartner?: string;
    trackingLocation?: string;
    trackingUrl?: string;
    shippingNotes?: string;
  }) {
    return this.api.put<any>(`/orders/${orderId}/status`, payload).pipe(
      tap(() => {
        this.loadOrders();
        this.loadInventory();
      })
    );
  }

  updateSettings(profile: DistributorSettingsProfile) {
    const user = this.auth.currentUser();
    if (user?.companyId) {
      this.api.put<any>(`/companies/${user.companyId}`, {
        companyName: profile.organizationName,
        email: profile.businessEmail,
        country: profile.region
      }).subscribe({
        next: () => this.loadSettings()
      });
    }
  }

  private mapNotification(dto: any): DistributorNotification {
    const safeDto = dto ?? {};
    return {
      id: safeDto.notificationId || '',
      title: safeDto.title || '',
      description: safeDto.description || '',
      type: safeDto.notificationType || '',
      isRead: !!safeDto.isRead,
      time: safeDto.createdAt || ''
    };
  }
}
