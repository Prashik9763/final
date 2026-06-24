import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { NotificationPreferencesService } from '../../../core/services/notification-preferences.service';
import { NotificationCenterService } from '../../../core/services/notification-center.service';
import { ManufacturerNotification } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

type NotificationFilter = 'ALL' | 'UNREAD' | 'READ' | 'SUBSCRIBED';

interface NotificationGroup {
  label: string;
  items: ManufacturerNotification[];
}

@Component({
  selector: 'app-manufacturer-admin-notifications',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './manufacturer-admin-notifications.component.html',
  styleUrls: ['./manufacturer-admin-notifications.component.scss']
})
export class ManufacturerAdminNotificationsComponent implements OnDestroy {
  private readonly manufacturerService = inject(ManufacturerService);
  private readonly notificationCenter = inject(NotificationCenterService);
  private readonly notificationPreferencesService = inject(NotificationPreferencesService);
  private readonly refreshId = window.setInterval(() => this.load(false), 15000);

  notifications = signal<ManufacturerNotification[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  filter = signal<NotificationFilter>('ALL');
  preferences = signal<Record<string, unknown>>({});

  filteredNotifications = computed(() => this.notifications().filter((item) => {
    if (this.filter() === 'UNREAD') {
      return !item.isRead;
    }
    if (this.filter() === 'READ') {
      return item.isRead;
    }
    if (this.filter() === 'SUBSCRIBED') {
      return this.isSubscribedNotification(item.notificationType);
    }
    return true;
  }));

  groupedNotifications = computed<NotificationGroup[]>(() => {
    const grouped = new Map<string, ManufacturerNotification[]>();

    for (const item of this.filteredNotifications()) {
      const label = this.groupLabel(item.createdAt);
      const list = grouped.get(label) ?? [];
      list.push(item);
      grouped.set(label, list);
    }

    return Array.from(grouped.entries()).map(([label, items]) => ({ label, items }));
  });

  totalCount = computed(() => this.notifications().length);
  unreadCount = computed(() => this.notifications().filter((item) => !item.isRead).length);
  readCount = computed(() => this.notifications().filter((item) => item.isRead).length);
  subscribedCount = computed(() => this.notifications().filter((item) => this.isSubscribedNotification(item.notificationType)).length);
  latestNotification = computed(() => this.notifications()[0] ?? null);
  activeSubscriptions = computed(() => this.buildSubscriptionLabels());

  constructor() {
    this.load();
    this.loadPreferences();
  }

  ngOnDestroy(): void {
    window.clearInterval(this.refreshId);
  }

  load(showLoading = true) {
    if (showLoading) {
      this.loading.set(true);
    }
    this.error.set(null);
    this.manufacturerService.getAllNotifications().subscribe({
      next: (response) => {
        const items = [...(response ?? [])].sort((a, b) => {
          const right = new Date(b.createdAt || '').getTime();
          const left = new Date(a.createdAt || '').getTime();
          return right - left;
        });
        this.notifications.set(items);
        this.loading.set(false);
        this.notificationCenter.refresh();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load notifications.');
        this.loading.set(false);
      }
    });
  }

  markAsRead(notificationId: string) {
    this.manufacturerService.markNotificationAsRead(notificationId).subscribe({
      next: () => {
        this.load();
        this.notificationCenter.refresh();
      },
      error: (err) => this.error.set(err.message || 'Failed to mark notification as read.')
    });
  }

  notificationTone(type: string): string {
    const normalized = (type || '').toUpperCase();
    if (normalized.includes('CONTRACT') || normalized.includes('APPROVAL')) {
      return 'tone-blue';
    }
    if (normalized.includes('PRODUCTION') || normalized.includes('BATCH')) {
      return 'tone-green';
    }
    if (normalized.includes('RFQ') || normalized.includes('QUOT')) {
      return 'tone-orange';
    }
    return 'tone-slate';
  }

  notificationIcon(type: string): string {
    const normalized = (type || '').toUpperCase();
    if (normalized.includes('CONTRACT')) return 'assignment';
    if (normalized.includes('PRODUCTION') || normalized.includes('BATCH')) return 'precision_manufacturing';
    if (normalized.includes('RFQ') || normalized.includes('QUOT')) return 'request_quote';
    return 'notifications';
  }

  setFilter(value: NotificationFilter) {
    this.filter.set(value);
  }

  trackByNotification(_: number, item: ManufacturerNotification): string {
    return item.notificationId;
  }

  trackByGroup(_: number, group: NotificationGroup): string {
    return group.label;
  }

  private loadPreferences(): void {
    this.notificationPreferencesService.getCurrent().subscribe({
      next: (preferences) => this.preferences.set(preferences ?? {}),
      error: () => this.preferences.set({})
    });
  }

  private readPreference(key: string, fallback: boolean): boolean {
    const value = this.preferences()[key];
    if (typeof value === 'boolean') {
      return value;
    }
    if (typeof value === 'string') {
      return value.toLowerCase() === 'true';
    }
    return fallback;
  }

  private isSubscribedNotification(type: string): boolean {
    const normalized = (type || '').toUpperCase();

    if (normalized.includes('QC')) {
      return this.readPreference('qcAlerts', true);
    }
    if (normalized.includes('PRODUCTION') || normalized.includes('BATCH')) {
      return this.readPreference('productionUpdates', true);
    }
    if (normalized.includes('RFQ') || normalized.includes('QUOT')) {
      return this.readPreference('rfqNotifications', false);
    }
    if (normalized.includes('CONTRACT') || normalized.includes('APPROVAL')) {
      return this.readPreference('emailNotifications', true);
    }

    return this.readPreference('emailNotifications', true);
  }

  private buildSubscriptionLabels(): string[] {
    const labels = [
      { label: 'Email notifications', enabled: this.readPreference('emailNotifications', true) },
      { label: 'QC alerts', enabled: this.readPreference('qcAlerts', true) },
      { label: 'Production updates', enabled: this.readPreference('productionUpdates', true) },
      { label: 'RFQ notifications', enabled: this.readPreference('rfqNotifications', false) }
    ];

    return labels.filter((item) => item.enabled).map((item) => item.label);
  }

  private groupLabel(createdAt: string): string {
    const timestamp = new Date(createdAt || '');
    if (Number.isNaN(timestamp.getTime())) {
      return 'Earlier';
    }

    const now = new Date();
    const startOfToday = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    const startOfItem = new Date(timestamp.getFullYear(), timestamp.getMonth(), timestamp.getDate());
    const diffDays = Math.round((startOfToday.getTime() - startOfItem.getTime()) / 86400000);

    if (diffDays === 0) {
      return 'Today';
    }
    if (diffDays === 1) {
      return 'Yesterday';
    }
    return timestamp.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
  }
}
