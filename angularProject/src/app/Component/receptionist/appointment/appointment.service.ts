import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AppointmentModel, AppointmentStatus } from './appointment.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

export interface PageQuery {
  page?: number;
  size?: number;
}

export interface AvailableDoctor {
  id: number;
  name: string;
  availableSlots: string[];
  slotCount: number;
}

export interface WaitingRoomPatient {
  id: number;
  patientName: string;
  status: string;
  statusLabel: string;
  arrivedAt: string;
  priority: string;
  time: string;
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

  // ─── Waiting Room Workflow ───

  markArrived(id: number): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/arrive`,
      {},
      this.creds
    );
  }

  markWaiting(id: number): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/wait`,
      {},
      this.creds
    );
  }

  startConsultation(id: number): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/consult`,
      {},
      this.creds
    );
  }

  completeConsultation(id: number): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/complete`,
      {},
      this.creds
    );
  }

  markNoShow(id: number, reason?: string): Observable<ApiResponse> {
    const params = new HttpParams().set('reason', reason || 'Patient did not arrive');
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/no-show`,
      {},
      { ...this.creds, params }
    );
  }

  cancelAppointment(id: number, reason?: string): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/cancel`,
      { reason: reason || 'Cancelled' },
      this.creds
    );
  }

  rescheduleAppointment(id: number, newDate: string, newTime: string, reason?: string): Observable<ApiResponse> {
    return this.httpClient.post<ApiResponse>(
      `${this.apiUrl}/${id}/reschedule`,
      { newDate, newTime, reason },
      this.creds
    );
  }

  // ─── Available Doctors with Slots ───

  getAvailableDoctors(departmentId: number, date: string, priority?: string): Observable<ApiResponse> {
    let params = new HttpParams()
      .set('departmentId', departmentId)
      .set('date', date);
    if (priority) {
      params = params.set('priority', priority);
    }
    return this.httpClient.get<ApiResponse>(
      `${this.apiUrl}/available-doctors`,
      { ...this.creds, params }
    );
  }

  // ─── Waiting Room ───

  getWaitingRoom(doctorId: number): Observable<ApiResponse> {
    return this.httpClient.get<ApiResponse>(
      `${this.apiUrl}/waiting-room/${doctorId}`,
      this.creds
    );
  }
}
