import { Component, OnDestroy, effect, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { formatRoleLabelForUser } from '../../../core/auth/role-routing.util';
import { NotificationCenterService } from '../../../core/services/notification-center.service';

@Component({
  selector: 'app-topbar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './topbar.component.html',
  styleUrls: ['./topbar.component.scss']
})
export class TopbarComponent implements OnDestroy {
  private authService = inject(AuthService);
  private router = inject(Router);
  readonly notificationCenter = inject(NotificationCenterService);
  private readonly notificationRefreshId = window.setInterval(() => this.notificationCenter.refresh(), 15000);

  currentUser = this.authService.currentUser;

  constructor() {
    effect(() => {
      this.currentUser()?.userId;
      this.notificationCenter.refresh();
    });
  }

  ngOnDestroy(): void {
    window.clearInterval(this.notificationRefreshId);
  }
  
  getGreeting(): string {
    const hours = new Date().getHours();
    if (hours < 12) return 'Good Morning';
    if (hours < 17) return 'Good Afternoon';
    return 'Good Evening';
  }

  getWorkspaceLabel(): string {
    const user = this.currentUser();
    return `${formatRoleLabelForUser(user)} Workspace`;
  }

  getCurrentSection(): string {
    const path = this.router.url.split('?')[0];
    const segments = path.split('/').filter(Boolean);
    const lastSegment = segments[segments.length - 1] || 'dashboard';

    return lastSegment
      .split('-')
      .map(part => part.charAt(0).toUpperCase() + part.slice(1))
      .join(' ');
  }

  refreshNotifications(): void {
    this.notificationCenter.refresh();
  }
}
