import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FiscalProfileModel } from './fiscal.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class FiscalService {
  private url = `${environment.apiBaseUrl}/api/fiscal`;

  constructor(private http: HttpClient) {}

  getProfile(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.url}/profile`);
  }

  updateProfile(profile: FiscalProfileModel): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.url}/profile`, profile);
  }
}
