import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DepartmentService } from '../../Component/admin/department/department.service';
import { DepartmentModel } from '../../Component/admin/department/department.model';

import { LanguageService } from '../../core/language.service';

@Component({
  selector: 'app-departmenthome',
  templateUrl: './departmenthome.component.html',
  styleUrl: './departmenthome.component.css'
})
export class DepartmenthomeComponent implements OnInit {
  departments: DepartmentModel[] = [];
  loading = true;
  error: string | null = null;

  constructor(
    private router: Router,
    private departmentService: DepartmentService,
    private languageService: LanguageService
  ) { }

  ngOnInit(): void {
    this.loadDepartments();
  }

  loadDepartments(): void {
    this.loading = true;
    this.departmentService.getDepartments().subscribe({
      next: (response) => {
        if (response.successful && response.data) {
          this.departments = response.data.departments || [];
        }
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading departments', err);
        this.error = 'Failed to load departments.';
        this.loading = false;
      }
    });
  }

  getDepartmentName(dept: DepartmentModel): string {
    const raw = dept.departmentName;
    if (!raw) return '';
    const clean = raw.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toUpperCase().replace(/[^A-Z0-9]/g, '_');
    const key = `DEPT.${clean}`;
    const val = this.languageService.instant(key);
    return val === key ? raw : val;
  }

  navigetToAppointment() {
    this.router.navigate(['departmenthome']);
  }
}
