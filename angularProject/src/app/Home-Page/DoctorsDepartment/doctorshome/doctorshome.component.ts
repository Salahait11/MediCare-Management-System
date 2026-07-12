import { Component, OnInit } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { UserService } from '../../../user/user.service';
import { DepartmentService } from '../../../Component/admin/department/department.service';
import { DepartmentModel } from '../../../Component/admin/department/department.model';
import { UserModel } from '../../../user/user.model';
import { environment } from '../../../../environments/environment';
import { CLINIC } from '../../../core/branding';
import { LanguageService } from '../../../core/language.service';

const FALLBACK_DOCTOR =
  'https://images.unsplash.com/photo-1559839734-2b71ea197ec2?auto=format&fit=crop&w=600&q=80';

@Component({
  selector: 'app-doctorshome',
  templateUrl: './doctorshome.component.html',
  styleUrl: './doctorshome.component.css'
})
export class DoctorshomeComponent implements OnInit {
  clinic = CLINIC;
  departments: DepartmentModel[] = [];
  filteredDepartments: DepartmentModel[] = [];
  doctors: UserModel[] = [];
  apiUrl = environment.apiBaseUrl;
  loading = true;
  error: string | null = null;
  selectedDeptId: number | null = null;

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private userService: UserService,
    private departmentService: DepartmentService,
    private languageService: LanguageService
  ) { }

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.departmentService.getDepartments().subscribe({
      next: (depResponse) => {
        if (depResponse.successful && depResponse.data) {
          this.departments = depResponse.data.departments || [];
        }
        
        this.userService.findUsersByRole('DOCTOR').subscribe({
          next: (docResponse) => {
            if (docResponse.successful && docResponse.data) {
              this.doctors = docResponse.data.users || [];
            }
            
            // Listen to route query params to filter department if requested
            this.route.queryParams.subscribe(params => {
              const deptIdParam = params['deptId'];
              if (deptIdParam) {
                this.selectedDeptId = +deptIdParam;
                this.filteredDepartments = this.departments.filter(d => d.id === this.selectedDeptId);
              } else {
                this.selectedDeptId = null;
                this.filteredDepartments = [...this.departments];
              }
            });

            this.loading = false;
          },
          error: (err) => {
            console.error('Error loading doctors', err);
            this.error = 'Failed to load doctors list.';
            this.loading = false;
          }
        });
      },
      error: (err) => {
        console.error('Error loading departments', err);
        this.error = 'Failed to load departments.';
        this.loading = false;
      }
    });
  }

  getDoctorsByDepartment(deptId: number): UserModel[] {
    return this.doctors.filter(d => {
      const dId = d.departmentId || (d as any).department?.id;
      return dId === deptId;
    });
  }

  getDoctorImage(user: UserModel): string {
    if (user.image) {
      if (user.image.startsWith('http')) {
        return user.image;
      }
      return `${this.apiUrl}/imagesDir/${user.image}`;
    }
    return FALLBACK_DOCTOR;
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
    this.router.navigate(['doctorshome']);
  }
}
