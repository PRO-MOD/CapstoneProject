import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Employee, BulkUploadResponse } from '../models/employee.model';
import { Organization } from '../models/organization.model';
import { Concern } from './concern.service';

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {
  private apiUrl = `${environment.apiUrl}/employees`;
  private orgApiUrl = `${environment.apiUrl}/organizations`;

  constructor(private http: HttpClient) { }

 
  getAllOrganizations(): Observable<Organization[]> {
    return this.http.get<Organization[]>(`${this.orgApiUrl}/all-requests`);
  }

  getPendingEmployeesForOrg(orgId: number): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.apiUrl}/pending/${orgId}`);
  }

  approveEmployee(empId: number): Observable<any> {
    return this.http.put(`${this.apiUrl}/approve/${empId}`, {});
  }

  rejectEmployee(empId: number, reason: string): Observable<any> {
    return this.http.put(`${this.apiUrl}/reject/${empId}`, { reason });
  }

  createEmployee(formData: FormData): Observable<Employee> {
    return this.http.post<Employee>(`${this.apiUrl}/create`, formData);
  }

  getAllEmployeesForOrg(): Observable<Employee[]> {
    return this.http.get<Employee[]>(this.apiUrl);
  }

  
  bulkCreateEmployees(formData: FormData): Observable<BulkUploadResponse> {
    return this.http.post<BulkUploadResponse>(`${this.apiUrl}/bulk-upload`, formData);
  }
  
 
  deleteEmployee(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/delete/${id}`, { responseType: 'text' });
  }

}