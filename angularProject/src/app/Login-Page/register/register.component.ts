import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ApiResponse } from '../../util/api.response.model';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { LanguageService } from '../../core/language.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  selectedFile: File | null = null;

  constructor(
    private http: HttpClient,
    private router: Router,
    private languageService: LanguageService
  ) {}

  onFileChange(event: any) {
    this.selectedFile = event.target.files[0];
  }

  onSubmit(form: any) {
    const userData = {
      ...form.value,
      role: 'PATIENT',
      cell: String(form.value.cell ?? ''),
      preferredLanguage: form.value.preferredLanguage || this.languageService.currentLang
    };

    const formData: FormData = new FormData();
    formData.append('user', new Blob([JSON.stringify(userData)], { type: 'application/json' }));

    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile, this.selectedFile.name);
    }

    this.http.post<ApiResponse>(`${environment.apiBaseUrl}/api/user/saveUser`, formData).subscribe({
      next: () => {
        alert(this.languageService.instant('REGISTER.SUCCESS'));
        this.router.navigate(['/login']);
      },
      error: () => {
        alert(this.languageService.instant('REGISTER.FAIL'));
      }
    });
  }
}
