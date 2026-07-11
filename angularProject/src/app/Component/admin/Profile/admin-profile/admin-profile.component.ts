import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../../../security/service/auth.service';
import { UserModel } from '../../../../user/user.model';

@Component({
  selector: 'app-admin-profile',
  templateUrl: './admin-profile.component.html',
  styleUrl: './admin-profile.component.css'
})
export class AdminProfileComponent implements OnInit {
  user: UserModel | null = null;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.user = this.authService.getStoredUser();
    this.authService.getCurrentUser().subscribe(u => {
      this.user = u;
    });
  }
}
