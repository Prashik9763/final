import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { catchError, forkJoin, Observable, of, switchMap } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../core/auth/auth.service';
import { User } from '../../../core/models';
import { DocumentMediaService } from '../../../core/services/document-media.service';
import { RealtimeEvent, RealtimeWebSocketService } from '../../../core/services/realtime-websocket.service';
import { BuyerService } from '../buyer.service';
import {
  BuyerCollaborationHub,
  BuyerCompany,
  BuyerDocument,
  BuyerMessage,
  BuyerMessageBootstrap,
  BuyerMessageContext,
  BuyerMessageParticipant,
  Contract,
  Rfq
} from '../buyer.models';

@Component({
  selector: 'app-buyer-collaboration',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './buyer-collaboration.component.html',
  styleUrls: ['./buyer-collaboration.component.scss']
})
export class BuyerCollaborationComponent {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly authService = inject(AuthService);
  private readonly buyerService = inject(BuyerService);
  private readonly realtimeWebSocketService = inject(RealtimeWebSocketService);
  private readonly documentMediaService = inject(DocumentMediaService);
  private readonly destroyRef = inject(DestroyRef);

  participants = signal<BuyerMessageParticipant[]>([]);
  rfqs = signal<Rfq[]>([]);
  contracts = signal<Contract[]>([]);
  collaborationHubs = signal<BuyerCollaborationHub[]>([]);
  selectedParticipant = signal<BuyerMessageParticipant | null>(null);
  messages = signal<BuyerMessage[]>([]);
  documents = signal<BuyerDocument[]>([]);
  selectedFile = signal<File | null>(null);
  context = signal<BuyerMessageContext | null>(null);
  loading = signal(false);
  sending = signal(false);
  error = signal<string | null>(null);

  searchTerm = signal('');
  eligibleCompanyIds = computed(() => {
    const currentCompanyId = this.authService.currentUser()?.companyId;
    if (!currentCompanyId) {
      return new Set<string>();
    }

    const allowed = new Set<string>();
    this.rfqs()
      .filter((rfq) => this.normalizeStatus(rfq.buyerCompanyId) === this.normalizeStatus(currentCompanyId) || rfq.buyerCompanyId === currentCompanyId)
      .filter((rfq) => this.normalizeStatus(rfq.status) === 'APPROVED')
      .forEach((rfq) => {
        if (rfq.supplierCompanyId) {
          allowed.add(rfq.supplierCompanyId);
        }
      });

    this.contracts()
      .filter((contract) => contract.buyerCompanyId === currentCompanyId)
      .filter((contract) => ['ACTIVE', 'COMPLETED'].includes(this.normalizeStatus(contract.contractStatus)))
      .forEach((contract) => {
        if (contract.supplierCompanyId) {
          allowed.add(contract.supplierCompanyId);
        }
      });

    this.collaborationHubs()
      .filter((hub) =>
        hub.manufacturerCompanyId &&
        ['ACTIVE', 'COMPLETED'].includes(this.normalizeStatus(hub.collaborationStatus)) &&
        ['SIGNED', 'APPROVED'].includes(this.normalizeStatus(hub.ndaStatus))
      )
      .forEach((hub) => allowed.add(hub.manufacturerCompanyId));

    return allowed;
  });

  filteredParticipants = computed(() => {
    const keyword = this.searchTerm().trim().toLowerCase();
    const eligibleCompanyIds = this.eligibleCompanyIds();
    return this.participants().filter((participant) => {
      const participantCompanyId = participant.companyId || participant.relatedEntityId;
      const matchesBusinessRule = !participantCompanyId || eligibleCompanyIds.has(participantCompanyId);
      const matchesKeyword =
        !keyword ||
        `${participant.userName} ${participant.companyName} ${participant.roleName} ${participant.relatedEntityType} ${participant.relatedEntityName}`.toLowerCase().includes(keyword);
      return matchesBusinessRule && matchesKeyword;
    });
  });

  form = this.fb.nonNullable.group({
    messageText: ['', [Validators.required, Validators.minLength(3)]]
  });

  constructor() {
    this.realtimeWebSocketService.events$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((event) => this.handleRealtimeEvent(event));

    this.route.queryParamMap.subscribe((params) => {
      this.searchTerm.set(params.get('keyword') ?? '');
      this.load();
    });
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    const currentCompanyId = this.authService.currentUser()?.companyId;

    forkJoin({
      participants: this.buyerService.getMessageParticipants().pipe(catchError(() => of([] as BuyerMessageParticipant[]))),
      rfqs: this.buyerService.getRfqs({ page: 0, size: 200, sortBy: 'rfqId', direction: 'desc' }).pipe(catchError(() => of({ content: [] } as any))),
      contracts: this.buyerService.getContracts({ page: 0, size: 200, sortBy: 'contractId', direction: 'desc' }).pipe(catchError(() => of({ content: [] } as any))),
      collaborations: currentCompanyId
        ? this.buyerService.getCollaborationHubsByCompany(currentCompanyId).pipe(catchError(() => of([] as BuyerCollaborationHub[])))
        : of([] as BuyerCollaborationHub[]),
      manufacturers: this.buyerService.getCompaniesByType('MANUFACTURER', 0, 100).pipe(catchError(() => of({ content: [] } as any))),
      distributors: this.buyerService.getCompaniesByType('DISTRIBUTOR', 0, 100).pipe(catchError(() => of({ content: [] } as any))),
      designCompanies: this.buyerService.getCompaniesByType('DESIGN_HOUSE', 0, 100).pipe(catchError(() => of({ content: [] } as any))),
      users: this.buyerService.getUsers(0, 500, 'fullName,asc').pipe(catchError(() => of({ content: [] } as any)))
    }).subscribe({
      next: ({ participants, rfqs, contracts, collaborations, manufacturers, distributors, designCompanies, users }) => {
        const companies = [
          ...(manufacturers.content ?? []),
          ...(distributors.content ?? []),
          ...(designCompanies.content ?? [])
        ];
        this.rfqs.set(rfqs.content ?? []);
        this.contracts.set(contracts.content ?? []);
        this.collaborationHubs.set(collaborations ?? []);
        const merged = this.mergeParticipants(participants ?? [], companies, users.content ?? []);
        const eligibleCompanyIds = this.eligibleCompanyIds();
        const filtered = merged.filter((participant) => {
          const participantCompanyId = participant.companyId || participant.relatedEntityId;
          return !participantCompanyId || eligibleCompanyIds.has(participantCompanyId);
        });
        this.participants.set(filtered);
        const companyId = this.route.snapshot.queryParamMap.get('supplierId');
        const participantId = this.route.snapshot.queryParamMap.get('participantId');
        const match = this.filteredParticipantByQuery(filtered, participantId, companyId);
        if (match) {
          this.selectParticipant(match);
        } else if (!this.selectedParticipant() && filtered.length) {
          this.selectParticipant(filtered[0]);
        } else if (!filtered.length) {
          this.selectedParticipant.set(null);
          this.context.set(null);
          this.messages.set([]);
          this.documents.set([]);
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load conversations.');
        this.loading.set(false);
      }
    });
  }

  search(value: string) {
    this.searchTerm.set(value);
  }

  selectParticipant(participant: BuyerMessageParticipant) {
    this.selectedParticipant.set(participant);
    this.loadBootstrap(participant.userId);
  }

  loadBootstrap(participantId: string) {
    this.buyerService.getMessageBootstrap(participantId).subscribe({
      next: (bootstrap) => this.applyBootstrap(bootstrap),
      error: () => {
        const participant = this.selectedParticipant();
        this.context.set(participant ? {
          relatedEntityType: participant.relatedEntityType || 'COMPANY',
          relatedEntityId: participant.relatedEntityId || participant.companyId || participant.userId,
          relatedEntityName: participant.relatedEntityName || participant.companyName || participant.userName
        } : null);
        this.messages.set([]);
        this.documents.set([]);
      }
    });
  }

  applyBootstrap(bootstrap: BuyerMessageBootstrap) {
    this.selectedParticipant.set(bootstrap.participant);
    this.context.set(bootstrap.collaborationContext);
    this.messages.set(bootstrap.messages ?? []);

    const context = bootstrap.collaborationContext;
    if (!context?.relatedEntityType || !context?.relatedEntityId) {
      this.documents.set([]);
      return;
    }

    this.buyerService.getDocuments(context.relatedEntityType, context.relatedEntityId).subscribe({
      next: (docs) => this.documents.set(docs ?? []),
      error: () => this.documents.set([])
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedFile.set(input.files?.[0] ?? null);
  }

  send() {
    const user = this.authService.currentUser();
    const participant = this.selectedParticipant();
    const context = this.context();
    if (this.form.invalid || !user?.userId || !participant || !context) {
      this.form.markAllAsTouched();
      return;
    }

    this.sending.set(true);
    this.error.set(null);
    const file = this.selectedFile();
    const upload$: Observable<BuyerDocument | null> = file
      ? this.buyerService.uploadDocument(file, context.relatedEntityType, context.relatedEntityId, user.userId)
      : of(null);

    upload$.pipe(
      switchMap((document) => this.buyerService.sendMessage({
        senderId: user.userId,
        receiverId: participant.userId,
        relatedEntityType: context.relatedEntityType,
        relatedEntityId: context.relatedEntityId,
        messageText: this.form.controls.messageText.getRawValue(),
        attachmentName: document?.documentName,
        attachmentType: file?.type || document?.entityType,
        attachmentUrl: document ? this.documentMediaService.documentUrl(document.documentId) : undefined
      }))
    ).subscribe({
      next: () => {
        this.form.reset({ messageText: '' });
        this.selectedFile.set(null);
        this.loadBootstrap(participant.userId);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send message.');
        this.sending.set(false);
      },
      complete: () => this.sending.set(false)
    });
  }

  participantSubtitle(participant: BuyerMessageParticipant) {
    return participant.companyName || participant.relatedEntityName || participant.roleName || 'Live conversation';
  }

  conversationHeader() {
    const participant = this.selectedParticipant();
    const context = this.context();
    return {
      title: participant?.companyName || participant?.userName || 'Conversation',
      subtitle: [
        participant?.roleName,
        context?.relatedEntityName,
        context?.relatedEntityType
      ].filter(Boolean).join(' - ')
    };
  }

  isSent(message: BuyerMessage) {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  private filteredParticipantByQuery(participants: BuyerMessageParticipant[], participantId: string | null, companyId: string | null) {
    if (participantId) {
      return participants.find((participant) => participant.userId === participantId) ?? null;
    }
    if (companyId) {
      return participants.find((participant) => participant.companyId === companyId) ?? null;
    }
    return null;
  }

  private mergeParticipants(existing: BuyerMessageParticipant[], companies: BuyerCompany[], users: User[]) {
    const currentUserId = this.authService.currentUser()?.userId;
    const allowedCompanies = new Map(
      companies
        .filter((company) => ['MANUFACTURER', 'DISTRIBUTOR', 'DESIGN_HOUSE'].includes((company.companyType ?? '').toUpperCase()))
        .map((company) => [company.companyId, company])
    );
    const byUser = new Map(existing.map((participant) => [participant.userId, participant]));

    users
      .filter((user) => user.userId !== currentUserId && user.companyId && allowedCompanies.has(user.companyId))
      .forEach((user) => {
        if (byUser.has(user.userId)) {
          return;
        }
        const company = allowedCompanies.get(user.companyId);
        byUser.set(user.userId, {
          userId: user.userId,
          userName: user.fullName || user.email || company?.companyName || 'Partner',
          roleName: this.partnerRoleLabel(company?.companyType, user.roleName || user.role),
          companyId: user.companyId,
          companyName: company?.companyName || user.companyName,
          relatedEntityType: 'COMPANY',
          relatedEntityId: user.companyId,
          relatedEntityName: company?.companyName || user.companyName,
          existingConversation: false
        });
      });

    return [...byUser.values()].sort((a, b) => (a.companyName || a.userName).localeCompare(b.companyName || b.userName));
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }

  private handleRealtimeEvent(event: RealtimeEvent | null): void {
    if (!event || event.eventType !== 'chat') {
      return;
    }

    const participant = this.selectedParticipant();
    const context = this.context();
    if (!participant || !context) {
      return;
    }

    const matchesContext =
      (event.relatedEntityType || '').toUpperCase() === (context.relatedEntityType || '').toUpperCase() &&
      String(event.relatedEntityId || '') === String(context.relatedEntityId || '');

    const involvesParticipant = event.senderId === participant.userId || event.receiverId === participant.userId;

    if (matchesContext || involvesParticipant) {
      this.loadBootstrap(participant.userId);
    }
  }

  private partnerRoleLabel(companyType?: string, roleName?: string) {
    const type = (companyType ?? '').replace('_', ' ').toLowerCase();
    const label = type ? type.replace(/\b\w/g, (char) => char.toUpperCase()) : 'Partner';
    return roleName ? `${label} - ${roleName}` : label;
  }
}
