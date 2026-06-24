import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/auth/auth.service';
import { ManufacturerContract } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

@Component({
  selector: 'app-manufacturer-contracts',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manufacturer-contracts.component.html',
  styleUrls: ['./manufacturer-contracts.component.scss']
})
export class ManufacturerContractsComponent {
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);
  private router = inject(Router);

  contracts = signal<ManufacturerContract[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);

  constructor() {
    this.loadContracts();
  }

  loadContracts(): void {
    this.loading.set(true);
    this.manufacturerService.getContracts({ page: 0, size: 20, sortBy: 'contractId', direction: 'desc' }).subscribe({
      next: (response) => {
        const companyId = this.authService.currentUser()?.companyId;
        const contracts = response.content ?? [];
        this.contracts.set(companyId ? contracts.filter((contract) => contract.supplierCompanyId === companyId || contract.buyerCompanyId === companyId) : contracts);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load contracts.');
        this.loading.set(false);
      }
    });
  }

  approve(contractId: string) {
    this.manufacturerService.approveContract(contractId).subscribe({ next: () => this.loadContracts(), error: (err) => this.error.set(err.message || 'Failed to approve contract.') });
  }

  complete(contractId: string) {
    this.manufacturerService.completeContract(contractId).subscribe({ next: () => this.loadContracts(), error: (err) => this.error.set(err.message || 'Failed to complete contract.') });
  }

  terminate(contractId: string) {
    this.manufacturerService.terminateContract(contractId).subscribe({ next: () => this.loadContracts(), error: (err) => this.error.set(err.message || 'Failed to terminate contract.') });
  }

  uploadContractDocument(contract: ManufacturerContract) {
    if (!this.canUploadDocument(contract)) {
      return;
    }

    this.pickFile().then((file) => {
      if (!file) {
        return;
      }

      const user = this.authService.currentUser();
      if (!user?.userId) {
        return;
      }

      this.manufacturerService.uploadDocument(file, 'CONTRACT', contract.contractId, user.userId).subscribe({
        next: () => this.loadContracts(),
        error: (err) => this.error.set(err.message || 'Failed to upload contract document.')
      });
    });
  }

  chatPartner(contract: ManufacturerContract) {
    if (!this.canChat(contract)) {
      return;
    }
    this.router.navigate(['/manufacturer/collaboration'], { queryParams: { supplierId: contract.supplierCompanyId, contractId: contract.contractId } });
  }

  canChat(contract: ManufacturerContract) {
    const status = (contract.contractStatus || '').toUpperCase();
    return !!contract.supplierCompanyId && (status.includes('ACTIVE') || status.includes('COMPLETED'));
  }

  canUploadDocument(contract: ManufacturerContract) {
    const status = (contract.contractStatus || '').toUpperCase();
    return status.includes('ACTIVE') || status.includes('APPROVED') || status.includes('COMPLETED');
  }

  private pickFile(): Promise<File | null> {
    return new Promise((resolve) => {
      const input = document.createElement('input');
      input.type = 'file';
      input.accept = '.pdf,.doc,.docx,.png,.jpg,.jpeg';
      input.onchange = () => resolve(input.files?.[0] ?? null);
      input.click();
    });
  }

  agreementWindow(contract: ManufacturerContract): string {
    if (contract.startDate && contract.endDate) {
      return `${contract.startDate} to ${contract.endDate}`;
    }
    return contract.startDate || contract.endDate || '-';
  }

  statusClass(status: string) {
    const normalized = (status || '').toUpperCase();
    if (normalized.includes('ACTIVE')) return 'approved';
    if (normalized.includes('COMPLETED')) return 'completed';
    if (normalized.includes('TERMINATED')) return 'rejected';
    return 'pending';
  }

  chatEnabled(contract: ManufacturerContract) {
    return this.canChat(contract);
  }
}

