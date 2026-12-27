import {inject, Injectable, signal, computed} from '@angular/core';
import { HttpClient, HttpDownloadProgressEvent, HttpEventType } from '@angular/common/http';
import { concatMap, defer, filter, from, Observable, retry, Subscription, tap } from 'rxjs';
import { API_CONFIG } from '../api-endpoints';
import { NotificationResponse } from '@models/notification';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private http = inject(HttpClient);
  private stream?: Subscription;

  private _notifications = signal<NotificationResponse[]>([]);
  public notifications = this._notifications.asReadonly();
  public unreadCount = computed(() => this._notifications().filter(n => n.status === 'SENT').length);

  // laczy sie z sse - spring wysle powiadomienia jak tylko sie pojawia
  // HttpClient zamiast EventSource bo EventSource nie wysle naglowka z tokenem
  subscribeToNotifications(userId: number) {
    this.stream?.unsubscribe();
    this.stream = this.openStream(userId).pipe(
      // po zerwaniu polaczenia probujemy ponownie
      retry({ delay: 5000 })
    ).subscribe(notification => {
      this._notifications.update(current => [notification, ...current]);
    });
  }

  disconnect() {
    this.stream?.unsubscribe();
    this._notifications.set([]);
  }

  loadNotifications() {
    this.http.get<NotificationResponse[]>(API_CONFIG.notifications.base)
      .subscribe(data => this._notifications.set(data));
  }

  markAsRead(notificationId: number): Observable<void> {
    return this.http.patch<void>(API_CONFIG.notifications.markRead(notificationId), {}).pipe(
      tap(() => this._notifications.update(current =>
        current.map(n => n.id === notificationId ? { ...n, status: 'SEEN' } : n)
      ))
    );
  }

  private openStream(userId: number): Observable<NotificationResponse> {
    return defer(() => {
      let position = 0;

      return this.http.get(API_CONFIG.notifications.subscribe(userId), {
        observe: 'events',
        reportProgress: true,
        responseType: 'text'
      }).pipe(
        filter((event): event is HttpDownloadProgressEvent => event.type === HttpEventType.DownloadProgress),
        concatMap(event => {
          // partialText to cala dotychczasowa odpowiedz, bierzemy tylko nowe i domkniete zdarzenia
          const text = event.partialText ?? '';
          const end = text.lastIndexOf('\n\n') + 2;
          const chunk = text.slice(position, end);
          position = Math.max(position, end);
          return from(this.parseEvents(chunk));
        })
      );
    });
  }

  private parseEvents(chunk: string): NotificationResponse[] {
    return chunk.split('\n')
      .filter(line => line.startsWith('data:'))
      .map(line => JSON.parse(line.slice(5)));
  }
}
