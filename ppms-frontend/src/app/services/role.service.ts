import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { OrgRole } from '../models/role.model';

@Injectable({
  providedIn: 'root'
})
export class RoleService {
  private apiUrl = `${environment.apiUrl}/org-roles`;

  constructor(private http: HttpClient) { }

  createRole(roleData: Omit<OrgRole, 'orgRoleId'>): Observable<OrgRole> {
    return this.http.post<OrgRole>(`${this.apiUrl}/create`, roleData);
  }

  getAllRoles(): Observable<OrgRole[]> {
    return this.http.get<OrgRole[]>(this.apiUrl);
  }

   deleteRole(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/${id}`, { responseType: 'text' });
  }
}