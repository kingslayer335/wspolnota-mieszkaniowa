import { Component, OnInit, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApartmentService } from '@services/apartment';
import { DocumentService } from '@services/document';
import { IssueService } from '@services/issue';
import { NotificationService } from '@services/notification';
import { PaymentService } from '@services/payment';
import { DOCUMENT_TYPE_LABELS } from '@models/document';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard-page.html'
})
export class DashboardPage implements OnInit {
  private apartmentService = inject(ApartmentService);
  private documentService = inject(DocumentService);
  private issueService = inject(IssueService);
  private paymentService = inject(PaymentService);
  private notificationService = inject(NotificationService);

  typeLabels = DOCUMENT_TYPE_LABELS;

  stats = computed(() => [
    { label: 'Nieruchomości', value: this.apartmentService.apartments().length, link: '/apartments' },
    { label: 'Aktywne zgłoszenia', value: this.issueService.issues().filter(i => i.status !== 'CLOSED' && i.category !== 'ANNOUNCEMENT').length, link: '/issues' },
    { label: 'Nieopłacone płatności', value: this.paymentService.payments().filter(p => p.status === 'NOT_PAID').length, link: '/payments' },
    { label: 'Nowe powiadomienia', value: this.notificationService.unreadCount(), link: '/notifications' }
  ]);

  recentIssues = computed(() =>
    [...this.issueService.issues()]
      .sort((a, b) => new Date(b.issueDate).getTime() - new Date(a.issueDate).getTime())
      .slice(0, 5)
  );
  // backend zwraca dokumenty od najnowszych
  recentDocuments = computed(() => this.documentService.documents().slice(0, 5));

  ngOnInit() {
    this.apartmentService.loadApartments();
    this.documentService.loadDocuments();
    this.issueService.loadIssues();
    this.paymentService.loadPayments();
  }
}
