import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ReportService } from '../report.service';
import { Report } from '../report.model';
import { Role, UserModel } from '../../../../user/user.model';
import { UserService } from '../../../../user/user.service';
import { LanguageService } from '../../../../core/language.service';
import { PdfService } from '../../../../core/pdf.service';

@Component({
  selector: 'app-report-view',
  templateUrl: './report-view.component.html',
  styleUrls: ['./report-view.component.css']
})
export class ReportViewComponent implements OnInit {
  reports: Report = new Report();
  user: UserModel = new UserModel();
  loading = true;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private reportService: ReportService,
    private userService: UserService,
    private lang: LanguageService,
    private pdf: PdfService
  ) {}

  ngOnInit(): void {
    this.loading = true;
    const reportId = this.route.snapshot.params['id'];

    this.reportService.getById(reportId).subscribe({
      next: (response: any) => {
        if (response?.successful || response?.data?.report) {
          this.reports = response.data?.report || response;
          if (this.reports?.user?.id) {
            this.userService.findById(this.reports.user.id).subscribe({
              next: (uRes: any) => {
                this.user = uRes?.data || this.user;
                this.loading = false;
              },
              error: () => { this.loading = false; }
            });
          } else {
            this.loading = false;
          }
        } else {
          this.error = 'Report not found';
          this.loading = false;
        }
      },
      error: (err) => {
        this.error = err?.message || 'Failed to load report';
        this.loading = false;
      }
    });
  }

  printReport(): void {
    this.pdf.generatePdfFromElement('rv-printable', `report-${this.reports?.id || 'draft'}`);
  }

  formatDate(d: Date | string | undefined): string {
    if (!d) return '';
    try {
      const locale = this.lang.currentLang === 'en' ? 'en-GB' : 'fr-MA';
      return new Intl.DateTimeFormat(locale, { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(d));
    } catch {
      return String(d);
    }
  }

  goBack(): void {
    this.router.navigate(['/reports']);
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  protected readonly Role = Role;
}
