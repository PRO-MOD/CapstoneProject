import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Client {
  clientId: number;
  clientName: string;
  contactPerson: string;
  email: string;
  phoneNumber: string;
  address: string;
  password?: string;
}

@Injectable({
  providedIn: 'root'
})
export class ClientService {
  private apiUrl = `${environment.apiUrl}/clients`;

  constructor(private http: HttpClient) { }

  getAllClients(): Observable<Client[]> {
    return this.http.get<Client[]>(this.apiUrl);
  }

  registerClient(clientData: Omit<Client, 'clientId'>): Observable<Client> {
    return this.http.post<Client>(`${this.apiUrl}/register`, clientData);
  }

  deleteClient(clientId: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${clientId}`);
  }
}