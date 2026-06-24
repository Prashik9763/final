import { CommonModule, DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../core/auth/auth.service';
import { RealtimeEvent, RealtimeWebSocketService } from '../../../core/services/realtime-websocket.service';
import {
  ManufacturerCollaborationHub,
  ManufacturerDocument,
  ManufacturerMessage,
  ManufacturerMessageBootstrap,
  ManufacturerMessageParticipant
} from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

interface CollaborationRequest {
  collaborationId: string;
  projectId: string;
  partner: string;
  project: string;
  ndaStatus: string;
  files: string[];
  productionStatus: 'In Review' | 'Accepted' | 'Rejected';
  notes?: string;
}

interface CollaborationUpdate {
  title: string;
  description: string;
  timestamp: string;
}

@Component({
  selector: 'app-manufacturer-collaboration',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './manufacturer-collaboration.component.html',
  styleUrls: ['./manufacturer-collaboration.component.scss']
})
export class ManufacturerCollaborationComponent {
  private fb = inject(FormBuilder);
  private manufacturerService = inject(ManufacturerService);
  private authService = inject(AuthService);
  private realtimeWebSocketService = inject(RealtimeWebSocketService);
  private destroyRef = inject(DestroyRef);

  requestRows = signal<CollaborationRequest[]>([]);
  updates = signal<CollaborationUpdate[]>([]);
  collaborationHubs = signal<ManufacturerCollaborationHub[]>([]);
  participants = signal<ManufacturerMessageParticipant[]>([]);
  activeParticipantId = signal<string | null>(null);
  activeBootstrap = signal<ManufacturerMessageBootstrap | null>(null);
  selectedRequest = signal<CollaborationRequest | null>(null);
  requestPopupOpen = signal(false);
  communicationPopupOpen = signal(false);
  messages = signal<ManufacturerMessage[]>([]);
  documents = signal<ManufacturerDocument[]>([]);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  loading = signal(false);
  chatLoading = signal(false);
  sending = signal(false);

  stats = computed(() => {
    const rows = this.requestRows();
    return {
      incoming: rows.length,
      accepted: rows.filter((row) => row.productionStatus === 'Accepted').length,
      running: this.updates().filter((item) => item.description.toLowerCase().includes('started') || item.description.toLowerCase().includes('initiated')).length,
      delayed: this.updates().filter((item) => item.description.toLowerCase().includes('awaiting') || item.description.toLowerCase().includes('delay')).length
    };
  });

  participantRows = computed(() => {
    const activeProjectIds = new Set(
      this.collaborationHubs()
        .filter((hub) => this.canOpenChat(hub))
        .map((hub) => hub.projectId)
    );

    return this.participants()
      .filter((participant) => {
        if (!['PROJECT', 'CONTRACT'].includes((participant.relatedEntityType || '').toUpperCase())) {
          return false;
        }
        return !participant.relatedEntityId || activeProjectIds.has(participant.relatedEntityId);
      })
      .map((participant) => ({
        ...participant,
        subtitle: participant.relatedEntityName || `${participant.relatedEntityType} ${participant.relatedEntityId}`
      }));
  });

  activeParticipant = computed(() => this.participantRows().find((item) => item.userId === this.activeParticipantId()) ?? null);
  selectedChatMessages = computed(() => this.activeBootstrap()?.messages ?? []);

  form = this.fb.nonNullable.group({
    messageText: ['', [Validators.required, Validators.minLength(1)]]
  });

  constructor() {
    this.realtimeWebSocketService.events$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((event) => this.handleRealtimeEvent(event));

    this.loadPage();
  }

  loadPage(): void {
    const companyId = this.authService.currentUser()?.companyId;
    this.loading.set(true);

    const messages$ = this.manufacturerService.getMessages(0, 50);
    const participants$ = this.manufacturerService.getMessageParticipants();

    if (companyId) {
      forkJoin({
        rows: this.manufacturerService.getCollaborationHubsByCompany(companyId),
        messages: messages$,
        participants: participants$
      }).subscribe({
      next: ({ rows, messages, participants }) => {
          const mappedRows = rows.map((row) => this.mapCollaborationRow(row));
          this.requestRows.set(mappedRows);
          this.updates.set(
            mappedRows
              .filter((row) => !!row.notes)
              .map((row) => ({
                title: row.project,
                description: row.notes ?? '',
                timestamp: row.productionStatus
              }))
          );
          this.messages.set(messages.content ?? []);
          this.participants.set(participants ?? []);
          this.collaborationHubs.set(rows ?? []);
          this.ensureActiveParticipant();
          this.loading.set(false);
        },
        error: (err) => {
          this.error.set(err.message || 'Failed to load collaboration data.');
          this.loading.set(false);
        }
      });
      return;
    }

    forkJoin({
      messages: messages$,
      participants: participants$
    }).subscribe({
      next: ({ messages, participants }) => {
        this.messages.set(messages.content ?? []);
        this.participants.set(participants ?? []);
        this.collaborationHubs.set([]);
        this.ensureActiveParticipant();
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load collaboration data.');
        this.loading.set(false);
      }
    });
  }

  openRequestPopup(request: CollaborationRequest): void {
    this.selectedRequest.set(request);
    this.requestPopupOpen.set(true);
  }

  closeRequestPopup(): void {
    this.requestPopupOpen.set(false);
  }

  approveProposal(): void {
    this.updateSelectedRequest('Accepted');
  }

  rejectProposal(): void {
    this.updateSelectedRequest('Rejected');
  }

  openCommunicationPopup(): void {
    this.communicationPopupOpen.set(true);
    this.ensureActiveParticipant();
  }

  openCommunicationForRequest(request: CollaborationRequest): void {
    const participant = this.participantRows().find((item) => item.relatedEntityId === request.projectId);
    if (participant) {
      this.selectParticipant(participant.userId);
    }
    this.communicationPopupOpen.set(true);
  }

  closeCommunicationPopup(): void {
    this.communicationPopupOpen.set(false);
  }

  selectParticipant(participantId: string): void {
    this.activeParticipantId.set(participantId);
    this.loadActiveConversation(participantId);
  }

  sendMessage(): void {
    const user = this.authService.currentUser();
    const activeParticipant = this.activeParticipant();
    const bootstrap = this.activeBootstrap();
    if (!user?.userId || this.form.invalid || !activeParticipant) {
      this.form.markAllAsTouched();
      return;
    }

    const messageText = this.form.getRawValue().messageText.trim();
    if (!messageText) {
      return;
    }

    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || activeParticipant.relatedEntityType;
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || activeParticipant.relatedEntityId;
    if (!relatedEntityType || !relatedEntityId) {
      this.error.set('A live collaboration context is required before sending a message.');
      return;
    }

    this.sending.set(true);
    this.manufacturerService.sendMessage({
      senderId: user.userId,
      receiverId: activeParticipant.userId,
      relatedEntityType,
      relatedEntityId,
      messageText
    }).subscribe({
      next: () => {
        this.success.set('Message sent successfully.');
        this.form.reset({ messageText: '' });
        this.sending.set(false);
        this.loadPage();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send message.');
        this.sending.set(false);
      }
    });

    this.manufacturerService.getDocuments(relatedEntityType, relatedEntityId).subscribe({
      next: (documents) => this.documents.set(documents),
      error: () => this.documents.set([])
    });
  }

  private updateSelectedRequest(status: CollaborationRequest['productionStatus']): void {
    const request = this.selectedRequest();
    if (!request) {
      return;
    }

    this.manufacturerService.updateCollaborationHub(request.collaborationId, {
      collaborationStatus: status
    }).subscribe({
      next: () => {
        this.success.set(`Designer collaboration request ${status.toLowerCase()}.`);
        this.closeRequestPopup();
        this.loadPage();
      },
      error: (err) => this.error.set(err.message || 'Failed to update collaboration request.')
    });
  }

  private ensureActiveParticipant(): void {
    const participantId = this.activeParticipantId() ?? this.participantRows()[0]?.userId ?? null;
    if (participantId) {
      this.selectParticipant(participantId);
    } else {
      this.activeParticipantId.set(null);
      this.activeBootstrap.set(null);
      this.documents.set([]);
    }
  }

  private loadActiveConversation(participantId: string): void {
    this.chatLoading.set(true);
    this.manufacturerService.getMessageBootstrap(participantId).subscribe({
      next: (bootstrap) => {
        this.activeBootstrap.set(bootstrap);
        const context = bootstrap.collaborationContext;
        if (context?.relatedEntityType && context.relatedEntityId) {
          this.manufacturerService.getDocuments(context.relatedEntityType, context.relatedEntityId).subscribe({
            next: (documents) => this.documents.set(documents),
            error: () => this.documents.set([])
          });
        } else {
          this.documents.set([]);
        }
        this.chatLoading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load live conversation.');
        this.activeBootstrap.set(null);
        this.documents.set([]);
        this.chatLoading.set(false);
      }
    });
  }

  isSent(message: ManufacturerMessage): boolean {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  initials(name: string | null | undefined): string {
    return (name || 'U')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join('');
  }

  trackByMessage(_: number, item: ManufacturerMessage): string {
    return item.messageId;
  }

  private mapCollaborationRow(row: ManufacturerCollaborationHub): CollaborationRequest {
    return {
      collaborationId: row.collaborationId,
      projectId: row.projectId,
      partner: 'Project Collaboration',
      project: row.projectName || row.projectId,
      ndaStatus: row.ndaStatus || 'Pending',
      files: row.secureFilePath ? [row.secureFilePath] : [],
      productionStatus: this.toLegacyCollaborationStatus(row.collaborationStatus),
      notes: row.communicationNotes
    };
  }

  private toLegacyCollaborationStatus(status: string | null | undefined): CollaborationRequest['productionStatus'] {
    const normalized = status?.toUpperCase() ?? '';
    if (normalized.includes('ACCEPT')) {
      return 'Accepted';
    }

    if (normalized.includes('REJECT')) {
      return 'Rejected';
    }

    return 'In Review';
  }

  private normalizeStatus(value: string | null | undefined): string {
    return (value ?? '').trim().toUpperCase();
  }

  canChatRequest(request: CollaborationRequest): boolean {
    const status = this.normalizeStatus(request.productionStatus);
    const ndaStatus = this.normalizeStatus(request.ndaStatus);
    return ['ACCEPTED', 'ACTIVE', 'COMPLETED', 'APPROVED', 'NDA_SIGNED'].some((value) => status.includes(value)) &&
      ['SIGNED', 'APPROVED'].some((value) => ndaStatus.includes(value));
  }

  private canOpenChat(hub: ManufacturerCollaborationHub): boolean {
    const collaborationStatus = this.normalizeStatus(hub.collaborationStatus);
    const ndaStatus = this.normalizeStatus(hub.ndaStatus);
    const isApprovedFlow = ['ACTIVE', 'COMPLETED', 'ACCEPTED', 'PROPOSAL_APPROVED', 'NDA_SIGNED'].some((value) =>
      collaborationStatus.includes(value)
    );
    return isApprovedFlow && ['SIGNED', 'APPROVED'].some((value) => ndaStatus.includes(value));
  }

  private handleRealtimeEvent(event: RealtimeEvent | null): void {
    if (!event || event.eventType !== 'chat') {
      return;
    }

    const activeParticipant = this.activeParticipant();
    const bootstrap = this.activeBootstrap();
    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || activeParticipant?.relatedEntityType;
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || activeParticipant?.relatedEntityId;

    if (!relatedEntityType || !relatedEntityId) {
      return;
    }

    const matchesContext =
      (event.relatedEntityType || '').toUpperCase() === relatedEntityType.toUpperCase() &&
      String(event.relatedEntityId || '') === String(relatedEntityId || '');

    const involvesParticipant =
      activeParticipant && (event.senderId === activeParticipant.userId || event.receiverId === activeParticipant.userId);

    if (matchesContext || involvesParticipant) {
      this.loadPage();
      if (activeParticipant) {
        this.selectParticipant(activeParticipant.userId);
      }
    }
  }
}
