import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { MedicineBill } from './medicine-bill.model';
import {ApiResponse} from "../../../util/api.response.model";
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class MedicineBillService {
  private apiUrl = `${environment.apiBaseUrl}/api/bills`;
  private readonly creds = { withCredentials: true as const };

  constructor(private http: HttpClient) { }

  getAllBills(page = 0, size = 20): Observable<ApiResponse> {
    const params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));
    return this.http.get<ApiResponse>(`${this.apiUrl}/`, { ...this.creds, params });
  }

  getBillById(id: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/${id}`);
  }

  createBill(bill: MedicineBill)  : Observable<ApiResponse> {
    return this.http.post<ApiResponse>(`${this.apiUrl}/create`, bill);
  }

  updateBill(id: number, bill: MedicineBill): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${id}`, bill);
  }

  deleteBill(id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(`${this.apiUrl}/${id}`);
  }
}
