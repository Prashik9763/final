import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, switchMap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { User } from '../../../core/models';
import { DesignDepartment, DesignRole, DesignUserPayload } from '../design.models';
import { DesignService } from '../design.service';

const DEFAULT_DESIGN_DEPARTMENTS = [
  {
    departmentName: 'Design Engineer',
    description: 'Design engineering, feasibility and proposal execution'
  },
  {
    departmentName: 'Project Coordinator',
    description: 'Project coordination, partner communication and delivery tracking'
  }
];

const DEPARTMENT_ROLE_HINTS: Array<{ department: string; role: string }> = [
  { department: 'DESIGN ENGINEER', role: 'ENGINEER' },
  { department: 'PROJECT COORDINATOR', role: 'COORDINATOR' }
];

function isDesignHouseRole(roleName: string | null | undefined): boolean {
  const value = roleName?.trim().toUpperCase().replace(/[_-]/g, ' ') ?? '';
  return value === 'DESIGN HOUSE'
    || value === 'DESIGN'
    || value.includes('DESIGN COMPANY')
    || value.includes('DESIGN HOUSE');
}

function isDesignManagerRole(roleName: string | null | undefined): boolean {
  const value = roleName?.trim().toUpperCase().replace(/[_-]/g, ' ') ?? '';
  return value === 'DESIGN MANAGER'
    || value === 'DESIGN HOUSE'
    || value === 'DESIGN'
    || value.includes('DESIGN MANAGER')
    || value.includes('DESIGN HOUSE');
}

@Component({
  selector: 'app-design-management-users-roles',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './design-management-users-roles.component.html',
  styleUrls: ['./design-management-users-roles.component.scss']
})
export class DesignManagementUsersRolesComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly designService = inject(DesignService);

  users = signal<User[]>([]);
  roles = signal<DesignRole[]>([]);
  departments = signal<DesignDepartment[]>([]);
  loading = signal(false);
  submitting = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  search = signal('');
  pageIndex = signal(0);
  pageSize = signal(10);
  totalElements = signal(0);
  selectedUser = signal<User | null>(null);
  showForm = signal(false);

  filteredUsers = computed(() => {
    const query = this.search().trim().toLowerCase();
    return this.users().filter((item) => !query
      || item.fullName.toLowerCase().includes(query)
      || item.email.toLowerCase().includes(query)
      || (item.departmentName ?? '').toLowerCase().includes(query)
      || item.role.toLowerCase().includes(query));
  });
  totalPages = computed(() => Math.max(1, Math.ceil(this.totalElements() / this.pageSize())));

  form = this.fb.group({
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    password: [''],
    phoneNumber: ['', Validators.required],
    roleId: ['', Validators.required],
    departmentId: ['', Validators.required],
    status: ['ACTIVE', Validators.required]
  });

  constructor() {
    this.loadLookups();
    this.loadUsers();
  }

  private get companyId() {
    return this.authService.currentUser()?.companyId ?? '';
  }

  loadLookups() {
    if (!this.companyId) {
      return;
    }
    this.designService.getDepartmentsByCompany(this.companyId, 0, 50).subscribe({
      next: (response) => {
        const departments = response.content ?? [];
        const missingDepartments = DEFAULT_DESIGN_DEPARTMENTS.filter((defaultDepartment) =>
          !departments.some((department) => department.departmentName.trim().toUpperCase() === defaultDepartment.departmentName.toUpperCase())
        );

        if (!missingDepartments.length) {
          this.departments.set(this.visibleDesignDepartments(departments));
          return;
        }

        forkJoin(missingDepartments.map((department) =>
          this.designService.createDepartment({
            ...department,
            companyId: this.companyId
          })
        )).pipe(
          switchMap(() => this.designService.getDepartmentsByCompany(this.companyId, 0, 50))
        ).subscribe({
          next: (createdResponse) => this.departments.set(this.visibleDesignDepartments(createdResponse.content ?? [])),
          error: (err) => {
            this.departments.set(this.visibleDesignDepartments(departments));
            this.error.set(err.message || 'Default design departments could not be created.');
          }
        });
      },
      error: (err) => this.error.set(err.message || 'Failed to load department options.')
    });
    this.designService.getRoles().subscribe({
      next: (roles) => {
        this.roles.set((roles ?? []).filter((role) => {
          const value = role.roleName.toUpperCase();
          return value.includes('DESIGN') || value.includes('PROJECT');
        }));
        this.setDefaultRole();
        this.syncRoleFromDepartment(this.form.controls.departmentId.value ?? '');
      },
      error: (err) => this.error.set(err.message || 'Failed to load role options.')
    });
  }

  private visibleDesignDepartments(departments: DesignDepartment[]) {
    return departments
      .filter((department) => DEFAULT_DESIGN_DEPARTMENTS.some((defaultDepartment) =>
        department.departmentName.trim().toUpperCase() === defaultDepartment.departmentName.toUpperCase()
      ))
      .sort((a, b) => a.departmentName.localeCompare(b.departmentName));
  }

  private setDefaultRole() {
    const designRole = this.roles().find((role) => isDesignHouseRole(role.roleName))
      ?? this.roles().find((role) => role.roleName.toUpperCase().includes('DESIGN'))
      ?? this.roles()[0];

    if (designRole) {
      this.form.controls.roleId.setValue(designRole.roleId);
    }
  }

  syncRoleFromDepartment(departmentId: string) {
    const department = this.departments().find((item) => item.departmentId === departmentId);
    const roleHint = DEPARTMENT_ROLE_HINTS.find((item) =>
      department?.departmentName.toUpperCase().includes(item.department)
    );

    if (!departmentId || !roleHint) {
      this.setDefaultRole();
      return;
    }

    const matchingRole = this.roles().find((role) =>
      role.roleName.toUpperCase().replace(/[_-]/g, ' ').includes(roleHint.role)
    );

    if (matchingRole) {
      this.form.controls.roleId.setValue(matchingRole.roleId);
      return;
    }

    this.setDefaultRole();
  }

  loadUsers() {
    if (!this.companyId) {
      this.error.set('Missing company context for Design House users.');
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.designService.getUsers(this.pageIndex(), this.pageSize(), 'createdAt,desc', this.companyId).subscribe({
      next: (response) => {
        this.users.set(response.content ?? []);
        this.totalElements.set(response.totalElements ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load users. The live endpoint remains admin-protected for some Design House roles.');
        this.loading.set(false);
      }
    });
  }

  openCreate() {
    this.showForm.set(true);
    this.selectedUser.set(null);
    this.form.reset({
      fullName: '',
      email: '',
      password: '',
      phoneNumber: '',
      status: 'ACTIVE',
      departmentId: ''
    });
    this.setDefaultRole();
    const defaultDepartment = this.departments()[0]?.departmentId ?? '';
    if (defaultDepartment) {
      this.form.controls.departmentId.setValue(defaultDepartment);
      this.syncRoleFromDepartment(defaultDepartment);
    }
  }

  editUser(user: User) {
    this.showForm.set(true);
    this.selectedUser.set(user);
    this.form.patchValue({
      fullName: user.fullName,
      email: user.email,
      password: '',
      phoneNumber: user.phoneNumber || '',
      roleId: user.roleId || this.form.controls.roleId.value || '',
      departmentId: user.departmentId || '',
      status: user.status
    });
  }

  closeForm() {
    this.showForm.set(false);
    this.selectedUser.set(null);
  }

  saveUser() {
    const selectedDepartmentId = this.form.controls.departmentId.value ?? this.departments()[0]?.departmentId ?? '';
    if (selectedDepartmentId && !this.form.controls.departmentId.value) {
      this.form.controls.departmentId.setValue(selectedDepartmentId);
    }
    this.syncRoleFromDepartment(selectedDepartmentId);

    if (!this.companyId || this.form.invalid) {
      if (!this.form.controls.roleId.value) {
        this.error.set('Design House role is not available from the live role API.');
      }
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const payload: DesignUserPayload = {
      companyId: this.companyId,
      fullName: raw.fullName ?? '',
      email: raw.email ?? '',
      password: raw.password?.trim() || undefined,
      phoneNumber: raw.phoneNumber ?? '',
      roleId: raw.roleId ?? '',
      departmentId: raw.departmentId || undefined,
      status: raw.status ?? 'ACTIVE'
    };

    this.submitting.set(true);
    const editingUser = this.selectedUser();
    const request = this.selectedUser()
      ? this.designService.updateUser(this.selectedUser()!.userId, payload)
      : this.designService.createUser(payload);

    request.subscribe({
      next: () => {
        this.success.set(editingUser ? 'User updated successfully.' : 'User added successfully.');
        this.submitting.set(false);
        this.closeForm();
        this.loadUsers();
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to save user.');
        this.submitting.set(false);
      }
    });
  }

  canDeleteUser(user: User) {
    return !this.isDefaultDesignManager(user);
  }

  deleteUser(user: User) {
    if (this.isDefaultDesignManager(user)) {
      this.error.set('Default Design Manager account cannot be deleted.');
      return;
    }
    if (!confirm(`Delete ${user.fullName}?`)) {
      return;
    }
    this.designService.deleteUser(user.userId).subscribe({
      next: () => {
        this.success.set('User deleted successfully.');
        this.loadUsers();
      },
      error: (err) => this.error.set(err.message || 'Failed to delete user.')
    });
  }

  nextPage() {
    if ((this.pageIndex() + 1) * this.pageSize() < this.totalElements()) {
      this.pageIndex.update((value) => value + 1);
      this.loadUsers();
    }
  }

  prevPage() {
    if (this.pageIndex() > 0) {
      this.pageIndex.update((value) => value - 1);
      this.loadUsers();
    }
  }

  statusClass(value: string) {
    return (value || 'pending').toLowerCase();
  }

  private isDefaultDesignManager(user: User) {
    const currentUser = this.authService.currentUser();
    const roleName = user.roleName || user.role;
    return user.userId === currentUser?.userId && isDesignManagerRole(roleName);
  }
}


