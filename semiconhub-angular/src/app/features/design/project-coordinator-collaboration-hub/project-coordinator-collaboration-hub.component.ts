import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { Company } from '../../../core/models';
import { DesignCollaborationHub, DesignContract, DesignMessage, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

interface CollaborationContact {
  userId: string;
  userName: string;
  subtitle: string;
}

interface CollaborationRow {
  id: string;
  partnerName: string;
  contractReference: string;
  ndaStatus: string;
  sharedFiles: string;
  communication: string;
  status: string;
  companyId?: string;
}

@Component({
  selector: 'app-project-coordinator-collaboration-hub',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './project-coordinator-collaboration-hub.component.html',
  styleUrls: ['./project-coordinator-collaboration-hub.component.scss']
})
export class ProjectCoordinatorCollaborationHubComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  sending = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  popupOpen = signal(false);
  search = signal('');
  pageIndex = signal(0);
  pageSize = signal(10);
  partners = signal<Company[]>([]);
  contracts = signal<DesignContract[]>([]);
  messages = signal<DesignMessage[]>([]);
  projects = signal<DesignProject[]>([]);
  collaborationRequests = signal<DesignCollaborationHub[]>([]);
  activeContactId = signal<string | null>(null);

  contacts = computed<CollaborationContact[]>(() => {
    const currentUserId = this.authService.currentUser()?.userId;
    const map = new Map<string, CollaborationContact>();
    for (const message of this.messages()) {
      const isSender = message.senderId === currentUserId;
      const userId = isSender ? message.receiverId : message.senderId;
      const userName = isSender ? message.receiverName : message.senderName;
      if (!userId || map.has(userId)) {
        continue;
      }
      map.set(userId, {
        userId,
        userName: userName || 'Partner contact',
        subtitle: message.relatedEntityId ? `${message.relatedEntityType} ${message.relatedEntityId}` : 'Live channel'
      });
    }
    return [...map.values()];
  });

  activeContact = computed(() => this.contacts().find((contact) => contact.userId === this.activeContactId()) ?? null);
  activeMessages = computed(() => {
    const currentUserId = this.authService.currentUser()?.userId;
    const activeId = this.activeContactId();
    if (!currentUserId || !activeId) {
      return [];
    }
    return this.messages()
      .filter((message) =>
        (message.senderId === currentUserId && message.receiverId === activeId) ||
        (message.senderId === activeId && message.receiverId === currentUserId)
      )
      .slice()
      .reverse();
  });

  backendPartnerRows = computed<CollaborationRow[]>(() => this.partners().map((partner) => ({
    id: partner.companyId,
    partnerName: partner.companyName,
    contractReference: this.contractReference(partner),
    ndaStatus: this.ndaStatus(partner),
    sharedFiles: '-',
    communication: this.hasActiveContactForPartner(partner.companyName) ? 'Active' : 'Waiting',
    status: this.collaborationStatus(partner),
    companyId: partner.companyId
  })));
  collaborationRows = computed(() => this.backendPartnerRows());
  activeCollaborations = computed(() => this.collaborationRows().length);
  signedCount = computed(() => this.collaborationRows().filter((row) => row.ndaStatus.toLowerCase() === 'signed').length);
  pendingCount = computed(() => this.collaborationRows().filter((row) => row.ndaStatus.toLowerCase() !== 'signed').length);
  connectedPartners = computed(() => this.collaborationRows().length);
  requestCount = computed(() => this.collaborationRequests().length);
  pendingRequests = computed(() => this.collaborationRequests().filter((request) => this.statusValue(request.collaborationStatus).includes('PENDING') || this.statusValue(request.collaborationStatus).includes('REQUEST')).length);
  filteredPartners = computed(() => {
    const keyword = this.search().trim().toLowerCase();
    return this.collaborationRows().filter((partner) => !keyword || `${partner.partnerName} ${partner.status} ${partner.contractReference}`.toLowerCase().includes(keyword));
  });
  totalPages = computed(() => Math.max(1, Math.ceil(this.filteredPartners().length / this.pageSize())));
  pagedPartners = computed(() => {
    const start = this.pageIndex() * this.pageSize();
    return this.filteredPartners().slice(start, start + this.pageSize());
  });

  form = this.fb.nonNullable.group({
    messageText: ['', Validators.required]
  });

  constructor() {
    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      partners: this.designService.getManufacturingPartners(0, 100),
      contracts: this.designService.getContracts({ page: 0, size: 100, sortBy: 'contractId', direction: 'desc' }),
      messages: this.designService.getMessages(0, 50),
      projects: this.designService.getProjects({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc' })
    }).subscribe({
      next: ({ partners, contracts, messages, projects }) => {
        const companyId = this.authService.currentUser()?.companyId ?? '';
        const formedContracts = (contracts.content ?? []).filter((contract) =>
          this.isFormedContract(contract) &&
          (contract.buyerCompanyId === companyId || contract.supplierCompanyId === companyId)
        );
        const contractedCompanyIds = new Set(formedContracts.flatMap((contract) => [
          contract.buyerCompanyId === companyId ? contract.supplierCompanyId : '',
          contract.supplierCompanyId === companyId ? contract.buyerCompanyId : ''
        ]).filter(Boolean));

        this.contracts.set(formedContracts);
        this.partners.set((partners.content ?? []).filter((partner) => contractedCompanyIds.has(partner.companyId)));
        this.messages.set(messages.content ?? []);
        this.projects.set(projects.content ?? []);
        if (companyId) {
          this.loadCollaborationRequests(companyId);
        }
        if (!this.activeContactId() && this.contacts().length) {
          this.activeContactId.set(this.contacts()[0].userId);
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.partners.set([]);
        this.contracts.set([]);
        this.messages.set([]);
        this.projects.set([]);
        this.error.set(err.message || 'Failed to load live manufacturing collaborations.');
        this.loading.set(false);
      }
    });
  }

  private loadCollaborationRequests(companyId: string): void {
    this.designService.getCollaborationHubsByCompany(companyId).subscribe({
      next: (requests) => this.collaborationRequests.set(requests ?? []),
      error: () => this.collaborationRequests.set([])
    });
  }

  openCommunicationPopup() {
    this.popupOpen.set(true);
  }

  openPartnerChat(partner: CollaborationRow) {
    const contact = this.contacts().find((item) => item.userName === partner.partnerName);
    if (contact) {
      this.activeContactId.set(contact.userId);
    }
    this.popupOpen.set(true);
  }

  closeCommunicationPopup() {
    this.popupOpen.set(false);
  }

  setActiveContact(userId: string) {
    this.activeContactId.set(userId);
  }

  updateSearch(value: string) {
    this.search.set(value);
    this.pageIndex.set(0);
  }

  goToPage(offset: number) {
    const next = this.pageIndex() + offset;
    if (next < 0 || next >= this.totalPages()) {
      return;
    }
    this.pageIndex.set(next);
  }

  sendMessage() {
    const user = this.authService.currentUser();
    const activeContact = this.activeContact();
    if (!user?.userId || !activeContact || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const relatedEntityId = this.activeMessages()[0]?.relatedEntityId || this.projects()[0]?.projectId;
    const relatedEntityType = this.activeMessages()[0]?.relatedEntityType || 'PROJECT';
    if (!relatedEntityId) {
      this.error.set('A related project is required before sending a live collaboration message.');
      return;
    }

    this.sending.set(true);
    this.designService.sendMessage({
      senderId: user.userId,
      receiverId: activeContact.userId,
      relatedEntityType,
      relatedEntityId,
      messageText: this.form.getRawValue().messageText
    }).subscribe({
      next: () => {
        this.success.set('Collaboration message sent successfully.');
        this.form.reset({ messageText: '' });
        this.sending.set(false);
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send collaboration message.');
        this.sending.set(false);
      }
    });
  }

  updateCollaborationRequest(request: DesignCollaborationHub, collaborationStatus?: string, ndaStatus?: string): void {
    this.designService.updateCollaborationHub(request.collaborationId, {
      collaborationStatus: collaborationStatus ?? request.collaborationStatus,
      ndaStatus: ndaStatus ?? request.ndaStatus
    }).subscribe({
      next: () => {
        this.success.set('Collaboration request updated successfully.');
        const companyId = this.authService.currentUser()?.companyId;
        if (companyId) {
          this.loadCollaborationRequests(companyId);
        }
      },
      error: (err) => this.error.set(err.message || 'Failed to update collaboration request.')
    });
  }

  initials(value: string) {
    return (value || 'PC')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join('');
  }

  hasActiveContactForPartner(companyName: string) {
    return this.contacts().some((contact) => contact.userName === companyName);
  }

  contractForPartner(companyId: string) {
    return this.contracts().find((contract) =>
      contract.buyerCompanyId === companyId || contract.supplierCompanyId === companyId
    );
  }

  contractReference(partner: Company) {
    const contract = this.contractForPartner(partner.companyId);
    return contract?.rfqId || contract?.contractId || '-';
  }

  ndaStatus(partner: Company) {
    const status = this.contractForPartner(partner.companyId)?.contractStatus?.toUpperCase();
    return status === 'ACTIVE' || status === 'COMPLETED' ? 'Signed' : '-';
  }

  collaborationStatus(partner: Company) {
    return this.contractForPartner(partner.companyId)?.contractStatus || partner.status;
  }

  isWorkflowStatus(request: DesignCollaborationHub, ...statuses: string[]) {
    const current = this.statusValue(request.collaborationStatus);
    return statuses.some((status) => current.includes(this.statusValue(status)));
  }

  private isFormedContract(contract: DesignContract) {
    return ['ACTIVE', 'COMPLETED'].includes((contract.contractStatus || '').toUpperCase());
  }

  isSent(message: DesignMessage) {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase().replace(/\s+/g, '-');
  }

  private statusValue(value: string | null | undefined) {
    return (value || '').toUpperCase();
  }
}
