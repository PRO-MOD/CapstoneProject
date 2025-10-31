import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PayrollEntry } from '../models/payroll.model';


export interface PayrollEntryUpdateRequest {
  empId: number;
  workingHours: number;
  deductions: number;
  bonus: number;
}

@Injectable({
  providedIn: 'root'
})
export class PayrollEntryService {
  private apiUrl = `${environment.apiUrl}/payroll-entries`;

  constructor(private http: HttpClient) { }

 
  updatePayrollEntry(entryId: number, data: PayrollEntryUpdateRequest): Observable<PayrollEntry> {
    return this.http.put<PayrollEntry>(`${this.apiUrl}/${entryId}`, data);
  }
}