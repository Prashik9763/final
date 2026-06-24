import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { DistributorNotification } from '../distributor.models';
import { DistributorService } from '../distributor.service';

type NotificationTab = 'all' | 'orders' | 'shipments' | 'system' | 'unread';

@Component({
  selector: 'app-distributor-notifications',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './distributor-notifications.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-notifications.component.scss']
})
export class DistributorNotificationsComponent {
  private readonly distributorService = inject(DistributorService);

  notifications = this.distributorService.notifications;
  activeTab = signal<NotificationTab>('all');
  searchTerm = signal('');

  filteredNotifications = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();

    return this.notifications().filter((notification) => {
      const matchesTerm = !term
        || `${notification.title} ${notification.description} ${notification.type}`.toLowerCase().includes(term);

      return matchesTerm && this.matchesTab(notification, this.activeTab());
    });
  });

  setTab(tab: NotificationTab) {
    this.activeTab.set(tab);
  }

  setSearch(term: string) {
    this.searchTerm.set(term);
  }

  openNotification(notification: DistributorNotification) {
    if (notification.isRead) {
      return;
    }

    this.notifications.update((items) =>
      items.map((item) => (item.id === notification.id ? { ...item, isRead: true } : item))
    );

    this.distributorService.markNotificationAsRead(notification.id).subscribe({
      error: () => this.distributorService.loadNotifications()
    });
  }

  categoryLabel(notification: DistributorNotification) {
    if (this.isShipmentNotification(notification)) return 'Shipment Alerts';
    if (this.isOrderNotification(notification)) return 'Order Updates';
    if (this.isSystemNotification(notification)) return 'System Events';
    return 'Unread Alerts';
  }

  categoryIcon(notification: DistributorNotification) {
    if (this.isShipmentNotification(notification)) return 'local_shipping';
    if (this.isOrderNotification(notification)) return 'shopping_bag';
    if (this.isSystemNotification(notification)) return 'settings';
    return 'notifications';
  }

  categoryTone(notification: DistributorNotification) {
    if (this.isShipmentNotification(notification)) return 'tone-shipment';
    if (this.isOrderNotification(notification)) return 'tone-order';
    if (this.isSystemNotification(notification)) return 'tone-system';
    return 'tone-unread';
  }

  statusLabel(notification: DistributorNotification) {
    return notification.isRead ? 'Read' : 'New';
  }

  relativeTime(notification: DistributorNotification) {
    if (!notification.time) {
      return 'Just now';
    }

    const parsed = new Date(notification.time);
    if (Number.isNaN(parsed.getTime())) {
      return notification.time;
    }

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

  private matchesTab(notification: DistributorNotification, tab: NotificationTab) {
    switch (tab) {
      case 'orders':
        return this.isOrderNotification(notification);
      case 'shipments':
        return this.isShipmentNotification(notification);
      case 'system':
        return this.isSystemNotification(notification);
      case 'unread':
        return !notification.isRead;
      default:
        return true;
    }
  }

  private isOrderNotification(notification: DistributorNotification) {
    const type = this.normalizedType(notification);
    return type.includes('ORDER') || type.includes('RFQ') || type.includes('FULFILL');
  }

  private isShipmentNotification(notification: DistributorNotification) {
    const type = this.normalizedType(notification);
    return type.includes('SHIP') || type.includes('DELIVER') || type.includes('LOGISTICS');
  }

  private isSystemNotification(notification: DistributorNotification) {
    const type = this.normalizedType(notification);
    return type.includes('SYSTEM') || type.includes('PROFILE') || type.includes('ACCOUNT');
  }

  private normalizedType(notification: DistributorNotification) {
    return (notification.type || `${notification.title} ${notification.description}`).toUpperCase();
  }
}
