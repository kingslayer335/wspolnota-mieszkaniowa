import {Component, computed, inject, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Router} from '@angular/router';
import {NotificationService} from '@services/notification';
import {NotificationResponse} from '@models/notification';

@Component({
  selector: 'app-notifications-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications-page.html'
})
export class NotificationsPage implements OnInit {
  public notificationService = inject(NotificationService);
  private router = inject(Router);

  public onlyUnread = signal(false);

  public visibleNotifications = computed(() =>
    this.notificationService.notifications().filter(n => !this.onlyUnread() || n.status === 'SENT')
  );

  ngOnInit() {
    this.notificationService.loadNotifications();
  }

  markAsRead(notificationId: number) {
    this.notificationService.markAsRead(notificationId).subscribe();
  }

  open(notification: NotificationResponse) {
    if (notification.status === 'SENT') {
      this.markAsRead(notification.id);
    }
    this.router.navigate([this.getTargetPage(notification)]);
  }

  private getTargetPage(notification: NotificationResponse) {
    // typy powiadomień zaczynają się od nazwy modułu, np. ISSUE_REPLY
    switch (notification.type.split('_')[0]) {
      case 'ISSUE': return '/issues';
      case 'APARTMENT': return '/apartments';
      case 'DOCUMENT': return '/documents';
      case 'PAYMENT': return '/payments';
      default: return '/settings';
    }
  }
}
