import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { Router } from '@angular/router';
import { AuthResponse, CurrentUser, LoginRequest, RegisterRequest, RegisterResponse } from '../models/auth.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  private currentUserSubject: BehaviorSubject<CurrentUser | null>;
  public currentUser: Observable<CurrentUser | null>;

  constructor(private http: HttpClient, private router: Router) {
    const user = localStorage.getItem('currentUser');
    this.currentUserSubject = new BehaviorSubject<CurrentUser | null>(user ? JSON.parse(user) : null);
    this.currentUser = this.currentUserSubject.asObservable();
  }

  public get currentUserValue(): CurrentUser | null {
    return this.currentUserSubject.value;
  }

  register(data: RegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${this.apiUrl}/registerOrg`, data);
  }

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, data).pipe(
      tap(response => {
        if (response && response.token) {
         
          const user: CurrentUser = {
            email: data.email,
            orgName: response.orgName,
            orgId: response.orgId,
            roles: response.roles 
          };
          localStorage.setItem('currentUser', JSON.stringify(user));
          localStorage.setItem('authToken', response.token);
          this.currentUserSubject.next(user);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    localStorage.removeItem('authToken');
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem('authToken');
  }

  getToken(): string | null {
    return localStorage.getItem('authToken');
  }

  getUserRoles(): string[] | null {
    return this.currentUserValue?.roles || null;
  }

  
  isOrgAdmin(): boolean {
    return this.getUserRoles()?.includes('ROLE_ORG_ADMIN') ?? false;
  }
  isBankAdmin(): boolean {
    return this.getUserRoles()?.includes('ROLE_BANK_ADMIN') ?? false;
  }
  isEmployee(): boolean {
    return this.getUserRoles()?.includes('ROLE_EMPLOYEE') ?? false;
  }
  isClient(): boolean {
    return this.getUserRoles()?.includes('ROLE_CLIENT') ?? false;
  }
  isVendor(): boolean {
    return this.getUserRoles()?.includes('ROLE_VENDOR') ?? false;
  }


  navigateToDashboard(): void {
    
    if (this.isOrgAdmin()) this.router.navigate(['/org-admin/dashboard']);
    else if (this.isBankAdmin()) this.router.navigate(['/bank-admin/dashboard']);
    else if (this.isEmployee()) this.router.navigate(['/employee/dashboard']);
    else if (this.isClient()) this.router.navigate(['/client/dashboard']);
    else if (this.isVendor()) this.router.navigate(['/vendor/dashboard']);
    else this.router.navigate(['/']); 
  }
}