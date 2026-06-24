import { CommonModule, DatePipe } from '@angular/common';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../core/auth/auth.service';
import { RealtimeEvent, RealtimeWebSocketService } from '../../../core/services/realtime-websocket.service';
import { DesignCollaborationHub, DesignMessage, DesignMessageBootstrap, DesignMessageParticipant, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-management-communications',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './design-management-communications.component.html',
  styleUrls: ['./design-management-communications.component.scss']
})
export class DesignManagementCommunicationsComponent {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly realtimeWebSocketService = inject(RealtimeWebSocketService);
  private readonly destroyRef = inject(DestroyRef);

  loading = signal(false);
  sending = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  search = signal('');
  messages = signal<DesignMessage[]>([]);
  projects = signal<DesignProject[]>([]);
  collaborationHubs = signal<DesignCollaborationHub[]>([]);
  directory = signal<DesignMessageParticipant[]>([]);
  activeBootstrap = signal<DesignMessageBootstrap | null>(null);
  activeContactId = signal<string | null>(null);

  contacts = computed(() =>
    this.directory()
      .filter((contact) => this.isCommunicationEnabled(contact))
      .map((contact) => ({
        ...contact,
        subtitle: contact.relatedEntityName || `${contact.relatedEntityType} ${contact.relatedEntityId}`
      }))
      .filter((contact) => !this.search() || `${contact.userName} ${contact.subtitle}`.toLowerCase().includes(this.search().toLowerCase()))
  );

  activeMessages = computed(() => this.activeBootstrap()?.messages ?? []);
  activeContact = computed(() => this.contacts().find((contact) => contact.userId === this.activeContactId()) ?? this.activeBootstrap()?.participant ?? null);
  activeContext = computed(() => this.activeBootstrap()?.collaborationContext ?? null);

  totalMessages = computed(() => this.messages().length);
  unreadMessages = computed(() => this.messages().filter((message) => message.receiverId === this.authService.currentUser()?.userId).length);
  activeChannels = computed(() => this.contacts().length);
  scheduledMeetings = computed(() => new Set(this.messages().map((message) => message.relatedEntityId).filter(Boolean)).size);

  form = this.fb.nonNullable.group({
    messageText: ['', Validators.required]
  });

  constructor() {
    this.realtimeWebSocketService.events$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((event) => this.handleRealtimeEvent(event));

    this.load();
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    const companyId = this.authService.currentUser()?.companyId;
    forkJoin({
      messages: this.designService.getMessages(0, 50),
      projects: this.designService.getProjects({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc' }),
      participants: this.designService.getMessageParticipants(),
      collaborationHubs: companyId
        ? this.designService.getCollaborationHubsByCompany(companyId)
        : of([] as DesignCollaborationHub[])
    }).subscribe({
      next: ({ messages, projects, participants, collaborationHubs }) => {
        this.messages.set(messages.content ?? []);
        this.projects.set(projects.content ?? []);
        this.collaborationHubs.set(collaborationHubs ?? []);
        this.directory.set(participants ?? []);
        const nextContactId = this.activeContactId() ?? this.contacts()[0]?.userId ?? null;
        if (nextContactId) {
          this.selectContact(nextContactId);
        } else {
          this.activeContactId.set(null);
          this.activeBootstrap.set(null);
        }
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load communications.');
        this.loading.set(false);
      }
    });
  }

  selectContact(userId: string) {
    this.activeContactId.set(userId);
    this.designService.getMessageBootstrap(userId).subscribe({
      next: (bootstrap) => this.activeBootstrap.set(bootstrap),
      error: (err) => {
        this.error.set(err.message || 'Failed to load conversation context.');
        this.activeBootstrap.set(null);
      }
    });
  }

  sendMessage() {
    const user = this.authService.currentUser();
    const activeId = this.activeContactId();
    const bootstrap = this.activeBootstrap();
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || this.projects()[0]?.projectId;
    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || 'PROJECT';
    if (!user?.userId || !activeId || !relatedEntityId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.sending.set(true);
    this.designService.sendMessage({
      senderId: user.userId,
      receiverId: activeId,
      relatedEntityType,
      relatedEntityId,
      messageText: this.form.getRawValue().messageText
    }).subscribe({
      next: () => {
        this.success.set('Message sent successfully.');
        this.form.reset({ messageText: '' });
        this.sending.set(false);
        this.load();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send message.');
        this.sending.set(false);
      }
    });
  }

  initials(value: string) {
    return (value || 'DM').split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]?.toUpperCase() ?? '').join('');
  }

  isSent(message: DesignMessage) {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  private isCommunicationEnabled(contact: DesignMessageParticipant): boolean {
    if ((contact.relatedEntityType || '').toUpperCase() !== 'PROJECT') {
      return false;
    }

    const project = this.projects().find((item) => item.projectId === contact.relatedEntityId);
    const collaboration = this.collaborationHubs().find((item) => item.projectId === contact.relatedEntityId);
    return this.isActiveProject(project?.projectStatus) && this.isActiveCollaboration(collaboration);
  }

  private isActiveProject(status?: string) {
    return this.normalize(status) === 'ACTIVE';
  }

  private isActiveCollaboration(collaboration?: DesignCollaborationHub) {
    return Boolean(
      collaboration &&
      ['ACTIVE', 'COMPLETED'].includes(this.normalize(collaboration.collaborationStatus)) &&
      ['SIGNED', 'APPROVED'].includes(this.normalize(collaboration.ndaStatus))
    );
  }

  private normalize(value?: string | null) {
    return (value ?? '').trim().toUpperCase();
  }

  private handleRealtimeEvent(event: RealtimeEvent | null): void {
    if (!event || event.eventType !== 'chat') {
      return;
    }

    const activeContact = this.activeContact();
    const bootstrap = this.activeBootstrap();
    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || activeContact?.relatedEntityType;
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || activeContact?.relatedEntityId;

    if (!relatedEntityType || !relatedEntityId) {
      return;
    }

    const matchesContext =
      (event.relatedEntityType || '').toUpperCase() === relatedEntityType.toUpperCase() &&
      String(event.relatedEntityId || '') === String(relatedEntityId || '');

    const involvesContact = activeContact && (event.senderId === activeContact.userId || event.receiverId === activeContact.userId);

    if (matchesContext || involvesContact) {
      this.load();
      if (activeContact) {
        this.selectContact(activeContact.userId);
      }
    }
  }
}
