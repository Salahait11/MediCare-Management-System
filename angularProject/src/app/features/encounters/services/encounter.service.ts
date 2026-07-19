import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Encounter } from '../models/encounter.model';
import { ApiResponse } from '../../../util/api.response.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class EncounterService {
  private apiUrl = `${environment.apiBaseUrl}/api/encounters`;

  constructor(private http: HttpClient) {}

  getAllEncounters(): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(this.apiUrl, { withCredentials: true });
  }

  getEncounterById(id: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(`${this.apiUrl}/${id}`, { withCredentials: true });
  }

  createEncounter(encounter: Partial<Encounter>): Observable<ApiResponse> {
    return this.http.post<ApiResponse>(this.apiUrl, encounter, { withCredentials: true });
  }

  updateEncounter(id: number, encounter: Partial<Encounter>): Observable<ApiResponse> {
    return this.http.put<ApiResponse>(`${this.apiUrl}/${id}`, encounter, { withCredentials: true });
  }
}
