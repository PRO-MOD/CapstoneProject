import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PayrollRun } from '../models/payroll.model';

@Injectable({
  providedIn: 'root'
})
export class PayrollService {
  private apiUrl = `${environment.apiUrl}/payroll-runs`;

  constructor(private http: HttpClient) { }

  getPendingPayrollsForOrg(orgId: number): Observable<PayrollRun[]> {
    return this.http.get<PayrollRun[]>(`${this.apiUrl}/pending/${orgId}`);
  }



approvePayroll(payrollRunId: number): Observable<any> {
  
  return this.http.post(`${this.apiUrl}/${payrollRunId}/approve`, {}, { responseType: 'text' });
}

rejectPayroll(payrollRunId: number, reason: string): Observable<any> {
    return this.http.post(`${this.apiUrl}/${payrollRunId}/reject`, { reason },{responseType: 'text' });
  }
  runPayroll(employeeIds: number[], batchMonth: string, batchName: string): Observable<PayrollRun> {
    const payload = {
      employeeIds,
      batchMonth,
      batchName,
      batchSize: employeeIds.length
    };
    return this.http.post<PayrollRun>(this.apiUrl, payload);
  }

  getAllPayrollRunsForOrg(): Observable<PayrollRun[]> {
    return this.http.get<PayrollRun[]>(this.apiUrl);
  }

 
  getPayrollRunById(id: number): Observable<PayrollRun> {
    return this.http.get<PayrollRun>(`${this.apiUrl}/${id}`);
  }
}