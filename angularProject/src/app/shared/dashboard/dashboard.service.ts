import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../../util/api.response.model';

export interface DashboardKpis {
  currency: string;
  role: string;
  userName: string;
  userId?: number;
  usersTotal: number;
  doctors: number;
  patients: number;
  nurses: number;
  pharmacists: number;
  labStaff: number;
  receptionists: number;
  appointments: number;
  prescriptions: number;
  medicines: number;
  lowStock: number;
  lowStockThreshold: number;
  totalStockUnits: number;
  reports: number;
  tests: number;
  departments: number;
  manufacturers: number;
  bills: number;
  revenueMad: number;
  paidMad: number;
  pendingBills: number;
  myAppointments?: number;
  myPrescriptions?: number;
  myBills?: number;
  myReports?: number;
  openAppointments?: number;
}

/** Series from GET /api/dashboard/kpis → data.charts (DB-backed, no mock). */
export interface ChartSeries {
  labels: string[];
  values: number[];
}

export interface DashboardCharts {
  appointmentsByMonth?: ChartSeries;
  usersByRole?: ChartSeries;
  staffByDepartment?: ChartSeries;
  revenueByMonth?: ChartSeries;
  prescriptionsByMonth?: ChartSeries;
  stockHealth?: ChartSeries;
  activitySnapshot?: ChartSeries;
  monthsWindow?: number;
  source?: string;
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private base = `${environment.apiBaseUrl}/api/dashboard`;

  constructor(private http: HttpClient) {}

  getKpis(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.base}/kpis`);
  }
}
