import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { DesignMessage, DesignMessageBootstrap, DesignMessageParticipant, DesignProject } from '../design.models';
import { DesignService } from '../design.service';

@Component({
  selector: 'app-project-coordinator-communications',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe],
  templateUrl: './project-coordinator-communications.component.html',
  styleUrls: ['./project-coordinator-communications.component.scss']
})
export class ProjectCoordinatorCommunicationsComponent implements OnDestroy {
  private readonly designService = inject(DesignService);
  private readonly authService = inject(AuthService);
  private readonly fb = inject(FormBuilder);

  loading = signal(false);
  sending = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  search = signal('');
  messages = signal<DesignMessage[]>([]);
  projects = signal<DesignProject[]>([]);
  directory = signal<DesignMessageParticipant[]>([]);
  activeBootstrap = signal<DesignMessageBootstrap | null>(null);
  activeContactId = signal<string | null>(null);
  lastUpdated = signal<Date | null>(null);
  private refreshTimer: ReturnType<typeof setInterval> | null = null;

  contacts = computed(() =>
    this.directory()
      .filter((contact) => this.isCommunicationPartner(contact))
      .map((contact) => ({
        ...contact,
        subtitle: contact.relatedEntityName || `${contact.relatedEntityType} ${contact.relatedEntityId}`
      }))
      .filter((contact) => !this.search() || `${contact.userName} ${contact.subtitle}`.toLowerCase().includes(this.search().toLowerCase()))
  );

  activeContact = computed(() => this.contacts().find((item) => item.userId === this.activeContactId()) ?? null);
  activeMessages = computed(() => this.activeBootstrap()?.messages ?? []);
  conversationCount = computed(() => this.contacts().length);
  unreadCount = computed(() => this.messages().filter((item) => item.receiverId === this.authService.currentUser()?.userId).length);
  engineerCount = computed(() => new Set(this.contacts().map((item) => item.userId)).size);
  discussionCount = computed(() => new Set(this.messages().map((item) => item.relatedEntityId).filter(Boolean)).size);

  form = this.fb.nonNullable.group({
    messageText: ['', Validators.required]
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
        const allowedContacts = this.contacts();
        const currentContactId = this.activeContactId();
        const nextContactId = allowedContacts.some((contact) => contact.userId === currentContactId)
          ? currentContactId
          : allowedContacts[0]?.userId ?? null;
        if (nextContactId) {
          this.selectContact(nextContactId);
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

  selectContact(userId: string) {
    if (!this.contacts().some((contact) => contact.userId === userId)) {
      this.error.set('Communication is restricted to buyer, design engineer, and coordinator contacts.');
      return;
    }
    this.activeContactId.set(userId);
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
    const activeId = this.activeContactId();
    const bootstrap = this.activeBootstrap();
    const relatedEntityId = bootstrap?.collaborationContext?.relatedEntityId || this.projects()[0]?.projectId;
    const relatedEntityType = bootstrap?.collaborationContext?.relatedEntityType || 'PROJECT';
    if (!user?.userId || !activeId || !relatedEntityId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const activeContact = this.contacts().find((contact) => contact.userId === activeId);
    if (!activeContact || !this.isCommunicationPartner(activeContact)) {
      this.error.set('Communication is restricted to buyer, manufacturer, design engineer, and coordinator contacts.');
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
        this.refreshActiveConversation();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to send message.');
        this.sending.set(false);
      }
    });
  }

  initials(value: string) {
    return (value || 'PC').split(/\s+/).filter(Boolean).slice(0, 2).map((part) => part[0]?.toUpperCase() ?? '').join('');
  }

  isSent(message: DesignMessage) {
    return message.senderId === this.authService.currentUser()?.userId;
  }

  trackByMessage(_: number, item: DesignMessage) {
    return item.messageId;
  }

  private refreshActiveConversation() {
    const activeId = this.activeContactId();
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

  private isCommunicationPartner(participant: Pick<DesignMessageParticipant, 'roleName' | 'relatedEntityType' | 'relatedEntityName' | 'companyName'>) {
    const role = this.normalizeRole(participant.roleName);
    const label = this.normalizeRole(participant.companyName || participant.relatedEntityName);
    return (role.includes('engineer') && role.includes('design'))
      || role.includes('buyer')
      || role.includes('manufacturer')
      || label.includes('buyer')
      || label.includes('customer')
      || label.includes('manufacturer')
      || role.includes('coordinator')
      || label.includes('project coordinator');
  }

  private normalizeRole(value?: string) {
    return (value || '').toLowerCase().replace(/[_-]+/g, ' ');
  }
}
