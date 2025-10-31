import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Payslip } from '../models/payslip.model';

@Injectable({
  providedIn: 'root'
})
export class PayslipService {
  private apiUrl = `${environment.apiUrl}/payslips`;

  constructor(private http: HttpClient) { }

  getPayslipsForEmployee(): Observable<Payslip[]> {
    return this.http.get<Payslip[]>(`${this.apiUrl}/employee`);
  }

  downloadPayslipPdf(year: number, month: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/employee/${year}/${month}/pdf`, {
      responseType: 'blob' 
    });
  }
}