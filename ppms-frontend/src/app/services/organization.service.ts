import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Organization } from '../models/organization.model';

@Injectable({
  providedIn: 'root'
})
export class OrganizationService {
  private apiUrl = `${environment.apiUrl}/organizations`;
    private authApiUrl = `${environment.apiUrl}/auth`;

  constructor(private http: HttpClient) { }

  uploadKyc(formData: FormData): Observable<any> {
    return this.http.post(`${this.apiUrl}/upload-kyc`, formData);
  }

  
   verifyEmailToken(token: string): Observable<string> {
  
    return this.http.get(`${this.authApiUrl}/verify-email?token=${token}`, { responseType: 'text' });
  }

  getPendingRequests(): Observable<Organization[]> {
    return this.http.get<Organization[]>(`${this.apiUrl}/pending-requests`);
  }
  
  
  getAllRequests(): Observable<Organization[]> {
    return this.http.get<Organization[]>(`${this.apiUrl}/all-requests`);
  }
 

  approveKyc(orgId: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/approve/${orgId}`, {});
  }

  rejectKyc(orgId: number, reason: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/reject/${orgId}`, { reason });
  }
}