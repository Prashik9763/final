import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-unauthorized',
  standalone: true,
  imports: [RouterLink],
  template: `
    <div class="unauthorized-container">
      <span class="material-icons error-icon">gpp_bad</span>
      <h1>403 - Access Denied</h1>
      <p>You do not have the required permissions to view this workspace. Please contact your organization administrator.</p>
      <a routerLink="/" class="back-link">Return to Home</a>
    </div>
  `,
  styles: [`
    .unauthorized-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      min-height: 100vh;
      text-align: center;
      padding: 24px;
      background-color: #f8fafc;
      color: #0f172a;
    }
    .error-icon {
      font-size: 72px;
      color: #dc2626;
      margin-bottom: 24px;
    }
    h1 {
      font-size: 2.2rem;
      font-weight: 800;
      margin-bottom: 12px;
    }
    p {
      max-width: 480px;
      font-size: 1.1rem;
      color: #64748b;
      line-height: 1.6;
      margin-bottom: 30px;
    }
    .back-link {
      background: #2563eb;
      color: white;
      padding: 12px 24px;
      border-radius: 12px;
      font-weight: 700;
      transition: all 0.25s ease;
      text-decoration: none;
      box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
    }
    .back-link:hover {
      background: #1d4ed8;
      transform: translateY(-2px);
    }
  `]
})
export class UnauthorizedComponent {}
