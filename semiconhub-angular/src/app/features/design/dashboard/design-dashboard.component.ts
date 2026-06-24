import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-design-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-header">
      <h1 class="page-title">Design Company Dashboard</h1>
      <p class="page-subtitle">Coordinate chip design projects, track milestons, and submit engineering proposals.</p>
    </div>

    <div class="metrics-grid">
      <div class="metric-card">
        <div class="card-icon project-icon">
          <span class="material-icons">folder_special</span>
        </div>
        <div class="card-content">
          <h3>Design Projects</h3>
          <p class="metric-value">5</p>
        </div>
      </div>

      <div class="metric-card">
        <div class="card-icon proposal-icon">
          <span class="material-icons">border_color</span>
        </div>
        <div class="card-content">
          <h3>Pending Proposals</h3>
          <p class="metric-value">9</p>
        </div>
      </div>

      <div class="metric-card">
        <div class="card-icon milestone-icon">
          <span class="material-icons">timeline</span>
        </div>
        <div class="card-content">
          <h3>Upcoming Milestones</h3>
          <p class="metric-value">4</p>
        </div>
      </div>
    </div>

    <div class="dashboard-panel">
      <h2>Engineering Workspace</h2>
      <p style="color: #64748b; margin-top: 8px;">Cadence and Synopsys tool licenses are verified. GPU simulation compute clusters are at 42% capacity.</p>
    </div>
  `,
  styles: [`
    .metrics-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 20px;
      margin-bottom: 28px;
    }
    .metric-card {
      background: white;
      border: 1px solid #e2e8f0;
      border-radius: 14px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      box-shadow: 0 4px 12px rgba(15,23,42,0.05);
    }
    .card-icon {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
    }
    .project-icon { background: linear-gradient(135deg, #f59e0b, #d97706); }
    .proposal-icon { background: linear-gradient(135deg, #3b82f6, #2563eb); }
    .milestone-icon { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }
    .metric-value { font-size: 1.6rem; font-weight: 700; color: #0f172a; }
    h3 { font-size: 0.9rem; color: #64748b; font-weight: 600; margin-bottom: 4px; }
    .dashboard-panel {
      background: white;
      border: 1px solid #e2e8f0;
      border-radius: 14px;
      padding: 24px;
      box-shadow: 0 4px 12px rgba(15,23,42,0.05);
    }
    h2 { font-size: 1.3rem; font-weight: 700; color: #0f172a; }
  `]
})
export class DesignDashboardComponent {}
