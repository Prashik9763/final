import { CommonModule, DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { BuyerDocument, BuyerCollaborationHub, BuyerProjectDetail, BuyerProposal } from '../buyer.models';
import { BuyerService } from '../buyer.service';

interface WorkflowStage {
  key: string;
  label: string;
  tone: 'completed' | 'active' | 'pending';
}

@Component({
  selector: 'app-buyer-proposal-response',
  standalone: true,
  imports: [CommonModule, RouterLink, DatePipe],
  templateUrl: './buyer-proposal-response.component.html',
  styleUrls: ['./buyer-proposal-response.component.scss']
})
export class BuyerProposalResponseComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly buyerService = inject(BuyerService);
  private readonly authService = inject(AuthService);

  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  project = signal<BuyerProjectDetail | null>(null);
  collaboration = signal<BuyerCollaborationHub | null>(null);
  proposal = signal<BuyerProposal | null>(null);
  projectDocuments = signal<BuyerDocument[]>([]);
  proposalDocuments = signal<BuyerDocument[]>([]);

  workflowStages = computed<WorkflowStage[]>(() => {
    const status = this.workflowStatus();
    const order = [
      'REQUEST_SENT',
      'PROPOSAL_RECEIVED',
      'PROPOSAL_APPROVED',
      'NDA_SIGNED',
      'HOLD',
      'FINAL_APPROVAL_PENDING',
      'ACTIVE'
    ];

    const currentIndex = Math.max(order.indexOf(status), 0);
    return order.map((key, index) => ({
      key,
      label: this.stageLabel(key),
      tone: index < currentIndex ? 'completed' : index === currentIndex ? 'active' : 'pending'
    }));
  });

  constructor() {
    const projectId = this.route.snapshot.paramMap.get('projectId');
    if (!projectId) {
      this.error.set('Project id is missing.');
      return;
    }
    this.load(projectId);
  }

  load(projectId: string) {
    const companyId = this.authService.currentUser()?.companyId;
    if (!companyId) {
      this.error.set('Missing buyer company context.');
      return;
    }

    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      project: this.buyerService.getProjectById(projectId),
      collaborations: this.buyerService.getCollaborationHubsByCompany(companyId)
    }).subscribe({
      next: ({ project, collaborations }) => {
        const collaboration = collaborations.find((item) => item.projectId === projectId) ?? null;
        this.project.set(project);
        this.collaboration.set(collaboration);

        if (project.proposalId) {
          this.buyerService.getProposalById(project.proposalId).subscribe({
            next: (proposal) => {
              this.proposal.set(proposal);
              this.loadDocuments(projectId, proposal.proposalId);
            },
            error: () => this.proposal.set(null)
          });
        } else {
          this.proposal.set(null);
          this.loadDocuments(projectId);
        }

        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load proposal response.');
        this.loading.set(false);
      }
    });
  }

  approveProposal() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'PROPOSAL_APPROVED',
      ndaStatus: 'PENDING'
    }, 'Proposal approved. NDA is now available.');
  }

  rejectProposal() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'PROPOSAL_REJECTED'
    }, 'Proposal rejected and the request is closed.');
  }

  signNda() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'ACTIVE',
      ndaStatus: 'SIGNED'
    }, 'NDA signed successfully.');
  }

  moveToHold() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'HOLD'
    }, 'Project moved to HOLD for execution.');
  }

  requestChanges() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'FINAL_APPROVAL_PENDING'
    }, 'Changes requested. Design team can revise the deliverables.');
  }

  finalApprove() {
    const collaboration = this.collaboration();
    if (!collaboration) return;
    this.saveStatus(collaboration.collaborationId, {
      collaborationStatus: 'ACTIVE'
    }, 'Final approval granted. The workflow is now active.');
  }

  canShowNda() {
    return this.normalizeStatus(this.collaboration()?.collaborationStatus).includes('PROPOSAL_APPROVED')
      || this.normalizeStatus(this.collaboration()?.ndaStatus).includes('PENDING')
      || this.normalizeStatus(this.collaboration()?.ndaStatus).includes('SIGNED');
  }

  canApproveProposal() {
    return !this.normalizeStatus(this.collaboration()?.collaborationStatus).includes('REJECTED')
      && !this.normalizeStatus(this.collaboration()?.collaborationStatus).includes('APPROVED')
      && !this.normalizeStatus(this.collaboration()?.collaborationStatus).includes('ACTIVE');
  }

  canChat() {
    const collaboration = this.collaboration();
    const status = this.normalizeStatus(collaboration?.collaborationStatus);
    const ndaStatus = this.normalizeStatus(collaboration?.ndaStatus);
    return !!collaboration?.manufacturerCompanyId && (
      status.includes('ACTIVE') ||
      status.includes('APPROVED') ||
      ndaStatus.includes('SIGNED') ||
      ndaStatus.includes('APPROVED')
    );
  }

  workflowStatus(): string {
    const collaboration = this.collaboration();
    if (!collaboration) return 'REQUEST_SENT';
    const status = this.normalizeStatus(collaboration.collaborationStatus);
    if (status.includes('REJECTED')) return 'PROPOSAL_REJECTED';
    if (status.includes('PROPOSAL_APPROVED')) return 'PROPOSAL_APPROVED';
    if (status.includes('NDA_SIGNED')) return 'NDA_SIGNED';
    if (status.includes('HOLD')) return 'HOLD';
    if (status.includes('FINAL_APPROVAL_PENDING')) return 'FINAL_APPROVAL_PENDING';
    if (status.includes('ACTIVE')) return 'ACTIVE';
    return 'REQUEST_SENT';
  }

  statusTone(step: WorkflowStage['tone']) {
    return step;
  }

  stageLabel(stage: string) {
    const labels: Record<string, string> = {
      REQUEST_SENT: 'Request Sent',
      PROPOSAL_RECEIVED: 'Proposal Received',
      PROPOSAL_APPROVED: 'Proposal Approved',
      PROPOSAL_REJECTED: 'Proposal Rejected',
      NDA_SIGNED: 'NDA Signed',
      HOLD: 'On Hold',
      FINAL_APPROVAL_PENDING: 'Final Review',
      ACTIVE: 'Active'
    };
    return labels[stage] || stage;
  }

  badgeClass(value: string) {
    return this.normalizeStatus(value).toLowerCase().replace(/[^a-z0-9]+/g, '-');
  }

  private loadDocuments(projectId: string, proposalId?: string) {
    this.buyerService.getDocuments('PROJECT', projectId).subscribe({
      next: (docs) => this.projectDocuments.set(docs ?? []),
      error: () => this.projectDocuments.set([])
    });

    if (proposalId) {
      this.buyerService.getDocuments('PROPOSAL', proposalId).subscribe({
        next: (docs) => this.proposalDocuments.set(docs ?? []),
        error: () => this.proposalDocuments.set([])
      });
    } else {
      this.proposalDocuments.set([]);
    }
  }

  private saveStatus(collaborationId: string, payload: Partial<BuyerCollaborationHub>, message: string) {
    this.saving.set(true);
    this.buyerService.updateCollaborationHub(collaborationId, payload).subscribe({
      next: (item) => {
        this.collaboration.set(item);
        this.success.set(message);
        this.saving.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to update workflow status.');
        this.saving.set(false);
      }
    });
  }

  private normalizeStatus(status: string | null | undefined) {
    return (status ?? '').trim().toUpperCase();
  }
}

