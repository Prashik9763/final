import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class NotificationPreferencesService {
  private readonly api = inject(ApiService);

  getCurrent(): Observable<Record<string, unknown>> {
    return this.api.get<Record<string, unknown>>('/users/me/notification-preferences');
  }

  saveCurrent(preferences: Record<string, unknown>): Observable<Record<string, unknown>> {
    return this.api.put<Record<string, unknown>>('/users/me/notification-preferences', preferences).pipe(
      map((response) => response ?? {})
    );
  }
}
