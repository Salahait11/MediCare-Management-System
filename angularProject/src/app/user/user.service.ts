import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { UserModel } from './user.model';
import { ApiResponse } from '../util/api.response.model';
import { environment } from '../../environments/environment';

export interface PageQuery {
  page?: number;
  size?: number;
}

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private apiUrl = `${environment.apiBaseUrl}/api/user`;

  private readonly creds = { withCredentials: true as const };

  constructor(private http: HttpClient) {}

  private pageParams(q?: PageQuery): HttpParams {
    let p = new HttpParams();
    p = p.set('page', String(q?.page ?? 0));
    p = p.set('size', String(q?.size ?? 20));
    return p;
  }

  findAllUsers(q?: PageQuery): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(this.apiUrl + '/findAllUsers', {
      ...this.creds,
      params: this.pageParams(q),
    });
  }

  findUsersByRole(role: string, q?: PageQuery): Observable<ApiResponse> {
    let params = this.pageParams(q).set('role', role);
    return this.http.get<ApiResponse>(this.apiUrl + '/findUsersByRole', {
      ...this.creds,
      params,
    });
  }

  findById(id: number): Observable<ApiResponse> {
    return this.http.get<ApiResponse>(
      `${this.apiUrl}/findById/${id}`,
      this.creds
    );
  }

  saveUser(user: UserModel, imageFile?: File): Observable<ApiResponse> {
    const formData = new FormData();
    formData.append(
      'user',
      new Blob([JSON.stringify(user)], { type: 'application/json' })
    );
    if (imageFile) {
      formData.append('imageFile', imageFile);
    }
    return this.http.post<ApiResponse>(
      this.apiUrl + '/createByAdmin',
      formData,
      this.creds
    );
  }

  updateUser(user: UserModel, imageFile?: File): Observable<ApiResponse> {
    const formData = new FormData();
    formData.append(
      'user',
      new Blob([JSON.stringify(user)], { type: 'application/json' })
    );
    if (imageFile) {
      formData.append('imageFile', imageFile);
    }
    return this.http.put<ApiResponse>(
      this.apiUrl + '/updateUser',
      formData,
      this.creds
    );
  }

  deleteUser(id: number): Observable<ApiResponse> {
    return this.http.delete<ApiResponse>(
      `${this.apiUrl}/deleteById/${id}`,
      this.creds
    );
  }
}
