import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { DepartmentService } from '../../Component/admin/department/department.service';
import { DepartmentModel } from '../../Component/admin/department/department.model';
import { CLINIC } from '../../core/branding';
import { LanguageService } from '../../core/language.service';

const U = (id: string, w = 800) =>
  `https://images.unsplash.com/${id}?auto=format&fit=crop&w=${w}&q=80`;

@Component({
  selector: 'app-departmenthome',
  templateUrl: './departmenthome.component.html',
  styleUrl: './departmenthome.component.css',
})
export class DepartmenthomeComponent implements OnInit {
  clinic = CLINIC;
  departments: DepartmentModel[] = [];
  loading = true;
  error: string | null = null;

  private readonly images: { match: RegExp; image: string; icon: string }[] = [
    {
      match: /cardio|cœur|coeur|heart/i,
      image: U('photo-1579684385127-1ef15d508118'),
      icon: 'pi-heart',
    },
    {
      match: /p[ée]diat|child|enfant/i,
      image: U('photo-1631217868264-e5b90bb7e133'),
      icon: 'pi-users',
    },
    {
      match: /neuro/i,
      image: U('photo-1559757175-5700dde675bc'),
      icon: 'pi-shield',
    },
    {
      match: /ortho|os|bone/i,
      image: U('photo-1666214280557-f1b5022eb634'),
      icon: 'pi-bolt',
    },
    {
      match: /labo|labor|analyse/i,
      image: U('photo-1579154204601-01588f351e67'),
      icon: 'pi-filter',
    },
    {
      match: /pharma|medic/i,
      image: U('photo-1584308666744-24d5c474f2ae'),
      icon: 'pi-box',
    },
    {
      match: /urgence|emergency/i,
      image: U('photo-1516549655169-df83a0774514'),
      icon: 'pi-plus-circle',
    },
    {
      match: /chirur|surgery/i,
      image: U('photo-1551190822-a9333d879b1f'),
      icon: 'pi-briefcase',
    },
  ];

  private readonly defaultImage = U('photo-1519494026892-80bbd2d6fd0d');
  private readonly defaultIcon = 'pi-building';

  constructor(
    private router: Router,
    private departmentService: DepartmentService,
    private languageService: LanguageService
  ) {}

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
        this.error = this.languageService.instant('DEPT.LOAD_ERROR');
        this.loading = false;
      },
    });
  }

  getDepartmentName(dept: DepartmentModel): string {
    const raw = dept.departmentName;
    if (!raw) return '';
    const clean = raw
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toUpperCase()
      .replace(/[^A-Z0-9]/g, '_');
    const key = `DEPT.${clean}`;
    const val = this.languageService.instant(key);
    return val === key ? raw : val;
  }

  getDeptImage(dept: DepartmentModel): string {
    const name = `${dept.departmentName || ''} ${dept.description || ''}`;
    const hit = this.images.find((x) => x.match.test(name));
    return hit?.image || this.defaultImage;
  }

  getDeptIcon(dept: DepartmentModel): string {
    const name = `${dept.departmentName || ''} ${dept.description || ''}`;
    const hit = this.images.find((x) => x.match.test(name));
    return hit?.icon || this.defaultIcon;
  }

  navigetToAppointment(): void {
    this.router.navigate(['departmenthome']);
  }
}
