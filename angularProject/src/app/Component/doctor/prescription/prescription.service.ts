import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Prescription } from './prescription.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class PrescriptionService {
  private apiUrl = `${environment.apiBaseUrl}/api/prescriptions`;

  constructor(private http: HttpClient) {}

  getAllPrescriptions(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(this.apiUrl);
  }

  /** Normalized list (handles ApiResponse wrapper). */
  listPrescriptions(): Observable<Prescription[]> {
    return this.getAllPrescriptions().pipe(
      map(res => {
        if (Array.isArray(res)) {
          return res as unknown as Prescription[];
        }
        return (res?.data?.['prescriptions'] as Prescription[]) || [];
      })
    );
  }

  getPrescriptionById(id: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/${id}`);
  }

  createPrescription(prescription: any): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(this.apiUrl, prescription);
  }

  updatePrescription(id: number, prescription: any): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${id}`, prescription);
  }

  deletePrescription(id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${this.apiUrl}/${id}`);
  }

  getPrescriptionsByDoctor(doctorId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/doctor/${doctorId}`);
  }

  getPrescriptionsByPatient(patientId: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/patient/${patientId}`);
  }
}
