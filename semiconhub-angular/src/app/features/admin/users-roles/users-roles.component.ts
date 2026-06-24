import { Component, inject, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../../core/services/api.service';
import { User, Company } from '../../../core/models';
import { catchError } from 'rxjs/operators';
import { of } from 'rxjs';

interface Role {
  roleId: string;
  roleName: string;
  description?: string;
}

@Component({
  selector: 'app-users-roles',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './users-roles.component.html',
  styleUrls: ['./users-roles.component.scss']
})
export class UsersRolesComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);

  // States
  users = signal<User[]>([]);
  companies = signal<Company[]>([]);
  roles = signal<Role[]>([]);
  
  // Pagination & Filtering
  totalElements = signal(0);
  pageSize = signal(10);
  pageIndex = signal(0);
  roleFilter = signal<string>('');
  companyFilter = signal<string>('');
  
  // Search query (for client-side or backend search)
  searchQuery = signal<string>('');

  // UI state
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  
  // Modal states
  showFormModal = signal(false);
  isEditMode = signal(false);
  editingUserId = signal<string | null>(null);
  submitting = signal(false);

  // Form Group
  userForm: FormGroup = this.fb.group({
    fullName: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    phoneNumber: [''],
    companyId: ['', Validators.required],
    roleId: ['', Validators.required],
    status: ['ACTIVE']
  });

  totalPages = computed(() => Math.ceil(this.totalElements() / this.pageSize()));

  ngOnInit() {
    this.loadInitialData();
  }

  loadInitialData() {
    this.isLoading.set(true);
    // Load companies
    this.apiService.get<Company[]>('/companies').subscribe({
      next: (data) => this.companies.set(data || []),
      error: () => this.setError('Failed to load companies list.')
    });

    // Load roles
    this.apiService.get<Role[]>('/roles').subscribe({
      next: (data) => this.roles.set(data || []),
      error: () => this.setError('Failed to load system roles.')
    });

    this.loadUsers();
  }

  loadUsers() {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    const params: any = {
      page: this.pageIndex().toString(),
      size: this.pageSize().toString(),
      sort: 'createdAt,desc'
    };

    if (this.roleFilter()) {
      params.roleName = this.roleFilter();
    }
    if (this.companyFilter()) {
      params.companyId = this.companyFilter();
    }

    this.apiService.get<any>('/users/paged', params).subscribe({
      next: (res) => {
        this.isLoading.set(false);
        if (res) {
          this.users.set(res.content || []);
          this.totalElements.set(res.totalElements || 0);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.setError(err.message || 'Failed to fetch users list.');
      }
    });
  }

  onSearch(event: Event) {
    const val = (event.target as HTMLInputElement).value;
    this.searchQuery.set(val);
  }

  // Filtered users computed signal (client-side text filter on top of paginated results)
  filteredUsers = computed(() => {
    const query = this.searchQuery().toLowerCase().trim();
    const list = this.users();
    if (!query) return list;
    return list.filter(u => 
      u.fullName.toLowerCase().includes(query) || 
      u.email.toLowerCase().includes(query) ||
      (u.companyName && u.companyName.toLowerCase().includes(query)) ||
      u.role.toLowerCase().includes(query)
    );
  });

  onRoleFilterChange(event: Event) {
    const role = (event.target as HTMLSelectElement).value;
    this.roleFilter.set(role);
    this.pageIndex.set(0);
    this.loadUsers();
  }

  onCompanyFilterChange(event: Event) {
    const companyId = (event.target as HTMLSelectElement).value;
    this.companyFilter.set(companyId);
    this.pageIndex.set(0);
    this.loadUsers();
  }

  onPageSizeChange(event: Event) {
    const size = parseInt((event.target as HTMLSelectElement).value, 10);
    this.pageSize.set(size);
    this.pageIndex.set(0);
    this.loadUsers();
  }

  prevPage() {
    if (this.pageIndex() > 0) {
      this.pageIndex.update(idx => idx - 1);
      this.loadUsers();
    }
  }

  nextPage() {
    if (this.pageIndex() < this.totalPages() - 1) {
      this.pageIndex.update(idx => idx + 1);
      this.loadUsers();
    }
  }

  openCreateModal() {
    this.isEditMode.set(false);
    this.editingUserId.set(null);
    this.userForm.reset({
      status: 'ACTIVE'
    });
    this.userForm.get('password')?.setValidators([Validators.required, Validators.minLength(6)]);
    this.userForm.get('password')?.updateValueAndValidity();
    this.showFormModal.set(true);
  }

  openEditModal(user: User) {
    this.isEditMode.set(true);
    this.editingUserId.set(user.userId);
    
    // Find matching role and company UUIDs
    const matchingRole = this.roles().find(r => r.roleName.toUpperCase() === user.role.toUpperCase());
    const matchingCompany = this.companies().find(c => c.companyName === user.companyName);

    this.userForm.reset({
      fullName: user.fullName,
      email: user.email,
      password: '', // Password is not required when editing
      phoneNumber: user.phoneNumber || '',
      companyId: user.companyId || (matchingCompany ? matchingCompany.companyId : ''),
      roleId: user.roleId || (matchingRole ? matchingRole.roleId : ''),
      status: user.status
    });

    this.userForm.get('password')?.clearValidators();
    this.userForm.get('password')?.updateValueAndValidity();
    this.showFormModal.set(true);
  }

  closeModal() {
    this.showFormModal.set(false);
  }

  saveUser() {
    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.errorMessage.set(null);

    const formData = { ...this.userForm.value };
    
    if (this.isEditMode()) {
      // Edit User payload maps to UpdateUserRequestDto
      delete formData.password; // Don't send password
      const userId = this.editingUserId();
      
      this.apiService.put<User>(`/users/${userId}`, formData).subscribe({
        next: () => {
          this.submitting.set(false);
          this.showSuccess('User updated successfully.');
          this.closeModal();
          this.loadUsers();
        },
        error: (err) => {
          this.submitting.set(false);
          this.setError(err.message || 'Failed to update user.');
        }
      });
    } else {
      // Create User payload maps to CreateUserRequestDto
      this.apiService.post<User>('/users', formData).subscribe({
        next: () => {
          this.submitting.set(false);
          this.showSuccess('User created successfully.');
          this.closeModal();
          this.loadUsers();
        },
        error: (err) => {
          this.submitting.set(false);
          this.setError(err.message || 'Failed to create user.');
        }
      });
    }
  }

  deleteUser(user: User) {
    if (confirm(`Are you sure you want to delete user ${user.fullName}?`)) {
      this.isLoading.set(true);
      this.apiService.delete<any>(`/users/${user.userId}`).subscribe({
        next: () => {
          this.showSuccess(`User ${user.fullName} deleted successfully.`);
          this.loadUsers();
        },
        error: (err) => {
          this.isLoading.set(false);
          this.setError(err.message || 'Failed to delete user.');
        }
      });
    }
  }

  // Helpers
  private setError(msg: string) {
    this.errorMessage.set(msg);
    setTimeout(() => this.errorMessage.set(null), 5000);
  }

  private showSuccess(msg: string) {
    this.successMessage.set(msg);
    setTimeout(() => this.successMessage.set(null), 5000);
  }

  getInitials(name: string): string {
    if (!name) return 'U';
    return name.split(' ')
      .map(n => n[0])
      .slice(0, 2)
      .join('')
      .toUpperCase();
  }

  getRoleBadgeClass(role: string): string {
    const r = role.toUpperCase();
    if (r === 'ADMIN') return 'badge-admin';
    if (r === 'BUYER') return 'badge-buyer';
    if (r === 'MANUFACTURER') return 'badge-manufacturer';
    if (r === 'DESIGN_HOUSE') return 'badge-design';
    if (r === 'DISTRIBUTOR') return 'badge-distributor';
    return 'badge-secondary';
  }
}
