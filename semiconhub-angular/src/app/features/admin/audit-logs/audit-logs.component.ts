import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { AdminService } from '../admin.service';
import { AuditLogEntry } from '../admin.models';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './audit-logs.component.html',
  styleUrls: ['../admin-page.shared.scss', './audit-logs.component.scss']
})
export class AuditLogsComponent implements OnInit {
  private adminService = inject(AdminService);

  logs = signal<AuditLogEntry[]>([]);
  searchQuery = signal('');
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  filteredLogs = computed(() => {
    const query = this.searchQuery().trim().toLowerCase();
    if (!query) {
      return this.logs();
    }

    return this.logs().filter((log) =>
      [log.userName, log.actionType, log.entityType, log.entityId, log.actionDetails]
        .some((value) => (value ?? '').toLowerCase().includes(query))
    );
  });

  ngOnInit(): void {
    this.loadAuditLogs();
  }

  loadAuditLogs(): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.adminService.getAuditLogs().subscribe({
      next: (logs) => {
        const orderedLogs = [...(logs ?? [])].sort((a, b) => (b.createdAt ?? '').localeCompare(a.createdAt ?? ''));
        this.logs.set(orderedLogs);
        this.isLoading.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err.message || 'Failed to load audit logs.');
        this.isLoading.set(false);
      }
    });
  }

  onSearch(event: Event): void {
    this.searchQuery.set((event.target as HTMLInputElement).value);
  }

  formatDate(value?: string): string {
    if (!value) {
      return 'Not available';
    }

    return new Intl.DateTimeFormat('en-US', {
      dateStyle: 'medium',
      timeStyle: 'short'
    }).format(new Date(value));
  }
}
