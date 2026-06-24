import { Injectable, computed, inject, signal } from '@angular/core';
import { catchError, of } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { normalizeRole } from '../auth/role-routing.util';
import { PaginatedResponse } from '../models';
import { ApiService } from './api.service';

interface NotificationSummaryItem {
  notificationId: string;
  isRead: boolean;
}

@Injectable({ providedIn: 'root' })
export class NotificationCenterService {
  private readonly api = inject(ApiService);
  private readonly authService = inject(AuthService);

  readonly unreadCount = signal(0);
  readonly loading = signal(false);
  readonly lastLoadedAt = signal<Date | null>(null);

  readonly notificationRoute = computed(() => {
    const role = normalizeRole(this.authService.currentUser()?.role);

    switch (role) {
      case 'BUYER':
        return '/buyer/notifications';
      case 'MANUFACTURER':
        return '/manufacturer/notifications';
      case 'DISTRIBUTOR':
        return '/distributor/notifications';
      default:
        return null;
    }
  });

  readonly hasNotificationScreen = computed(() => !!this.notificationRoute());

  refresh(): void {
    if (!this.authService.currentUser() || !this.hasNotificationScreen()) {
      this.unreadCount.set(0);
      return;
    }

    this.loading.set(true);
    this.api.get<PaginatedResponse<NotificationSummaryItem>>('/notifications/paged', {
      page: 0,
      size: 50,
      sort: 'createdAt,desc'
    }).pipe(
      catchError(() => of(null))
    ).subscribe((response) => {
      this.unreadCount.set((response?.content ?? []).filter((item) => !item.isRead).length);
      this.lastLoadedAt.set(new Date());
      this.loading.set(false);
    });
  }
}
