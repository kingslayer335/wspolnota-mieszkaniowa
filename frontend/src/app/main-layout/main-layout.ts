import {Component, effect, inject, OnDestroy, OnInit} from '@angular/core';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {AuthService} from '@services/auth';
import {UserService} from '@services/user';
import {NotificationService} from '@services/notification';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  templateUrl: './main-layout.html',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
})
export class MainLayout implements OnInit, OnDestroy {
  public userService = inject(UserService);
  public authService = inject(AuthService);
  public notificationService = inject(NotificationService);

  constructor() {
    effect(() => {
      const user = this.userService.currentUser();
      if (user) {
        this.notificationService.subscribeToNotifications(user.id);
      }
    });
  }

  ngOnInit() {
    this.userService.loadMyProfile();
    this.notificationService.loadNotifications();
  }

  ngOnDestroy() {
    this.notificationService.disconnect();
  }
}
