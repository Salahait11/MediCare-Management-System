import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { NotificationService, NotificationItem } from '../../../core/notification.service';
import { LanguageService } from '../../../core/language.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-notification-dropdown',
  templateUrl: './notification-dropdown.component.html',
  styleUrls: ['./notification-dropdown.component.css']
})
export class NotificationDropdownComponent implements OnInit, OnDestroy {
  notifications: NotificationItem[] = [];
  unreadCount = 0;
  open = false;
  private subs = new Subscription();

  constructor(
    public notificationService: NotificationService,
    private router: Router,
    public language: LanguageService
  ) {}

  ngOnInit(): void {
    this.subs.add(
      this.notificationService.notifications$.subscribe(n => this.notifications = n)
    );
    this.subs.add(
      this.notificationService.unreadCount$.subscribe(c => this.unreadCount = c)
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  toggle(): void {
    this.open = !this.open;
  }

  close(): void {
    this.open = false;
  }

  handleClick(n: NotificationItem): void {
    this.notificationService.markAsRead(n.id);
    if (n.link) {
      this.router.navigateByUrl(n.link);
    }
    this.close();
  }

  markAllRead(): void {
    this.notificationService.markAllRead();
  }

  refresh(): void {
    this.notificationService.refresh();
  }

  iconClass(type: string): string {
    switch (type) {
      case 'pending': return 'pi pi-clock';
      case 'late': return 'pi pi-exclamation-triangle';
      case 'today': return 'pi pi-calendar';
      case 'upcoming': return 'pi pi-hourglass';
      case 'arrived': return 'pi pi-user-check';
      case 'confirmed': return 'pi pi-check-circle';
      case 'info': return 'pi pi-info-circle';
      default: return 'pi pi-bell';
    }
  }

  toneClass(type: string): string {
    switch (type) {
      case 'pending': return 'tone-warning';
      case 'late': return 'tone-danger';
      case 'arrived': return 'tone-success';
      case 'upcoming': return 'tone-info';
      case 'info': return 'tone-primary';
      default: return 'tone-default';
    }
  }
}
