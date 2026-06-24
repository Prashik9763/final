import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { Company } from '../../../core/models';
import { DesignContract } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-manufacturing-partners',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './design-manufacturing-partners.component.html',
  styleUrls: ['./design-manufacturing-partners.component.scss']
})
export class DesignManufacturingPartnersComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  partners = signal<Company[]>([]);
  contracts = signal<DesignContract[]>([]);
  search = signal('');
  showAddPartnerForm = signal(false);

  form = this.fb.nonNullable.group({
    companyName: ['', Validators.required],
    industry: ['', Validators.required],
    country: ['', Validators.required],
    status: ['ACTIVE', Validators.required],
    notes: ['']
  });

  filteredPartners = computed(() => {
    const query = this.search().trim().toLowerCase();
    return this.partners().filter((partner) => !query
      || partner.companyName.toLowerCase().includes(query)
      || partner.companyType.toLowerCase().includes(query)
      || (partner.status || '').toLowerCase().includes(query));
  });

  totalPartners = computed(() => this.partners().length);
  fabricationUnits = computed(() => this.partners().filter((partner) => partner.status === 'ACTIVE').length);
  packagingUnits = computed(() => Math.max(this.partners().length - this.fabricationUnits(), 0));
  pendingReviews = computed(() => this.contracts().filter((contract) => contract.contractStatus === 'PENDING_APPROVAL').length);

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    const companyId = this.authService.currentUser()?.companyId ?? '';
    if (!companyId) {
      this.partners.set([]);
      this.contracts.set([]);
      this.loading.set(false);
      return;
    }

    this.designService.getContracts({ page: 0, size: 100, sortBy: 'contractId', direction: 'desc' }).pipe(
      map((contracts) => {
        const formedContracts = (contracts.content ?? []).filter((contract) =>
          ['ACTIVE', 'COMPLETED'].includes((contract.contractStatus || '').toUpperCase())
          && (contract.buyerCompanyId === companyId || contract.supplierCompanyId === companyId)
        );
        const partnerIds = Array.from(new Set(formedContracts.flatMap((contract) => [
          contract.buyerCompanyId === companyId ? contract.supplierCompanyId : '',
          contract.supplierCompanyId === companyId ? contract.buyerCompanyId : ''
        ]).filter(Boolean)));
        return { formedContracts, partnerIds };
      }),
      switchMap(({ formedContracts, partnerIds }) => {
        if (!partnerIds.length) {
          return of({ formedContracts, partners: [] as Company[] });
        }

        return forkJoin(
          partnerIds.map((id) =>
            this.designService.getCompany(id).pipe(
              catchError(() => of(null))
            )
          )
        ).pipe(
          map((partners) => ({
            formedContracts,
            partners: partners.filter((partner): partner is Company => !!partner)
          }))
        );
      })
    ).subscribe({
      next: ({ formedContracts, partners }) => {
        this.contracts.set(formedContracts);
        this.partners.set(partners);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load contracted manufacturing partners.');
        this.loading.set(false);
      }
    });
  }

  updateSearch(value: string) {
    this.search.set(value);
  }

  showAddPartnerNotice() {
    this.showAddPartnerForm.set(true);
    this.form.reset({
      companyName: '',
      industry: '',
      country: '',
      status: 'ACTIVE',
      notes: ''
    });
  }

  closeAddPartnerForm() {
    this.showAddPartnerForm.set(false);
  }

  submitPartnerRequest() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.success.set(`Partner request prepared for ${value.companyName}. Live partner rows still come only from active or completed contracts.`);
    this.showAddPartnerForm.set(false);
  }

  showPartnerDetails(partner: Company) {
    const contractCount = this.contractCount(partner.companyId);
    this.success.set(`${partner.companyName} has ${contractCount} formed contract${contractCount === 1 ? '' : 's'} with this design company.`);
  }

  contractCount(companyId: string) {
    return this.contracts().filter((contract) =>
      contract.buyerCompanyId === companyId || contract.supplierCompanyId === companyId
    ).length;
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase();
  }
}
