import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { resolveDefaultRouteForRole } from '../../../core/auth/role-routing.util';

@Component({
  selector: 'app-public-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './public-home.component.html',
  styleUrls: ['./public-home.component.scss']
})
export class PublicHomeComponent {
  private authService = inject(AuthService);
  private router = inject(Router);

  currentUser = this.authService.currentUser;

  ecosystemCards = [
    {
      title: 'Buyers',
      body: 'Source verified semiconductor components, compare suppliers, and manage RFQs from one workspace.'
    },
    {
      title: 'Design Firms',
      body: 'Coordinate architecture reviews, requirements, and design handoffs with secure collaboration tools.'
    },
    {
      title: 'Manufacturers',
      body: 'Review feasibility, track production status, and keep fabrication updates visible to every stakeholder.'
    },
    {
      title: 'Distributors',
      body: 'Share inventory availability, support alternate sourcing, and streamline logistics coordination.'
    }
  ];

  primaryAction = computed(() => this.currentUser() ? 'Open Workspace' : 'Get Started');
  secondaryAction = computed(() => this.currentUser() ? 'Go to Dashboard' : 'Access Platform');

  handlePrimaryAction() {
    if (this.currentUser()) {
      this.navigateToWorkspace();
      return;
    }

    this.router.navigate(['/auth/register']);
  }

  handleSecondaryAction() {
    if (this.currentUser()) {
      this.navigateToWorkspace();
      return;
    }

    this.router.navigate(['/auth/login']);
  }

  private navigateToWorkspace() {
    const user = this.currentUser();

    if (!user) {
      this.router.navigate(['/auth/login']);
      return;
    }

    const route = resolveDefaultRouteForRole(user.roleName || user.role, user.departmentName);
    this.router.navigate([route === '/' ? '/unauthorized' : route]);
  }
}
