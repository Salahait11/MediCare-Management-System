import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Report } from './report.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ReportService {
  private baseUrl = `${environment.apiBaseUrl}/api/reports`; 

  private httpOptions = {
    headers: new HttpHeaders({
      'Content-Type': 'application/json'
    })
  };

  constructor(private http: HttpClient) { }

  getReports(page = 0, size = 20): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(this.baseUrl, {
      withCredentials: true,
      params: { page: String(page), size: String(size) },
    });
  }


  getById(id: string): Observable<any> {

    return this.http.get(this.baseUrl + "/" + id);

  }


  getReportById(id: number): Observable<Report> {
    return this.http.get<Report>(`${this.baseUrl}/${id}`);
  }

  createReport(report: Report): Observable<Report> {
    return this.http.post<Report>(this.baseUrl, report, this.httpOptions);
  }

  updateReport(report: Report): Observable<Report> {
    return this.http.put<Report>(`${this.baseUrl}/${report.id}`, report, this.httpOptions);
  }

  deleteReport(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  updateReportStatus(id: number, status: string): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.baseUrl}/${id}/status`, null, {
      params: { status }
    });
  }
}
