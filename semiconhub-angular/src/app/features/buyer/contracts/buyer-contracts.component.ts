import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerService } from '../buyer.service';
import { BuyerCompany, Contract, Rfq } from '../buyer.models';

type ContractTargetType = 'MANUFACTURER' | 'DESIGN_HOUSE';

@Component({
  selector: 'app-buyer-contracts',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './buyer-contracts.component.html',
  styleUrls: ['./buyer-contracts.component.scss']
})
export class BuyerContractsComponent {
  private readonly fb = inject(FormBuilder);
  private readonly buyerService = inject(BuyerService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  contracts = signal<Contract[]>([]);
  rfqs = signal<Rfq[]>([]);
  designCompanies = signal<BuyerCompany[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  mode = signal<'create' | 'history'>('history');
  search = signal('');
  targetType = signal<ContractTargetType>('MANUFACTURER');

  totalContracts = computed(() => this.contracts().length);
  activeContracts = computed(() => this.contracts().filter((item) => this.normalizeStatus(item.contractStatus).includes('ACTIVE')).length);
  pendingContracts = computed(() => this.contracts().filter((item) => this.normalizeStatus(item.contractStatus).includes('DRAFT') || this.normalizeStatus(item.contractStatus).includes('PENDING')).length);
  completedContracts = computed(() => this.contracts().filter((item) => this.normalizeStatus(item.contractStatus).includes('COMPLETED')).length);
  filteredContracts = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    if (!keyword) return this.contracts();
    return this.contracts().filter((contract) => {
      const haystack = [
        contract.contractId,
        contract.contractNumber,
        contract.rfqId,
        contract.buyerCompanyName,
        contract.supplierCompanyName,
        contract.contractStatus
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return haystack.includes(keyword);
    });
  });

  form = this.fb.nonNullable.group({
    targetType: ['MANUFACTURER' as ContractTargetType, Validators.required],
    rfqId: [''],
    supplierCompanyId: ['', Validators.required],
    contractStatus: ['DRAFT', Validators.required],
    startDate: [''],
    endDate: ['']
  });

  constructor() {
    this.load();
  }

  openCreateForm() {
    this.mode.set('create');
    this.error.set(null);
    this.success.set(null);
    this.form.reset({
      targetType: 'MANUFACTURER',
      rfqId: '',
      supplierCompanyId: '',
      contractStatus: 'DRAFT',
      startDate: '',
      endDate: ''
    });
    this.targetType.set('MANUFACTURER');
  }

  closeCreateForm() {
    this.mode.set('history');
    this.error.set(null);
    this.success.set(null);
    this.form.reset({
      targetType: 'MANUFACTURER',
      rfqId: '',
      supplierCompanyId: '',
      contractStatus: 'DRAFT',
      startDate: '',
      endDate: ''
    });
    this.targetType.set('MANUFACTURER');
  }

  load() {
    const user = this.authService.currentUser();
    this.loading.set(true);
    this.error.set(null);

    this.buyerService.getContracts({ page: 0, size: 50, sortBy: 'contractId', direction: 'desc' }).pipe(finalize(() => this.loading.set(false))).subscribe({
      next: (response) => this.contracts.set(response.content ?? []),
      error: (err) => this.error.set(err.message || 'Failed to load contracts.')
    });

    this.buyerService.getRfqs({ page: 0, size: 100, sortBy: 'rfqId', direction: 'desc' }).subscribe({
      next: (response) => {
        const items = (response.content ?? []).filter((rfq) => !user?.companyId || rfq.buyerCompanyId === user.companyId);
        this.rfqs.set(items);
        this.syncSupplierFromSelection();
      }
    });

    this.buyerService.getDesignCompanies(0, 100).subscribe({
      next: (response) => this.designCompanies.set(response.content ?? []),
      error: () => this.designCompanies.set([])
    });
  }

  createContract() {
    const user = this.authService.currentUser();
    if (!user?.companyId || this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    if (raw.targetType === 'MANUFACTURER' && !raw.rfqId) {
      this.error.set('Select an RFQ for manufacturer contracts.');
      return;
    }
    if (raw.targetType === 'DESIGN_HOUSE' && !raw.supplierCompanyId) {
      this.error.set('Select a design company for design contracts.');
      return;
    }

    this.saving.set(true);
    this.error.set(null);
    this.success.set(null);

    this.buyerService.createContract({
      rfqId: raw.targetType === 'MANUFACTURER' ? raw.rfqId || undefined : undefined,
      buyerCompanyId: user.companyId,
      supplierCompanyId: raw.supplierCompanyId,
      contractStatus: raw.contractStatus,
      startDate: raw.startDate || undefined,
      endDate: raw.endDate || undefined
    }).pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.success.set('Contract request created successfully.');
        this.closeCreateForm();
        this.load();
      },
      error: (err) => this.error.set(err.message || 'Failed to create contract request.')
    });
  }

  approve(contractId: string) {
    this.buyerService.approveContract(contractId).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(err.message)
    });
  }

  complete(contractId: string) {
    this.buyerService.completeContract(contractId).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(err.message)
    });
  }

  terminate(contractId: string) {
    this.buyerService.terminateContract(contractId).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(err.message)
    });
  }

  chatPartner(contract: Contract) {
    if (!this.canChat(contract)) {
      return;
    }

    this.router.navigate([this.communicationPath()], {
      queryParams: {
        supplierId: contract.supplierCompanyId,
        contractId: contract.contractId
      }
    });
  }

  uploadContractDocument(contract: Contract) {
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

      this.buyerService.uploadDocument(file, 'CONTRACT', contract.contractId, user.userId).subscribe({
        next: () => {
          this.success.set('Contract document uploaded successfully.');
          this.load();
        },
        error: (err) => this.error.set(err.message || 'Failed to upload contract document.')
      });
    });
  }

  selectedRfq() {
    return this.rfqs().find((rfq) => rfq.rfqId === this.form.controls.rfqId.value) ?? null;
  }

  selectedDesignCompany() {
    return this.designCompanies().find((company) => company.companyId === this.form.controls.supplierCompanyId.value) ?? null;
  }

  selectedSupplierName() {
    return this.isManufacturerTarget() ? (this.selectedRfq()?.supplierCompanyName || '') : (this.selectedDesignCompany()?.companyName || '');
  }

  onTargetTypeChange() {
    this.targetType.set(this.form.controls.targetType.value);
    this.form.patchValue({
      rfqId: '',
      supplierCompanyId: ''
    }, { emitEvent: false });
  }

  onRfqChange() {
    this.syncSupplierFromSelection();
  }

  onDesignCompanyChange() {
    this.syncSupplierFromSelection();
  }

  isManufacturerTarget() {
    return this.form.controls.targetType.value === 'MANUFACTURER';
  }

  isDesignTarget() {
    return this.form.controls.targetType.value === 'DESIGN_HOUSE';
  }

  contractReference(contractId: string, contractNumber?: string) {
    if (contractNumber) {
      return contractNumber;
    }
    const compactId = (contractId ?? '').replace(/[^a-zA-Z0-9]/g, '').slice(-6).toUpperCase();
    return compactId ? `CNT-${compactId}` : 'CNT-NEW';
  }

  statusClass(status: string) {
    const normalized = this.normalizeStatus(status);
    if (normalized.includes('ACTIVE')) return 'approved';
    if (normalized.includes('COMPLETED')) return 'completed';
    if (normalized.includes('TERMINATED')) return 'rejected';
    return 'pending';
  }

  canChat(contract: Contract) {
    const status = this.normalizeStatus(contract.contractStatus);
    return !!contract.supplierCompanyId && (status.includes('ACTIVE') || status.includes('COMPLETED'));
  }

  canUploadDocument(contract: Contract) {
    const status = this.normalizeStatus(contract.contractStatus);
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

  private syncSupplierFromSelection() {
    if (this.isManufacturerTarget()) {
      const selected = this.selectedRfq();
      this.form.patchValue({
        supplierCompanyId: selected?.supplierCompanyId || ''
      }, { emitEvent: false });
      return;
    }

    const selectedDesign = this.selectedDesignCompany();
    this.form.patchValue({
      supplierCompanyId: selectedDesign?.companyId || ''
    }, { emitEvent: false });
  }

  private communicationPath() {
    return this.router.url.startsWith('/design/') ? '/design/engineer/communications' : '/buyer/communication';
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }
}
