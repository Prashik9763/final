import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    loadComponent: () => import('./features/public/public-home/public-home.component').then(m => m.PublicHomeComponent)
  },
  {
    path: 'home',
    loadComponent: () => import('./features/public/public-home/public-home.component').then(m => m.PublicHomeComponent)
  },
  {
    path: 'auth/login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'auth/register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'auth/forgot-password',
    loadComponent: () => import('./features/auth/forgot-password/forgot-password.component').then(m => m.ForgotPasswordComponent)
  },
  {
    path: 'auth/reset-password',
    loadComponent: () => import('./features/auth/reset-password/reset-password.component').then(m => m.ResetPasswordComponent)
  },
  {
    path: 'unauthorized',
    loadComponent: () => import('./shared/components/unauthorized/unauthorized.component').then(m => m.UnauthorizedComponent)
  },
  {
    path: '',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () => import('./shared/layouts/marketplace-layout/marketplace-layout.component').then(m => m.MarketplaceLayoutComponent),
        children: [
          {
            path: 'buyer/marketplace',
            loadComponent: () => import('./features/buyer/marketplace/buyer-marketplace.component').then(m => m.BuyerMarketplaceComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/cart',
            loadComponent: () => import('./features/buyer/cart/buyer-cart.component').then(m => m.BuyerCartComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/wishlist',
            redirectTo: 'buyer/cart',
            pathMatch: 'full'
          }
        ]
      },
      {
        path: '',
        loadComponent: () => import('./shared/layouts/main-layout/main-layout.component').then(m => m.MainLayoutComponent),
        children: [
          {
            path: 'buyer/dashboard',
            loadComponent: () => import('./features/buyer/dashboard/buyer-dashboard.component').then(m => m.BuyerDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/requirements',
            loadComponent: () => import('./features/buyer/requirements/buyer-requirements.component').then(m => m.BuyerRequirementsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/requirements/create',
            loadComponent: () => import('./features/buyer/requirements/buyer-requirements.component').then(m => m.BuyerRequirementsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/requirements/history',
            loadComponent: () => import('./features/buyer/requirements/buyer-requirements.component').then(m => m.BuyerRequirementsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/requirements/:requirementId/edit',
            loadComponent: () => import('./features/buyer/requirements/buyer-requirements.component').then(m => m.BuyerRequirementsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/requirements/:requirementId',
            loadComponent: () => import('./features/buyer/requirement-detail/buyer-requirement-detail.component').then(m => m.BuyerRequirementDetailComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/rfqs',
            loadComponent: () => import('./features/buyer/rfqs/buyer-rfqs.component').then(m => m.BuyerRfqsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/rfqs/create',
            loadComponent: () => import('./features/buyer/rfqs/buyer-rfqs.component').then(m => m.BuyerRfqsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/rfqs/history',
            loadComponent: () => import('./features/buyer/rfqs/buyer-rfqs.component').then(m => m.BuyerRfqsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/rfqs/:rfqId/edit',
            loadComponent: () => import('./features/buyer/rfqs/buyer-rfqs.component').then(m => m.BuyerRfqsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/rfqs/:rfqId',
            loadComponent: () => import('./features/buyer/rfq-detail/buyer-rfq-detail.component').then(m => m.BuyerRfqDetailComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/contracts',
            loadComponent: () => import('./features/buyer/contracts/buyer-contracts.component').then(m => m.BuyerContractsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/orders/history',
            loadComponent: () => import('./features/buyer/orders/buyer-orders.component').then(m => m.BuyerOrdersComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/custom-design',
            loadComponent: () => import('./features/buyer/custom-design/buyer-custom-design.component').then(m => m.BuyerCustomDesignComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/proposals',
            loadComponent: () => import('./features/buyer/custom-design/buyer-proposals.component').then(m => m.BuyerProposalsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/custom-design/:projectId',
            loadComponent: () => import('./features/buyer/custom-design/buyer-custom-design-detail.component').then(m => m.BuyerCustomDesignDetailComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/proposals/:projectId',
            loadComponent: () => import('./features/buyer/custom-design/buyer-proposal-response.component').then(m => m.BuyerProposalResponseComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/feasibility',
            loadComponent: () => import('./features/buyer/feasibility-review/buyer-feasibility-review.component').then(m => m.BuyerFeasibilityReviewComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/communication',
            loadComponent: () => import('./features/buyer/collaboration/buyer-collaboration.component').then(m => m.BuyerCollaborationComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/collaboration',
            redirectTo: 'buyer/communication',
            pathMatch: 'full'
          },
          {
            path: 'buyer/notifications',
            loadComponent: () => import('./features/buyer/notifications/buyer-notifications.component').then(m => m.BuyerNotificationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/settings',
            loadComponent: () => import('./features/buyer/settings/buyer-settings.component').then(m => m.BuyerSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/quotations',
            loadComponent: () => import('./features/buyer/quotations/buyer-quotations.component').then(m => m.BuyerQuotationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/quotations/compare',
            loadComponent: () => import('./features/buyer/compare-quotes/buyer-compare-quotes.component').then(m => m.BuyerCompareQuotesComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/quotations/:quotationId',
            loadComponent: () => import('./features/buyer/quotations/buyer-quotation-detail.component').then(m => m.BuyerQuotationDetailComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/suppliers',
            redirectTo: 'buyer/marketplace',
            pathMatch: 'full'
          },
          {
            path: 'buyer/suppliers/:companyId',
            redirectTo: 'buyer/marketplace',
            pathMatch: 'full'
          },
          {
            path: 'buyer/prototypes',
            redirectTo: 'buyer/marketplace',
            pathMatch: 'full'
          },
          {
            path: 'buyer/reports',
            redirectTo: 'buyer/marketplace',
            pathMatch: 'full'
          },
          {
            path: 'buyer/profile',
            loadComponent: () => import('./features/buyer/profile/buyer-profile.component').then(m => m.BuyerProfileComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'buyer/company-profile',
            loadComponent: () => import('./features/buyer/company-profile/buyer-company-profile.component').then(m => m.BuyerCompanyProfileComponent),
            canActivate: [roleGuard],
            data: { roles: ['BUYER'] }
          },
          {
            path: 'manufacturer/dashboard',
            loadComponent: () => import('./features/manufacturer/dashboard/manufacturer-dashboard.component').then(m => m.ManufacturerDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['production-manager', 'quality-inspector', 'sales-management'] }
          },
          {
            path: 'manufacturer/admin/dashboard',
            loadComponent: () => import('./features/manufacturer/dashboard/manufacturer-dashboard.component').then(m => m.ManufacturerDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin'] }
          },
          {
            path: 'manufacturer/admin/users',
            loadComponent: () => import('./features/manufacturer/admin-users-roles/manufacturer-admin-users-roles.component').then(m => m.ManufacturerAdminUsersRolesComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin'] }
          },
          {
            path: 'manufacturer/admin/production-overview',
            loadComponent: () => import('./features/manufacturer/admin-production-overview/manufacturer-admin-production-overview.component').then(m => m.ManufacturerAdminProductionOverviewComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin'] }
          },
          {
            path: 'manufacturer/admin/reports',
            loadComponent: () => import('./features/manufacturer/admin-reports/manufacturer-admin-reports.component').then(m => m.ManufacturerAdminReportsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin'] }
          },
          {
            path: 'manufacturer/admin/notifications',
            loadComponent: () => import('./features/manufacturer/admin-notifications/manufacturer-admin-notifications.component').then(m => m.ManufacturerAdminNotificationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin'] }
          },
          {
            path: 'manufacturer/notifications',
            loadComponent: () => import('./features/manufacturer/admin-notifications/manufacturer-admin-notifications.component').then(m => m.ManufacturerAdminNotificationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin', 'production-manager', 'quality-inspector', 'sales-management'] }
          },
          {
            path: 'manufacturer/catalog',
            loadComponent: () => import('./features/manufacturer/chip-catalog/chip-catalog.component').then(m => m.ChipCatalogComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['production-manager'] }
          },
          {
            path: 'manufacturer/production',
            loadComponent: () => import('./features/manufacturer/production-management/production-management.component').then(m => m.ProductionManagementComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['production-manager'] }
          },
          {
            path: 'manufacturer/production-requests',
            loadComponent: () => import('./features/manufacturer/production-requests/production-requests.component').then(m => m.ProductionRequestsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['production-manager'] }
          },
          {
            path: 'manufacturer/quality',
            loadComponent: () => import('./features/manufacturer/quality-control/quality-control.component').then(m => m.QualityControlComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['quality-inspector'] }
          },
          {
            path: 'manufacturer/quality/production-overview',
            loadComponent: () => import('./features/manufacturer/quality-production-overview/manufacturer-quality-production-overview.component').then(m => m.ManufacturerQualityProductionOverviewComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['quality-inspector'] }
          },
          {
            path: 'manufacturer/inventory',
            loadComponent: () => import('./features/manufacturer/manufacturer-inventory/manufacturer-inventory.component').then(m => m.ManufacturerInventoryComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['unsupported'] }
          },
          {
            path: 'manufacturer/rfqs',
            loadComponent: () => import('./features/manufacturer/rfq-management/rfq-management.component').then(m => m.RfqManagementComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['sales-management'] }
          },
          {
            path: 'manufacturer/contracts',
            loadComponent: () => import('./features/manufacturer/manufacturer-contracts/manufacturer-contracts.component').then(m => m.ManufacturerContractsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['sales-management'] }
          },
          {
            path: 'manufacturer/collaboration',
            loadComponent: () => import('./features/manufacturer/manufacturer-collaboration/manufacturer-collaboration.component').then(m => m.ManufacturerCollaborationComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['production-manager'] }
          },
          {
            path: 'manufacturer/profile',
            loadComponent: () => import('./features/manufacturer/manufacturer-profile/manufacturer-profile.component').then(m => m.ManufacturerProfileComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['unsupported'] }
          },
          {
            path: 'manufacturer/settings',
            loadComponent: () => import('./features/manufacturer/manufacturer-settings/manufacturer-settings.component').then(m => m.ManufacturerSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['MANUFACTURER'], manufacturerRoles: ['company-admin', 'production-manager', 'quality-inspector', 'sales-management'] }
          },
          {
            path: 'design/dashboard',
            loadComponent: () => import('./features/design/design-management-dashboard/design-management-dashboard.component').then(m => m.DesignManagementDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/projects',
            redirectTo: 'design/management/projects',
            pathMatch: 'full'
          },
          {
            path: 'design/feasibility',
            redirectTo: 'design/engineer/feasibility',
            pathMatch: 'full'
          },
          {
            path: 'design/proposals',
            redirectTo: 'design/management/projects',
            pathMatch: 'full'
          },
          {
            path: 'design/milestones',
            redirectTo: 'design/engineer/milestones',
            pathMatch: 'full'
          },
          {
            path: 'design/collaboration',
            redirectTo: 'design/management/dashboard',
            pathMatch: 'full'
          },
          {
            path: 'design/settings',
            redirectTo: 'design/management/settings',
            pathMatch: 'full'
          },
          {
            path: 'design/engineer/dashboard',
            loadComponent: () => import('./features/design/design-engineer-dashboard/design-engineer-dashboard.component').then(m => m.DesignEngineerDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/projects',
            loadComponent: () => import('./features/design/design-assigned-projects/design-assigned-projects.component').then(m => m.DesignAssignedProjectsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/feasibility',
            loadComponent: () => import('./features/design/design-feasibility-analysis/design-feasibility-analysis.component').then(m => m.DesignFeasibilityAnalysisComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/proposals',
            loadComponent: () => import('./features/design/design-add-proposals/design-add-proposals.component').then(m => m.DesignAddProposalsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/milestones',
            loadComponent: () => import('./features/design/design-milestone-tracking/design-milestone-tracking.component').then(m => m.DesignMilestoneTrackingComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/communications',
            loadComponent: () => import('./features/design/design-engineer-communications/design-engineer-communications.component').then(m => m.DesignEngineerCommunicationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/engineer/contracts',
            loadComponent: () => import('./features/buyer/contracts/buyer-contracts.component').then(m => m.BuyerContractsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'design/management/dashboard',
            loadComponent: () => import('./features/design/design-management-dashboard/design-management-dashboard.component').then(m => m.DesignManagementDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/management/projects',
            loadComponent: () => import('./features/design/design-management-projects-overview/design-management-projects-overview.component').then(m => m.DesignManagementProjectsOverviewComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/management/partners',
            loadComponent: () => import('./features/design/design-manufacturing-partners/design-manufacturing-partners.component').then(m => m.DesignManufacturingPartnersComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/management/users',
            loadComponent: () => import('./features/design/design-management-users-roles/design-management-users-roles.component').then(m => m.DesignManagementUsersRolesComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/management/communications',
            redirectTo: 'design/management/dashboard',
            pathMatch: 'full'
          },
          {
            path: 'design/management/settings',
            loadComponent: () => import('./features/design/design-management-settings/design-management-settings.component').then(m => m.DesignManagementSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['management'] }
          },
          {
            path: 'design/coordinator/dashboard',
            loadComponent: () => import('./features/design/project-coordinator-dashboard/project-coordinator-dashboard.component').then(m => m.ProjectCoordinatorDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/projects',
            loadComponent: () => import('./features/design/project-coordinator-projects/project-coordinator-projects.component').then(m => m.ProjectCoordinatorProjectsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/proposals',
            loadComponent: () => import('./features/design/project-coordinator-proposals/project-coordinator-proposals.component').then(m => m.ProjectCoordinatorProposalsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/requirements',
            loadComponent: () => import('./features/design/project-coordinator-requirements/project-coordinator-requirements.component').then(m => m.ProjectCoordinatorRequirementsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/collaboration',
            loadComponent: () => import('./features/design/project-coordinator-collaboration-hub/project-coordinator-collaboration-hub.component').then(m => m.ProjectCoordinatorCollaborationHubComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/reports',
            loadComponent: () => import('./features/design/project-coordinator-reports/project-coordinator-reports.component').then(m => m.ProjectCoordinatorReportsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/communications',
            loadComponent: () => import('./features/design/project-coordinator-communications/project-coordinator-communications.component').then(m => m.ProjectCoordinatorCommunicationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/coordinator/settings',
            loadComponent: () => import('./features/design/project-coordinator-settings/project-coordinator-settings.component').then(m => m.ProjectCoordinatorSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['coordinator'] }
          },
          {
            path: 'design/engineer/settings',
            loadComponent: () => import('./features/design/design-engineer-settings/design-engineer-settings.component').then(m => m.DesignEngineerSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DESIGN_HOUSE'], designRoles: ['engineer'] }
          },
          {
            path: 'distributor/dashboard',
            loadComponent: () => import('./features/distributor/dashboard/distributor-dashboard.component').then(m => m.DistributorDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/inventory',
            loadComponent: () => import('./features/distributor/inventory/distributor-inventory.component').then(m => m.DistributorInventoryComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/orders',
            loadComponent: () => import('./features/distributor/orders/distributor-orders.component').then(m => m.DistributorOrdersComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/shipments',
            loadComponent: () => import('./features/distributor/shipments/distributor-shipments.component').then(m => m.DistributorShipmentsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/notifications',
            loadComponent: () => import('./features/distributor/notifications/distributor-notifications.component').then(m => m.DistributorNotificationsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/analytics',
            loadComponent: () => import('./features/distributor/analytics/distributor-analytics.component').then(m => m.DistributorAnalyticsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'distributor/settings',
            loadComponent: () => import('./features/distributor/settings/distributor-settings.component').then(m => m.DistributorSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['DISTRIBUTOR'] }
          },
          {
            path: 'admin/dashboard',
            loadComponent: () => import('./features/admin/dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          },
          {
            path: 'admin/users',
            loadComponent: () => import('./features/admin/users-roles/users-roles.component').then(m => m.UsersRolesComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          },
          {
            path: 'admin/registrations',
            loadComponent: () => import('./features/admin/registration-approvals/registration-approvals.component').then(m => m.RegistrationApprovalsComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          },
          {
            path: 'admin/registrations/:registrationDraftId',
            loadComponent: () => import('./features/admin/registration-approval-detail/registration-approval-detail.component').then(m => m.RegistrationApprovalDetailComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          },
          {
            path: 'admin/audit-logs',
            loadComponent: () => import('./features/admin/audit-logs/audit-logs.component').then(m => m.AuditLogsComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          },
          {
            path: 'admin/settings',
            loadComponent: () => import('./features/admin/system-settings/system-settings.component').then(m => m.SystemSettingsComponent),
            canActivate: [roleGuard],
            data: { roles: ['ADMIN'] }
          }
        ]
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'auth/login'
  }
];



