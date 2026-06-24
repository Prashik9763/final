import { Component, inject, signal, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BuyerService } from '../buyer.service';

@Component({
  selector: 'app-buyer-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './buyer-dashboard.component.html',
  styleUrls: ['./buyer-dashboard.component.scss']
})
export class BuyerDashboardComponent implements OnInit {
  private buyerService = inject(BuyerService);

  totalRfqs = signal(0);
  pendingResponses = signal(0);
  approvedPartners = signal(0);
  activeContracts = signal(0);
  recentRfqs = signal<{ rfqId: string; rfqNumber: string; chip: string; supplier: string; status: string; leadTime: string; }[]>([]);
  notifications = signal<{ id: string; message: string; }[]>([]);

  ngOnInit() {
    this.buyerService.getDashboardMetrics().subscribe({
      next: ({ rfqPage, quotationPage, contractPage, notificationPage }) => {
        const quotations = quotationPage.content ?? [];
        const contracts = contractPage.content ?? [];

        this.totalRfqs.set(rfqPage.totalElements ?? 0);
        this.pendingResponses.set(quotations.filter((item) => this.normalizeStatus(item.status) !== 'APPROVED').length);
        this.approvedPartners.set(new Set(quotations.filter((item) => this.normalizeStatus(item.status) === 'APPROVED').map((item) => item.quotedByName || item.quotedBy)).size);
        this.activeContracts.set(contracts.filter((item) => ['ACTIVE', 'APPROVED'].includes(this.normalizeStatus(item.contractStatus))).length);

        if (rfqPage.content?.length) {
          this.recentRfqs.set(rfqPage.content.slice(0, 5).map((item, index) => ({
            rfqId: item.rfqId,
            rfqNumber: `RFQ-${String(index + 1).padStart(3, '0')}`,
            chip: item.requirementTitle || item.rfqType || ['STM32 MCU', 'NVIDIA AI Processor', 'Qualcomm RF Module'][index % 3],
            supplier: item.supplierCompanyName || ['STMicroelectronics', 'NVIDIA', 'Qualcomm'][index % 3],
            status: this.toDisplayStatus(item.status),
            leadTime: ['4 Weeks', '8 Weeks', '6 Weeks', '5 Weeks', '7 Weeks'][index]
          })));
        }

        if (notificationPage.content?.length) {
          this.notifications.set(notificationPage.content.slice(0, 5).map((item) => ({
            id: item.notificationId,
            message: item.title || item.description
          })));
        }
      }
    });
  }

  private normalizeStatus(status: string | null | undefined): string {
    return (status ?? '').trim().toUpperCase();
  }

  private toDisplayStatus(status: string | null | undefined): string {
    const normalized = this.normalizeStatus(status);
    if (normalized.includes('APPROV')) return 'Approved';
    if (normalized.includes('REJECT')) return 'Rejected';
    return 'Pending';
  }
}
