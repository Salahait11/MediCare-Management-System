import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class VitalsService {
  private apiUrl = `${environment.apiBaseUrl}/api/vitals`;

  constructor(private http: HttpClient) {}

  saveVitals(vitals: any): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(this.apiUrl, vitals);
  }

  getVitalsByPatientId(patientId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/patient/${patientId}`);
  }

  getLatestVitals(patientId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/patient/${patientId}/latest`);
  }
}
