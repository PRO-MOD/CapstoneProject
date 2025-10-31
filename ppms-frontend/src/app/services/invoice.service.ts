import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ClientInvoice {
  invoiceId?: number;
  projectName: string;
  description: string;
  amount: number;
  dueDate: string; 
  documentUrl: string;
  clientId: number;
  clientName?: string;
  status?: string;
}



@Injectable({
  providedIn: 'root'
})
export class InvoiceService {
  private apiUrl = `${environment.apiUrl}/invoices`;

  constructor(private http: HttpClient) { }

 
  createInvoice(invoiceData: ClientInvoice): Observable<ClientInvoice> {
    return this.http.post<ClientInvoice>(`${this.apiUrl}/request`, invoiceData);
  }

  getAllInvoicesForOrg(): Observable<ClientInvoice[]> {
    return this.http.get<ClientInvoice[]>(this.apiUrl);
  }

  
  getInvoicesForCurrentClient(): Observable<ClientInvoice[]> {
    return this.http.get<ClientInvoice[]>(`${this.apiUrl}/client`);
  }

  
  approveInvoice(invoiceId: number): Observable<ClientInvoice> {
 
    return this.http.put<ClientInvoice>(`${this.apiUrl}/approve/${invoiceId}`, {});
  }

  
  rejectInvoice(invoiceId: number, reason: string): Observable<ClientInvoice> {
    
    const params = new HttpParams().set('reason', reason);
    return this.http.put<ClientInvoice>(`${this.apiUrl}/reject/${invoiceId}`, {}, { params });
  }
}