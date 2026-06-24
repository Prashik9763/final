import { Component, effect, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { RealtimeWebSocketService } from './core/services/realtime-websocket.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class AppComponent {
  private readonly authService = inject(AuthService);
  private readonly realtimeWebSocketService = inject(RealtimeWebSocketService);
  title = 'semiconhub-angular';

  constructor() {
    effect(() => {
      if (this.authService.currentUser()) {
        this.realtimeWebSocketService.connect();
      } else {
        this.realtimeWebSocketService.disconnect();
      }
    });
  }
}
