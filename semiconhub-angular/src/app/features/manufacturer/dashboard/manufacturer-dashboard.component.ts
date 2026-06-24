import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { User } from '../../../core/models';
import { AuthService } from '../../../core/auth/auth.service';
import {
  ManufacturerBatch,
  ManufacturerDashboardMetrics,
  ManufacturerDepartment,
  ManufacturerNotification,
  ManufacturerQcReport,
  ManufacturerRfq
} from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

type DashboardMode = 'admin' | 'production' | 'quality' | 'sales';

@Component({
  selector: 'app-manufacturer-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manufacturer-dashboard.component.html',
  styleUrls: ['./manufacturer-dashboard.component.scss']
})
export class ManufacturerDashboardComponent {
  private readonly manufacturerService = inject(ManufacturerService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  loading = signal(true);
  error = signal<string | null>(null);
  metrics = signal<ManufacturerDashboardMetrics | null>(null);
  users = signal<User[]>([]);
  departments = signal<ManufacturerDepartment[]>([]);

  mode = computed<DashboardMode>(() => {
    const path = this.route.snapshot.routeConfig?.path ?? '';
    if (path.includes('admin')) {
      return 'admin';
    }

    const role = (this.authService.currentUser()?.role ?? '').toUpperCase();
    if (role.includes('QUALITY')) {
      return 'quality';
    }
    if (role.includes('SALES')) {
      return 'sales';
    }
    if (role.includes('ADMIN')) {
      return 'admin';
    }
    return 'production';
  });

  title = computed(() => {
    switch (this.mode()) {
      case 'admin':
        return 'Manufacturer Admin Dashboard';
      case 'quality':
        return 'Quality Inspector Dashboard';
      case 'sales':
        return 'Sales & Management Dashboard';
      default:
        return 'Production Manager Dashboard';
    }
  });

  subtitle = computed(() => {
    switch (this.mode()) {
      case 'admin':
        return 'Monitor departments, users, and semiconductor operations.';
      case 'quality':
        return 'Review semiconductor batches, monitor inspections and manage QC reports.';
      case 'sales':
        return 'Monitor RFQs and feasibility workflows.';
      default:
        return 'Monitor semiconductor production operations and batch activities.';
    }
  });

  constructor() {
    this.loadDashboard();
  }

  greetingName = computed(() => this.authService.currentUser()?.fullName?.split(/\s+/)[0] || 'Admin');

  get totalBatches() {
    return this.metrics()?.batches.content ?? [];
  }

  get totalRfqs() {
    return this.metrics()?.rfqs.content ?? [];
  }

  get totalQcReports() {
    return this.metrics()?.qcReports.content ?? [];
  }

  get notifications() {
    return this.metrics()?.notifications?.content ?? [];
  }

  activeBatchCount = computed(() => this.totalBatches.filter((item) => ['ACTIVE', 'IN_PROGRESS', 'STARTED'].includes(item.status?.toUpperCase() ?? '')).length);
  completedBatchCount = computed(() => this.totalBatches.filter((item) => item.status?.toUpperCase() === 'COMPLETED').length);
  pendingRfqCount = computed(() => this.totalRfqs.filter((item) => !['APPROVED', 'REJECTED'].includes(item.status?.toUpperCase() ?? '')).length);
  approvedRfqCount = computed(() => this.totalRfqs.filter((item) => item.status?.toUpperCase() === 'APPROVED').length);
  rejectedRfqCount = computed(() => this.totalRfqs.filter((item) => item.status?.toUpperCase() === 'REJECTED').length);
  pendingQcCount = computed(() => this.totalQcReports.filter((item) => ['PENDING', 'RETEST'].includes(item.qcStatus?.toUpperCase() ?? '')).length);
  passedQcCount = computed(() => this.totalQcReports.filter((item) => item.qcStatus?.toUpperCase() === 'PASS').length);
  failedQcCount = computed(() => this.totalQcReports.filter((item) => item.qcStatus?.toUpperCase() === 'FAIL').length);
  totalEmployees = computed(() => this.users().length);
  productionManagerCount = computed(() => this.users().filter((user) => this.userMatches(user, 'PRODUCTION')).length);
  qualityInspectorCount = computed(() => this.users().filter((user) => this.userMatches(user, 'QUALITY')).length);
  salesCoordinatorCount = computed(() => this.users().filter((user) => this.userMatches(user, 'SALES') || this.userMatches(user, 'MANAGEMENT')).length);
  completedProductionRate = computed(() => this.percentage(this.completedBatchCount(), this.totalBatches.length));
  runningProductionRate = computed(() => this.percentage(this.activeBatchCount(), this.totalBatches.length));
  recentActivities = computed(() => {
    if (this.mode() === 'sales') {
      return this.totalRfqs.slice(0, 5).map((rfq) => {
        const title = rfq.requirementTitle || rfq.rfqType || rfq.rfqId;
        const buyer = rfq.buyerCompanyName ? ` from ${rfq.buyerCompanyName}` : '';
        return `${title}${buyer} is ${this.formatStatus(rfq.status)}`;
      });
    }

    if (this.mode() === 'quality') {
      return this.totalQcReports.slice(0, 5).map((report) => `QC ${this.formatStatus(report.qcStatus)} for ${report.batchCode}`);
    }

    if (this.mode() === 'production') {
      return this.totalBatches.slice(0, 5).map((batch) => `${batch.batchCode} is ${this.formatStatus(batch.status)}`);
    }

    const notificationActivities = this.notifications.slice(0, 2).map((item) => item.title);
    const batchActivities = this.totalBatches.slice(0, 2).map((batch) => `${batch.batchCode} is ${batch.status?.toLowerCase() ?? 'active'}`);
    const qcActivities = this.totalQcReports.slice(0, 2).map((report) => `QC ${report.qcStatus?.toLowerCase() ?? 'updated'} for ${report.batchCode}`);
    return [...notificationActivities, ...batchActivities, ...qcActivities];
  });
  adminActivityCards = computed(() => {
    const batchItems = this.totalBatches.slice(0, 2).map((batch) => ({
      icon: this.statusIcon(batch.status),
      tone: this.statusTone(batch.status),
      text: `${batch.batchCode} is ${this.formatStatus(batch.status)}`,
      time: 'Live'
    }));
    const qcItems = this.totalQcReports.slice(0, 2).map((report) => ({
      icon: this.statusIcon(report.qcStatus),
      tone: this.statusTone(report.qcStatus),
      text: `QC ${this.formatStatus(report.qcStatus)} for ${report.batchCode}`,
      time: 'Live'
    }));
    const notificationItems = this.notifications.slice(0, 2).map((notification) => ({
      icon: 'info',
      tone: 'info',
      text: notification.title,
      time: this.shortTime(notification.createdAt)
    }));

    return [...batchItems, ...qcItems, ...notificationItems].slice(0, 4);
  });
  departmentRows = computed(() => {
    const production = this.findDepartment('PRODUCTION');
    const sales = this.findDepartment('SALES') ?? this.findDepartment('MANAGEMENT');
    const quality = this.findDepartment('QUALITY');

    return [
      {
        icon: 'precision_manufacturing',
        tone: 'blue',
        name: production?.departmentName || 'Production Department',
        description: production?.description || 'Manages production and operations',
        count: this.productionManagerCount(),
        label: 'employees'
      },
      {
        icon: 'monitoring',
        tone: 'green',
        name: sales?.departmentName || 'Sales & Management',
        description: sales?.description || 'Handles sales, client relations and management',
        count: this.salesCoordinatorCount(),
        label: 'active accounts'
      },
      {
        icon: 'verified_user',
        tone: 'purple',
        name: quality?.departmentName || 'Quality Inspection',
        description: quality?.description || 'Ensures quality control and compliance',
        count: this.qualityInspectorCount(),
        label: 'employees'
      }
    ];
  });
  adminCollaborationUpdate = computed((): { title: string; description: string } | null => {
    const notification = this.notifications[0];
    if (notification) {
      return {
        title: notification.title,
        description: notification.description
      };
    }

    return null;
  });

  loadDashboard() {
    this.loading.set(true);
    this.error.set(null);
    this.manufacturerService.getDashboardMetrics().subscribe({
      next: (response) => {
        this.metrics.set(response);
        this.loading.set(false);
        this.loadCompanyPeople();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load manufacturer dashboard.');
        this.loading.set(false);
      }
    });
  }

  private loadCompanyPeople() {
    const companyId = this.authService.currentUser()?.companyId;
    if (!companyId) {
      this.users.set([]);
      this.departments.set([]);
      return;
    }

    this.manufacturerService.getUsers(0, 200, 'fullName,asc', companyId).subscribe({
      next: (response) => this.users.set(response.content ?? []),
      error: () => this.users.set([])
    });

    this.manufacturerService.getDepartmentsByCompany(companyId, 0, 100).subscribe({
      next: (response) => this.departments.set(response.content ?? []),
      error: () => this.departments.set([])
    });
  }

  navigate(path: string) {
    this.router.navigate([path]);
  }

  trackByNotification(_: number, item: ManufacturerNotification) {
    return item.notificationId;
  }

  trackByRfq(_: number, item: ManufacturerRfq) {
    return item.rfqId;
  }

  trackByQc(_: number, item: ManufacturerQcReport) {
    return item.qcReportId;
  }

  trackByBatch(_: number, item: ManufacturerBatch) {
    return item.batchId;
  }

  progressWidth(value: number) {
    return `${Math.max(0, Math.min(100, value))}%`;
  }

  private percentage(value: number, total: number): number {
    return total ? Math.round((value / total) * 100) : 0;
  }

  private formatStatus(status: string | null | undefined): string {
    return (status || 'updated').replace(/_/g, ' ').toLowerCase();
  }

  private userMatches(user: User, keyword: string): boolean {
    const value = `${user.roleName || user.role || ''} ${user.departmentName || ''}`.toUpperCase();
    return value.includes(keyword);
  }

  private findDepartment(keyword: string): ManufacturerDepartment | undefined {
    return this.departments().find((department) => department.departmentName?.toUpperCase().includes(keyword));
  }

  private statusTone(status: string | null | undefined): string {
    const value = (status || '').toUpperCase();
    if (value.includes('COMPLETE') || value.includes('PASS') || value.includes('APPROVE')) {
      return 'success';
    }
    if (value.includes('FAIL') || value.includes('REJECT')) {
      return 'danger';
    }
    if (value.includes('PENDING') || value.includes('RETEST')) {
      return 'warning';
    }
    return 'info';
  }

  private statusIcon(status: string | null | undefined): string {
    const value = (status || '').toUpperCase();
    if (value.includes('COMPLETE') || value.includes('PASS') || value.includes('APPROVE')) {
      return 'check';
    }
    if (value.includes('FAIL') || value.includes('REJECT')) {
      return 'close';
    }
    if (value.includes('PENDING') || value.includes('RETEST')) {
      return 'warning';
    }
    return 'radio_button_checked';
  }

  private shortTime(value: string | null | undefined): string {
    if (!value) {
      return 'Live';
    }

    return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }
}
