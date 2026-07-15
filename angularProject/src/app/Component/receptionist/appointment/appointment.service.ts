import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AppointmentModel } from './appointment.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

export interface PageQuery {
  page?: number;
  size?: number;
}

@Injectable({
  providedIn: 'root',
})
export class AppointmentService {
  private apiUrl = `${environment.apiBaseUrl}/api/appointments`;
  private readonly creds = { withCredentials: true as const };

  constructor(private httpClient: HttpClient) {}

  private pageParams(q?: PageQuery): HttpParams {
    let p = new HttpParams();
    p = p.set('page', String(q?.page ?? 0));
    p = p.set('size', String(q?.size ?? 20));
    return p;
  }

  createAppointment(appointment: AppointmentModel): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/save`,
      appointment,
      this.creds
    );
  }

  getAllAppointments(q?: PageQuery): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(`${this.apiUrl}/`, {
      ...this.creds,
      params: this.pageParams(q),
    });
  }

  getAppointmentById(id: number): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(`${this.apiUrl}/${id}`, this.creds);
  }

  updateAppointment(appointment: AppointmentModel): Observable<ApiResponse> {
    return this.httpClient.put<ApiResponse>(
      `${this.apiUrl}/update`,
      appointment,
      this.creds
    );
  }

  deleteAppointment(id: number): Observable<ApiResponse> {
    return this.httpClient.delete<ApiResponse>(
      `${this.apiUrl}/${id}`,
      this.creds
    );
  }

  getAppointmentsByUserId(userId: number): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(
      `${this.apiUrl}/getAppointmentsByUserId`,
      {
        ...this.creds,
        params: { userId: userId },
      }
    );
  }

  getAppointmentsByDoctorId(doctorId: number): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(
      `${this.apiUrl}/getAppointmentsByDoctorId`,
      {
        ...this.creds,
        params: { doctorId: doctorId },
      }
    );
  }

  getBookedTimes(doctorId: number, date: string): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(
      `${this.apiUrl}/booked-times`,
      {
        ...this.creds,
        params: { doctorId: doctorId, date: date },
      }
    );
  }
}
