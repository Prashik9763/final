import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { NotificationCenterService } from './notification-center.service';
import { environment } from '../../../environments/environment';

export interface RealtimeEvent {
  eventType: string;
  userId?: string;
  title?: string;
  description?: string;
  messageText?: string;
  senderId?: string;
  senderName?: string;
  receiverId?: string;
  relatedEntityType?: string;
  relatedEntityId?: string;
  notificationId?: string;
  messageId?: string;
  documentId?: string;
  documentName?: string;
  fileUrl?: string;
  createdAt?: string;
}

@Injectable({ providedIn: 'root' })
export class RealtimeWebSocketService {
  private readonly authService = inject(AuthService);
  private readonly notificationCenter = inject(NotificationCenterService);
  private socket: WebSocket | null = null;
  private readonly eventsSubject = new BehaviorSubject<RealtimeEvent | null>(null);

  readonly events$: Observable<RealtimeEvent | null> = this.eventsSubject.asObservable();

  connect(): void {
    const token = this.authService.accessToken() || localStorage.getItem('accessToken');
    if (!token || this.socket?.readyState === WebSocket.OPEN || this.socket?.readyState === WebSocket.CONNECTING) {
      return;
    }

    const wsUrl = this.buildWebSocketUrl(token);
    this.socket = new WebSocket(wsUrl);
    this.socket.onmessage = (event) => {
      try {
        const payload = JSON.parse(event.data) as RealtimeEvent;
        this.eventsSubject.next(payload);
        if (payload.eventType === 'notification') {
          this.notificationCenter.refresh();
        }
      } catch {
        // Ignore malformed frames and keep the socket alive.
      }
    };

    this.socket.onclose = () => {
      this.socket = null;
    };

    this.socket.onerror = () => {
      this.socket?.close();
      this.socket = null;
    };
  }

  disconnect(): void {
    if (this.socket) {
      this.socket.close();
      this.socket = null;
    }
  }

  get eventsStream(): Observable<RealtimeEvent | null> {
    return this.events$;
  }

  private buildWebSocketUrl(token: string): string {
    const apiUrl = environment.apiUrl;
    const wsBase = apiUrl.replace(/^http/i, 'ws').replace(/\/api\/v1\/?$/, '');
    return `${wsBase}/ws/realtime?token=${encodeURIComponent(token)}`;
  }
}
