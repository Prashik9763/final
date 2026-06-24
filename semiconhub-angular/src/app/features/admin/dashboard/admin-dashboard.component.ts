import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AdminService } from '../admin.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="admin-page">
      <div class="page-header">
        <div>
          <h1 class="page-title">Admin Console</h1>
          <p class="page-subtitle">Monitor platform access, registration activity, system configuration, and audit visibility from one workspace.</p>
        </div>
      </div>

      <div class="admin-notification error" *ngIf="errorMessage()">
        <span class="material-icons">error_outline</span>
        <p>{{ errorMessage() }}</p>
      </div>

      <div class="admin-stat-grid">
        <div class="admin-stat-card">
          <div class="admin-stat-icon users-icon">
            <span class="material-icons">people</span>
          </div>
          <div>
            <p class="admin-stat-label">Registered Users</p>
            <p class="admin-stat-value">{{ stats().registeredUsers }}</p>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon audit-icon">
            <span class="material-icons">assignment</span>
          </div>
          <div>
            <p class="admin-stat-label">Security Log Entries</p>
            <p class="admin-stat-value">{{ stats().securityLogEntries }}</p>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon approval-icon">
            <span class="material-icons">fact_check</span>
          </div>
          <div>
            <p class="admin-stat-label">Pending Registrations</p>
            <p class="admin-stat-value">{{ stats().pendingRegistrations }}</p>
          </div>
        </div>

        <div class="admin-stat-card">
          <div class="admin-stat-icon company-icon">
            <span class="material-icons">apartment</span>
          </div>
          <div>
            <p class="admin-stat-label">Active Companies</p>
            <p class="admin-stat-value">{{ stats().activeCompanies }}</p>
          </div>
        </div>
      </div>

      <div class="admin-surface dashboard-panel">
        <div class="panel-header">
          <div>
            <h2>Operations Snapshot</h2>
            <p>Live counts from the backend replace the placeholder dashboard values previously shown here.</p>
          </div>
          <button class="admin-btn admin-btn-outline" type="button" (click)="loadStats()" [disabled]="isLoading()">
            <span class="material-icons">refresh</span>
            <span>Refresh</span>
          </button>
        </div>

        <div class="snapshot-grid">
          <div>
            <span class="snapshot-label">Approval Queue</span>
            <strong>{{ approvalSummary() }}</strong>
          </div>
          <div>
            <span class="snapshot-label">Audit Visibility</span>
            <strong>{{ auditSummary() }}</strong>
          </div>
          <div>
            <span class="snapshot-label">Directory Health</span>
            <strong>{{ companySummary() }}</strong>
          </div>
        </div>
      </div>
    </div>
  `,
  styleUrls: ['../admin-page.shared.scss'],
  styles: [`
    .dashboard-panel {
      padding: 24px;
    }

    .panel-header {
      display: flex;
      justify-content: space-between;
      align-items: start;
      gap: 16px;
      margin-bottom: 20px;
      flex-wrap: wrap;
    }

    h2 {
      margin: 0 0 6px;
      font-size: 1.25rem;
      font-weight: 800;
      color: #0f172a;
    }

    .panel-header p {
      margin: 0;
      color: #64748b;
      line-height: 1.5;
    }

    .snapshot-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 16px;
    }

    .snapshot-grid > div {
      padding: 18px;
      border-radius: 16px;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
    }

    .snapshot-label {
      display: block;
      margin-bottom: 8px;
      color: #64748b;
      font-size: 0.82rem;
      font-weight: 700;
      letter-spacing: 0.04em;
      text-transform: uppercase;
    }

    strong {
      color: #0f172a;
      font-size: 1rem;
      line-height: 1.5;
    }

    .users-icon { background: linear-gradient(135deg, #3b82f6, #2563eb); }
    .audit-icon { background: linear-gradient(135deg, #f59e0b, #d97706); }
    .approval-icon { background: linear-gradient(135deg, #14b8a6, #0f766e); }
    .company-icon { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }
  `]
})
export class AdminDashboardComponent implements OnInit {
  private adminService = inject(AdminService);

  stats = signal({
    registeredUsers: 0,
    securityLogEntries: 0,
    pendingRegistrations: 0,
    activeCompanies: 0
  });
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  approvalSummary = computed(() => `${this.stats().pendingRegistrations} registrations awaiting review`);
  auditSummary = computed(() => `${this.stats().securityLogEntries} security and admin audit events recorded`);
  companySummary = computed(() => `${this.stats().activeCompanies} active organizations currently enabled`);

  ngOnInit(): void {
    this.loadStats();
  }

  loadStats(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.adminService.getDashboardStats().subscribe({
      next: (stats) => {
        this.stats.set(stats);
        this.isLoading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err.message || 'Failed to load dashboard metrics.');
        this.isLoading.set(false);
      }
    });
  }
}
