import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignMessage, DesignMessageBootstrap, DesignMessageParticipant, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-design-engineer-communications',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './design-engineer-communications.component.html',
  styleUrls: ['./design-engineer-communications.component.scss']
})
export class DesignEngineerCommunicationsComponent implements OnDestroy {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  sending = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  messages = signal<DesignMessage[]>([]);
  projects = signal<DesignProject[]>([]);
  directory = signal<DesignMessageParticipant[]>([]);
  activeBootstrap = signal<DesignMessageBootstrap | null>(null);
  activeParticipantId = signal<string | null>(null);
  lastUpdated = signal<Date | null>(null);
  private refreshTimer: ReturnType<typeof setInterval> | null = null;

  participants = computed(() =>
    this.directory()
      .filter((participant) => this.isCommunicationPartner(participant))
      .map((participant) => ({
        ...participant,
        subtitle: participant.relatedEntityName || `${participant.relatedEntityType} ${participant.relatedEntityId}`
      }))
  );

  activeParticipant = computed(() => this.participants().find((item) => item.userId === this.activeParticipantId()) ?? null);
  filteredMessages = computed(() => this.activeBootstrap()?.messages ?? []);

  conversationCount = computed(() => this.participants().length);
  unreadCount = computed(() => this.messages().filter((item) => item.receiverId === this.authService.currentUser()?.userId).length);
  coordinatorCount = computed(() => new Set(this.participants().map((item) => item.userId)).size);
  discussionCount = computed(() => new Set(this.messages().map((item) => item.relatedEntityId).filter(Boolean)).size);

  form = this.fb.nonNullable.group({
    messageText: ['', [Validators.required, Validators.minLength(1)]]
  });

  constructor() {
    this.load();
    this.refreshTimer = setInterval(() => this.refreshActiveConversation(), 3000);
  }

  ngOnDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
    }
  }

  load() {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      messages: this.designService.getMessages(0, 50),
      projects: this.designService.getProjects({ page: 0, size: 10, sortBy: 'projectId', direction: 'desc' }),
      participants: this.designService.getMessageParticipants()
    }).subscribe({
      next: ({ messages, projects, participants }) => {
        this.messages.set(messages.content ?? []);
        this.projects.set(projects.content ?? []);
        this.directory.set(participants ?? []);
        const allowedParticipants = this.participants();
        const currentParticipantId = this.activeParticipantId();
        const nextParticipantId = allowedParticipants.some((participant) => participant.userId === currentParticipantId)
          ? currentParticipantId
          : allowedParticipants[0]?.userId ?? null;
        if (nextParticipantId) {
          this.selectParticipant(nextParticipantId);
        } else {
          this.activeBootstrap.set(null);
        }
        this.lastUpdated.set(new Date());
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load communications.');
        this.loading.set(false);
      }
    });
  }

  selectParticipant(userId: string) {
    if (!this.participants().some((participant) => participant.userId === userId)) {
      this.error.set('Communication is restricted to buyer, manufacturer, coordinator, and design contacts.');
      return;
    }
    this.activeParticipantId.set(userId);
    this.designService.getMessageBootstrap(userId).subscribe({
      next: (bootstrap) => {
        this.activeBootstrap.set(bootstrap);
        this.lastUpdated.set(new Date());
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load conversation context.');
        this.activeBootstrap.set(null);
      }
    });
  }

  sendMessage() {
    const user = this.authService.currentUser();
    const activeParticipant = this.activeParticipant();
    if (!user?.userId || !activeParticipant || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    if (!this.isCommunicationPartner(activeParticipant)) {
      this.error.set('Communication is restricted to buyer, manufacturer, coordinator, and design contacts.');
      return;
    }

    const bootstrap = this.activeBootstrap();
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || this.projects()[0]?.projectId;
    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || 'PROJECT';

    if (!relatedEntityId) {
      this.error.set('A related design project is required before sending a live message.');
      return;
    }

    this.sending.set(true);
    this.designService.sendMessage({
      senderId: user.userId,
      receiverId: activeParticipant.userId,
      relatedEntityType,
      relatedEntityId,
      messageText: this.form.getRawValue().messageText
    }).subscribe({
      next: () => {
        this.success.set('Message sent successfully.');
        this.form.reset({ messageText: '' });
        this.sending.set(false);
        this.refreshActiveConversation();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send message.');
        this.sending.set(false);
      }
    });
  }

  isSent(message: DesignMessage) {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  initials(name: string) {
    return (name || 'DE')
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((part) => part[0]?.toUpperCase() ?? '')
      .join('');
  }

  trackByMessage(_: number, item: DesignMessage) {
    return item.messageId;
  }

  private refreshActiveConversation() {
    const activeId = this.activeParticipantId();
    if (!activeId || this.sending()) {
      return;
    }

    forkJoin({
      messages: this.designService.getMessages(0, 50),
      bootstrap: this.designService.getMessageBootstrap(activeId)
    }).subscribe({
      next: ({ messages, bootstrap }) => {
        this.messages.set(messages.content ?? []);
        this.activeBootstrap.set(bootstrap);
        this.lastUpdated.set(new Date());
      },
      error: () => {
        // Keep the current visible thread during transient polling failures.
      }
    });
  }

  private isCommunicationPartner(participant: Pick<DesignMessageParticipant, 'roleName' | 'companyName' | 'relatedEntityName'>) {
    const role = this.normalizeRole(participant.roleName);
    const label = this.normalizeRole(participant.companyName || participant.relatedEntityName);
    return role.includes('coordinator')
      || role.includes('engineer')
      || role.includes('design')
      || role.includes('manufacturer')
      || role.includes('buyer')
      || label.includes('manufacturer')
      || label.includes('buyer');
  }

  private normalizeRole(value?: string) {
    return (value || '').toLowerCase().replace(/[_-]+/g, ' ');
  }
}
