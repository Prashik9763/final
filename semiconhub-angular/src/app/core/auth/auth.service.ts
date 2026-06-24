import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';
import { tap, switchMap, catchError, finalize, map, shareReplay } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, User } from '../models';

export interface LoginResponse {
  token: string;
  refreshToken: string;
  email: string;
  role: string;
}

export interface RegisterRequest {
  companyName: string;
  companyType: string;
  companyWebsite: string;
  companyCountry: string;
  gstNumber: string;
  fullName: string;
  adminRole: string;
  email: string;
  phoneNumber: string;
  password: string;
  confirmPassword: string;
  termsAccepted: boolean;
  registrationDraftId?: string;
}

export interface RegistrationDocumentUploadResponse {
  registrationDraftId: string;
  document: {
    documentId: string;
    documentName: string;
    filePath: string;
    entityType: string;
    entityId: string;
  };
}

export interface RegistrationEmailOtpStatusResponse {
  registrationDraftId: string;
  email: string;
  emailOtpSent: boolean;
  emailVerified: boolean;
  emailOtpExpiresAt: string | null;
  emailVerifiedAt: string | null;
  message: string;
}

export interface AuthPlatformMetrics {
  rfqsProcessed: number;
  manufacturers: number;
  designPartners: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private baseUrl = environment.apiUrl;

  // Signals for state management
  currentUser = signal<User | null>(null);
  accessToken = signal<string | null>(null);
  refreshTokenVal = signal<string | null>(null);
  private restoreSessionRequest$: Observable<User | null> | null = null;

  isAuthenticated = computed(() => !!this.currentUser());

  constructor() {
    this.loadSession();
  }

  login(credentials: any): Observable<User> {
    return this.http.post<ApiResponse<LoginResponse>>(`${this.baseUrl}/auth/login`, credentials).pipe(
      tap(res => {
        if (res.success && res.data) {
          const { token, refreshToken, email } = res.data;
          this.saveTokens(token, refreshToken);
        }
      }),
      switchMap(() => this.fetchCurrentUser()),
      catchError(err => {
        this.clearSession();
        return throwError(() => err);
      })
    );
  }

  register(data: RegisterRequest): Observable<any> {
    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/auth/register`, data).pipe(
      map(res => res.data)
    );
  }

  uploadRegistrationDocument(file: File): Observable<RegistrationDocumentUploadResponse> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post<ApiResponse<RegistrationDocumentUploadResponse>>(
      `${this.baseUrl}/documents/registration-upload`,
      formData
    ).pipe(
      map(res => res.data)
    );
  }

  sendRegistrationEmailOtp(registrationDraftId: string, email: string): Observable<RegistrationEmailOtpStatusResponse> {
    return this.http.post<ApiResponse<RegistrationEmailOtpStatusResponse>>(
      `${this.baseUrl}/auth/register/email-otp/send`,
      { registrationDraftId, email }
    ).pipe(
      map(res => res.data)
    );
  }

  verifyRegistrationEmailOtp(registrationDraftId: string, email: string, otp: string): Observable<RegistrationEmailOtpStatusResponse> {
    return this.http.post<ApiResponse<RegistrationEmailOtpStatusResponse>>(
      `${this.baseUrl}/auth/register/email-otp/verify`,
      { registrationDraftId, email, otp }
    ).pipe(
      map(res => res.data)
    );
  }

  getPlatformMetrics(): Observable<AuthPlatformMetrics> {
    return this.http.get<ApiResponse<AuthPlatformMetrics>>(`${this.baseUrl}/auth/platform-metrics`).pipe(
      map(res => res.data)
    );
  }

  logout(): Observable<any> {
    const token = this.accessToken();
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });

    return this.http.post<ApiResponse<any>>(`${this.baseUrl}/auth/logout`, {}, { headers }).pipe(
      tap(() => this.clearSession()),
      catchError(err => {
        this.clearSession();
        return of(null);
      })
    );
  }

  refreshAccessToken(): Observable<any> {
    const token = this.refreshTokenVal() || localStorage.getItem('refreshToken');
    if (!token) {
      this.clearSession();
      return throwError(() => new Error('No refresh token available'));
    }

    return this.http.post<ApiResponse<{ accessToken?: string; token?: string; refreshToken: string }>>(`${this.baseUrl}/auth/refresh`, {
      refreshToken: token
    }).pipe(
      tap(res => {
        if (res.success && res.data) {
          const accessToken = res.data.accessToken || res.data.token;
          if (!accessToken) {
            throw new Error('Refresh response did not include an access token');
          }
          this.saveTokens(accessToken, res.data.refreshToken);
        }
      }),
      catchError(err => {
        this.clearSession();
        return throwError(() => err);
      })
    );
  }

  fetchCurrentUser(): Observable<User> {
    const token = this.accessToken() || localStorage.getItem('accessToken');
    if (!token) {
      return throwError(() => new Error('No access token available'));
    }

    this.accessToken.set(token);

    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
    });

    return this.http.get<ApiResponse<any>>(`${this.baseUrl}/users/me`, { headers }).pipe(
      map(res => {
        if (res.success && res.data) {
          const user = {
            ...res.data,
            roleName: res.data.roleName || res.data.role,
            role: res.data.role || res.data.roleName || res.data.companyType
          } as User;
          this.currentUser.set(user);
          return user;
        }
        throw new Error('Failed to fetch current user profile');
      })
    );
  }

  restoreSession(): Observable<User | null> {
    const user = this.currentUser();
    if (user) {
      return of(user);
    }

    const token = this.accessToken() || localStorage.getItem('accessToken');
    const refresh = this.refreshTokenVal() || localStorage.getItem('refreshToken');

    if (!token || !refresh) {
      this.clearSession();
      return of(null);
    }

    this.accessToken.set(token);
    this.refreshTokenVal.set(refresh);

    if (this.restoreSessionRequest$) {
      return this.restoreSessionRequest$;
    }

    this.restoreSessionRequest$ = this.fetchCurrentUser().pipe(
      catchError(() => {
        this.clearSession();
        return of(null);
      }),
      finalize(() => {
        this.restoreSessionRequest$ = null;
      }),
      shareReplay({ bufferSize: 1, refCount: true })
    );

    return this.restoreSessionRequest$;
  }

  private saveTokens(token: string, refreshToken: string) {
    localStorage.setItem('accessToken', token);
    localStorage.setItem('refreshToken', refreshToken);
    this.accessToken.set(token);
    this.refreshTokenVal.set(refreshToken);
  }

  private loadSession() {
    const token = localStorage.getItem('accessToken');
    const refresh = localStorage.getItem('refreshToken');

    if (token && refresh) {
      this.accessToken.set(token);
      this.refreshTokenVal.set(refresh);
    }
  }

  private clearSession() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    this.accessToken.set(null);
    this.refreshTokenVal.set(null);
    this.currentUser.set(null);
  }
}
