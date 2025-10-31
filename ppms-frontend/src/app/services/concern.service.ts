

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Concern {
  concernId: number;
  employeeName: string;
  employeeEmail: string;
  month: number;
  year: number;
  status: 'RAISED' | 'RESOLVED';
  concernMessage: string;
  createdAt: string;
   resolutionDetails: string | null;
}

export interface RaiseConcernRequest {
  month: number;
  year: number;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class ConcernService {
  private apiUrl = `${environment.apiUrl}/concerns`;

  constructor(private http: HttpClient) { }

  getAllConcernsForOrg(): Observable<Concern[]> {
    return this.http.get<Concern[]>(this.apiUrl);
  }

   updateConcernStatus(id: number, status: 'RESOLVED' | 'REJECTED', reason: string): Observable<any> {
    const params = { status, reason };
    return this.http.put(`${this.apiUrl}/update/${id}`, {}, { params });
  }

  raiseConcern(data: RaiseConcernRequest): Observable<any> {
  return this.http.post(this.apiUrl, data);
}


  getConcernsForEmployee(): Observable<Concern[]> {
    
    return this.http.get<Concern[]>(`${this.apiUrl}/employee`);
  }
}