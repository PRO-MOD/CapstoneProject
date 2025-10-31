import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { VendorPayment } from '../models/vendor.model';

export interface Vendor {
  vendorId: number;
  vendorName: string;
  email: string;
  phoneNumber: string;
  address: string;
  bankAccountNumber: string;
  ifsc: string;
  password?: string;
}

@Injectable({
  providedIn: 'root'
})
export class VendorService {
  private vendorApiUrl = `${environment.apiUrl}/vendors`;
  private paymentApiUrl = `${environment.apiUrl}/vendor-payments`;

  constructor(private http: HttpClient) { }

 
  getAllVendors(): Observable<Vendor[]> {
    return this.http.get<Vendor[]>(this.vendorApiUrl);
  }

  registerVendor(vendorData: Omit<Vendor, 'vendorId'>): Observable<Vendor> {
    return this.http.post<Vendor>(`${this.vendorApiUrl}/register`, vendorData);
  }

  deleteVendor(vendorId: number): Observable<any> {
    return this.http.delete(`${this.vendorApiUrl}/${vendorId}`);
  }

 
  getAllVendorPaymentsForOrg(): Observable<VendorPayment[]> {
    return this.http.get<VendorPayment[]>(this.paymentApiUrl);
  }

  orgApprovePayment(paymentId: number): Observable<any> {
    return this.http.put(`${this.paymentApiUrl}/org/approve/${paymentId}`, {});
  }

  orgRejectPayment(paymentId: number, reason: string): Observable<any> {
    return this.http.put(`${this.paymentApiUrl}/org/reject/${paymentId}`, {}, { params: { reason } });
  }

  
  getPendingBankApprovals(): Observable<VendorPayment[]> {
    return this.http.get<VendorPayment[]>(`${this.paymentApiUrl}/bank/pending`);
  }

  approvePayment(paymentId: number): Observable<any> {
    return this.http.put(`${this.paymentApiUrl}/bank/approve/${paymentId}`, {});
  }

  rejectPayment(paymentId: number, reason: string): Observable<any> {
    return this.http.put(`${this.paymentApiUrl}/bank/reject/${paymentId}`, {}, { params: { reason } });
  }


  getPaymentsForVendor(): Observable<VendorPayment[]> {
  
  return this.http.get<VendorPayment[]> (`${this.paymentApiUrl}/my`);
 

  }

  createPaymentRequest(data: Omit<VendorPayment, 'vendorPaymentId' | 'vendorId' | 'orgId' | 'status'>): Observable<VendorPayment> {
    return this.http.post<VendorPayment>(this.paymentApiUrl, data);
  }
}