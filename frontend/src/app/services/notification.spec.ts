import {TestBed} from '@angular/core/testing';
import {provideHttpClient} from '@angular/common/http';
import {HttpTestingController, provideHttpClientTesting} from '@angular/common/http/testing';
import {API_CONFIG} from '../api-endpoints';
import {NotificationService} from './notification';

describe('NotificationService', () => {
  it('po przeczytaniu powiadomienie zostaje w historii', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const service = TestBed.inject(NotificationService);
    const http = TestBed.inject(HttpTestingController);

    service.loadNotifications();
    http.expectOne(API_CONFIG.notifications.base).flush([{ id: 1, status: 'SENT' }, { id: 2, status: 'SENT' }]);
    expect(service.unreadCount()).toBe(2);

    service.markAsRead(1).subscribe();
    http.expectOne(API_CONFIG.notifications.markRead(1)).flush(null);

    expect(service.unreadCount()).toBe(1);
    expect(service.notifications().length).toBe(2);
  });
});
