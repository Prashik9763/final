import { CommonModule } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin, switchMap } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { User } from '../../../core/models';
import { ManufacturerDepartment, ManufacturerRole, ManufacturerUserPayload } from '../manufacturer.models';
import { ManufacturerService } from '../manufacturer.service';

const DEFAULT_MANUFACTURER_DEPARTMENTS = [
  {
    departmentName: 'Production Department',
    description: 'Production planning, batches and manufacturing execution'
  },
  {
    departmentName: 'Sales & Management',
    description: 'RFQs, quotations and customer coordination'
  },
  {
    departmentName: 'Quality Inspection',
    description: 'Quality checks, QC reports and inspection workflows'
  }
];

const DEPARTMENT_ROLE_HINTS: Array<{ department: string; role: string }> = [
  { department: 'PRODUCTION', role: 'PRODUCTION' },
  { department: 'SALES', role: 'SALES' },
  { department: 'QUALITY', role: 'QUALITY' }
];

function isManufacturerAdminRole(roleName: string | null | undefined): boolean {
  const value = roleName?.trim().toUpperCase() ?? '';
  return value === 'MANUFACTURER' || value.includes('DEPARTMENT');
}

@Component({
  selector: 'app-manufacturer-admin-users-roles',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './manufacturer-admin-users-roles.component.html',
  styleUrls: ['./manufacturer-admin-users-roles.component.scss']
})
export class ManufacturerAdminUsersRolesComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly manufacturerService = inject(ManufacturerService);

  users = signal<User[]>([]);
  roles = signal<ManufacturerRole[]>([]);
  departments = signal<ManufacturerDepartment[]>([]);
  loading = signal(false);
  submitting = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);
  search = signal('');
  pageIndex = signal(0);
  pageSize = signal(10);
  totalElements = signal(0);
  selectedUser = signal<User | null>(null);

  form = this.fb.group({
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    password: [''],
    phoneNumber: ['', [Validators.required, Validators.pattern(/^[0-9+()\-\s]{7,20}$/)]],
    roleId: ['', Validators.required],
    departmentId: ['', Validators.required],
    status: ['ACTIVE', Validators.required]
  });

  filteredUsers = computed(() => {
    const query = this.search().trim().toLowerCase();
    return this.users().filter((item) => !query
      || item.fullName.toLowerCase().includes(query)
      || item.email.toLowerCase().includes(query)
      || (item.departmentName ?? '').toLowerCase().includes(query)
      || item.role.toLowerCase().includes(query));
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

    this.manufacturerService.getDepartmentsByCompany(this.companyId, 0, 50).subscribe({
      next: (response) => {
        const departments = response.content ?? [];
        if (departments.length) {
          this.departments.set(departments);
          return;
        }

        forkJoin(DEFAULT_MANUFACTURER_DEPARTMENTS.map((department) =>
          this.manufacturerService.createDepartment({
            ...department,
            companyId: this.companyId
          })
        )).pipe(
          switchMap(() => this.manufacturerService.getDepartmentsByCompany(this.companyId, 0, 50))
        ).subscribe({
          next: (createdResponse) => this.departments.set(createdResponse.content ?? []),
          error: (err) => {
            this.departments.set([]);
            this.error.set(err.message || 'No departments found and default manufacturer departments could not be created.');
          }
        });
      },
      error: (err) => {
        this.departments.set([]);
        this.error.set(err.message || 'Failed to load department options.');
      }
    });

    this.manufacturerService.getRoles().subscribe({
      next: (roles) => {
        const manufacturerRoles = (roles ?? []).filter((item) => {
          const value = item.roleName.toUpperCase();
          return value.includes('MANUFACTURER')
            || value.includes('PRODUCTION')
            || value.includes('QUALITY')
            || value.includes('SALES')
            || value.includes('DEPARTMENT');
        });
        this.roles.set(manufacturerRoles);
        this.setDefaultRole();
        this.syncRoleFromDepartment(this.form.controls.departmentId.value ?? '');
      },
      error: (err) => this.error.set(err.message || 'Failed to load role options. The backend may require admin authorization for role lookup.')
    });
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
      role.roleName.toUpperCase().includes(roleHint.role)
    );

    if (matchingRole) {
      this.form.controls.roleId.setValue(matchingRole.roleId);
      return;
    }

    this.setDefaultRole();
  }

  private setDefaultRole() {
    const manufacturerRole = this.roles().find((role) => role.roleName.trim().toUpperCase() === 'MANUFACTURER')
      ?? this.roles().find((role) => isManufacturerAdminRole(role.roleName))
      ?? this.roles()[0];

    if (manufacturerRole) {
      this.form.controls.roleId.setValue(manufacturerRole.roleId);
    }
  }

  loadUsers() {
    if (!this.companyId) {
      this.error.set('Missing company context for manufacturer users page.');
      return;
    }

    this.loading.set(true);
    this.error.set(null);
    this.manufacturerService.getUsers(this.pageIndex(), this.pageSize(), 'createdAt,desc', this.companyId).subscribe({
      next: (response) => {
        const currentUserId = this.authService.currentUser()?.userId;
        const activeEmployees = (response.content ?? []).filter((user) =>
          user.status === 'ACTIVE' && user.userId !== currentUserId
        );
        this.users.set(activeEmployees);
        this.totalElements.set(response.totalElements ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load employees. The backend may require admin authorization for this manufacturer admin screen.');
        this.loading.set(false);
      }
    });
  }

  editUser(user: User) {
    this.selectedUser.set(user);
    this.form.patchValue({
      fullName: user.fullName,
      email: user.email,
      password: '',
      phoneNumber: user.phoneNumber || '',
      roleId: user.roleId || '',
      departmentId: user.departmentId || '',
      status: user.status
    });
  }

  resetForm() {
    this.selectedUser.set(null);
    this.form.reset({
      password: '',
      phoneNumber: '',
      status: 'ACTIVE',
      departmentId: ''
    });
    this.setDefaultRole();
  }

  saveUser() {
    this.syncRoleFromDepartment(this.form.controls.departmentId.value ?? '');

    if (!this.companyId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);
    const rawValue = this.form.getRawValue();
    const payload: ManufacturerUserPayload = {
      companyId: this.companyId,
      fullName: rawValue.fullName ?? '',
      email: rawValue.email ?? '',
      password: rawValue.password ?? undefined,
      phoneNumber: rawValue.phoneNumber ?? '',
      roleId: rawValue.roleId ?? '',
      departmentId: rawValue.departmentId || undefined,
      status: rawValue.status ?? 'ACTIVE'
    };

    const request = this.selectedUser()
      ? this.manufacturerService.updateUser(this.selectedUser()!.userId, payload)
      : this.manufacturerService.createUser(payload);

    request.subscribe({
      next: () => {
        this.submitting.set(false);
        this.success.set(this.selectedUser() ? 'Employee updated successfully.' : 'Employee added successfully.');
        this.resetForm();
        this.loadUsers();
      },
      error: (err) => {
        this.submitting.set(false);
        this.error.set(err.message || 'Failed to save employee.');
      }
    });
  }

  deleteUser(user: User) {
    if (user.userId === this.authService.currentUser()?.userId) {
      this.error.set('You cannot delete your own signed-in account from Employee Records.');
      return;
    }

    if (!confirm(`Delete employee ${user.fullName}?`)) {
      return;
    }
    this.manufacturerService.deleteUser(user.userId).subscribe({
      next: () => this.loadUsers(),
      error: (err) => this.error.set(err.message || 'Failed to delete employee.')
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
}
