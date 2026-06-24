import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { BuyerService } from '../buyer.service';
import { BuyerNotification } from '../buyer.models';

type NotificationFilter = 'ALL' | 'ORDERS' | 'SHIPMENTS' | 'SYSTEM' | 'UNREAD';

interface NotificationFlowItem {
  notificationId: string;
  title: string;
  description: string;
  notificationType: string;
  isRead: boolean;
  createdAt: string;
  icon: string;
  tone: string;
  stageLabel: string;
}

interface NotificationThread {
  key: string;
  kind: 'order' | 'shipment' | 'system' | 'general';
  title: string;
  subtitle: string;
  badge: string;
  unreadCount: number;
  latestAt: string;
  icon: string;
  tone: string;
  read: boolean;
  orderNumber?: string;
  notifications: NotificationFlowItem[];
}

@Component({
  selector: 'app-buyer-notifications',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './buyer-notifications.component.html',
  styleUrls: ['./buyer-notifications.component.scss']
})
export class BuyerNotificationsComponent {
  private readonly buyerService = inject(BuyerService);

  notifications = signal<BuyerNotification[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  filter = signal<NotificationFilter>('ALL');
  searchTerm = signal('');
  expandedThreadKey = signal<string | null>(null);

  newAlerts = computed(() => this.notifications().filter((item) => !item.isRead).length);
  orderThreadCount = computed(() => this.groupedNotifications().filter((thread) => thread.kind === 'order').length);
  pendingReviews = computed(() => this.notifications().filter((item) => this.textOf(item).includes('review') || this.textOf(item).includes('approval')).length);
  contractRenewals = computed(() => this.notifications().filter((item) => this.textOf(item).includes('contract') || this.textOf(item).includes('renewal')).length);
  groupedNotifications = computed(() => this.groupNotifications(this.notifications(), this.filter()));

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.buyerService.getNotifications(0, 50).subscribe({
      next: (response) => {
        this.notifications.set(response.content ?? []);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load notifications.');
        this.loading.set(false);
      }
    });
  }

  markAsRead(id: string) {
    this.buyerService.markNotificationAsRead(id).subscribe({
      next: () => {
        this.notifications.update((items) => items.map((item) => (item.notificationId === id ? { ...item, isRead: true } : item)));
      },
      error: (err) => this.error.set(err.message)
    });
  }

  toggleThread(thread: NotificationThread) {
    const isOpen = this.expandedThreadKey() === thread.key;
    this.expandedThreadKey.set(isOpen ? null : thread.key);

    const unread = thread.notifications.filter((item) => !item.isRead);
    unread.forEach((item) => this.markAsRead(item.notificationId));
  }

  isThreadExpanded(thread: NotificationThread): boolean {
    return this.expandedThreadKey() === thread.key;
  }

  setFilter(filter: NotificationFilter) {
    this.filter.set(filter);
    this.expandedThreadKey.set(null);
  }

  setSearch(searchTerm: string) {
    this.searchTerm.set(searchTerm);
    this.expandedThreadKey.set(null);
  }

  private textOf(notification: BuyerNotification): string {
    return `${notification.title} ${notification.description} ${notification.notificationType}`.toLowerCase();
  }

  private groupNotifications(items: BuyerNotification[], filter: NotificationFilter): NotificationThread[] {
    const filtered = items.filter((item) => this.matchesFilter(item, filter) && this.matchesSearch(item));
    const sorted = [...filtered].sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
    const map = new Map<string, NotificationThread>();

    for (const notification of sorted) {
      const kind = this.notificationKind(notification);
      const orderNumber = this.extractOrderNumber(notification);
      const key = kind === 'order' && orderNumber ? `order:${orderNumber}` : `notification:${notification.notificationId}`;
      const stageLabel = this.stageLabel(notification);
      const icon = this.notificationIcon(notification);
      const tone = this.notificationTone(notification);

      const existing = map.get(key);
      const flowItem: NotificationFlowItem = {
        notificationId: notification.notificationId,
        title: notification.title,
        description: notification.description,
        notificationType: notification.notificationType,
        isRead: notification.isRead,
        createdAt: notification.createdAt,
        icon,
        tone,
        stageLabel
      };

      if (existing) {
        existing.notifications.push(flowItem);
        existing.unreadCount += notification.isRead ? 0 : 1;
        existing.read = existing.read && notification.isRead;
        existing.latestAt = notification.createdAt;
        continue;
      }

      map.set(key, {
        key,
        kind,
        title: kind === 'order' && orderNumber ? `Order ${orderNumber}` : notification.title,
        subtitle: kind === 'order'
          ? this.orderSubtitle(notification)
          : notification.description || notification.notificationType || 'Notification update',
        badge: this.categoryLabel(notification),
        unreadCount: notification.isRead ? 0 : 1,
        latestAt: notification.createdAt,
        icon,
        tone,
        read: !!notification.isRead,
        orderNumber: kind === 'order' ? orderNumber ?? undefined : undefined,
        notifications: [flowItem]
      });
    }

    return Array.from(map.values())
      .map((thread) => ({
        ...thread,
        notifications: [...thread.notifications].sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime())
      }))
      .sort((a, b) => new Date(b.latestAt).getTime() - new Date(a.latestAt).getTime());
  }

  private matchesFilter(notification: BuyerNotification, filter: NotificationFilter) {
    if (filter === 'UNREAD') {
      return !notification.isRead;
    }
    if (filter === 'ORDERS') {
      return this.notificationKind(notification) === 'order';
    }
    if (filter === 'SHIPMENTS') {
      return this.notificationKind(notification) === 'shipment';
    }
    if (filter === 'SYSTEM') {
      return this.notificationKind(notification) === 'system';
    }
    return true;
  }

  private matchesSearch(notification: BuyerNotification): boolean {
    const term = this.searchTerm().trim().toLowerCase();
    if (!term) {
      return true;
    }

    return this.textOf(notification).includes(term) || (this.extractOrderNumber(notification)?.toLowerCase().includes(term) ?? false);
  }

  private notificationKind(notification: BuyerNotification): 'order' | 'shipment' | 'system' | 'general' {
    const text = this.textOf(notification);
    if (text.includes('order') || this.extractOrderNumber(notification)) return 'order';
    if (text.includes('shipment') || text.includes('delivered') || text.includes('out for delivery') || text.includes('dispatched')) return 'shipment';
    if (text.includes('system') || text.includes('account') || text.includes('profile')) return 'system';
    return 'general';
  }

  private notificationIcon(notification: BuyerNotification): string {
    const kind = this.notificationKind(notification);
    if (kind === 'order') return 'shopping_bag';
    if (kind === 'shipment') return 'local_shipping';
    if (kind === 'system') return 'settings';
    return 'notifications';
  }

  private notificationTone(notification: BuyerNotification): string {
    const kind = this.notificationKind(notification);
    if (kind === 'order') return 'tone-order';
    if (kind === 'shipment') return 'tone-shipment';
    if (kind === 'system') return 'tone-system';
    return 'tone-unread';
  }

  private categoryLabel(notification: BuyerNotification) {
    const kind = this.notificationKind(notification);
    if (kind === 'order') return 'Order Updates';
    if (kind === 'shipment') return 'Shipment Alerts';
    if (kind === 'system') return 'System Events';
    return notification.isRead ? 'Read' : 'Unread';
  }

  private extractOrderNumber(notification: BuyerNotification): string | null {
    const text = `${notification.title} ${notification.description}`;
    const match = text.match(/\bORD-[A-Z0-9]+\b/i);
    return match?.[0]?.toUpperCase() ?? null;
  }

  private stageLabel(notification: BuyerNotification): string {
    const text = `${notification.title} ${notification.description}`.toLowerCase();
    if (text.includes('confirmed') || text.includes('submitted')) return 'Placed';
    if (text.includes('processing')) return 'Processing';
    if (text.includes('packed')) return 'Packed';
    if (text.includes('dispatched')) return 'Dispatched';
    if (text.includes('out for delivery')) return 'Out for delivery';
    if (text.includes('delivered')) return 'Delivered';
    return notification.notificationType || 'Update';
  }

  private orderSubtitle(notification: BuyerNotification): string {
    const orderNumber = this.extractOrderNumber(notification);
    const stage = this.stageLabel(notification);
    const title = notification.title || 'Order update';
    if (orderNumber) {
      return `${orderNumber} • ${stage.toUpperCase()} • ${title}`;
    }
    return `${stage.toUpperCase()} • ${title}`;
  }
}
