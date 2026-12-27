import {Component, computed, inject, OnInit, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {Observable} from 'rxjs';
import {AuthService} from '@services/auth';
import {PaymentService} from '@services/payment';
import {PaymentRequest, PaymentResponse, PaymentStatus, PaymentStatusFilter} from '@models/payment';
import {PaymentCard} from './components/payment-card/payment-card';
import {PaymentForm} from './components/payment-form/payment-form';
import {PaymentTransfer} from './components/payment-transfer/payment-transfer';
import {FieldErrors} from '@models/error';

@Component({
  selector: 'app-payments-page',
  standalone: true,
  imports: [CommonModule, PaymentCard, PaymentForm, PaymentTransfer],
  templateUrl: './payments-page.html'
})
export class PaymentsPage implements OnInit {
  public authService = inject(AuthService);
  public paymentService = inject(PaymentService);

  public selectedStatus = signal<PaymentStatusFilter>('ALL');
  public selectedPayment = signal<PaymentResponse | null>(null);
  public showForm = signal(false);
  public isSubmitting = signal(false);
  public errorMessage = signal<string | null>(null);
  public fieldErrors = signal<FieldErrors>({});
  public paymentToPay = signal<PaymentResponse | null>(null);

  filterOptions: {label: string; value: PaymentStatusFilter}[] = [
    {label: 'Wszystkie', value: 'ALL'},
    {label: 'Nieopłacone', value: 'NOT_PAID'},
    {label: 'Do potwierdzenia', value: 'PENDING'},
    {label: 'Opłacone', value: 'PAID'},
    {label: 'Zwrócone', value: 'REFUNDED'}
  ];

  public filteredPayments = computed(() => {
    const status = this.selectedStatus();
    return this.paymentService.payments().filter(payment => status === 'ALL' || payment.status === status);
  });

  public unpaidSum = computed(() =>
    this.paymentService.payments()
      .filter(payment => payment.status === 'NOT_PAID')
      .reduce((sum, payment) => sum + payment.amount, 0)
  );

  ngOnInit() {
    this.paymentService.loadPayments();
  }

  onFormSubmit(data: PaymentRequest) {
    const selectedId = this.selectedPayment()?.id;
    const request = selectedId
      ? this.paymentService.updatePayment(selectedId, data)
      : this.paymentService.createPayment(data);

    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.fieldErrors.set({});

    request.subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.closeForm();
      },
      error: (err) => {
        this.isSubmitting.set(false);
        if (err.error.errors) {
          this.fieldErrors.set(err.error.errors);
        } else {
          this.errorMessage.set(err.error.message);
        }
      }
    });
  }

  changeStatus(paymentId: number, status: PaymentStatus) {
    this.runAction(this.paymentService.updateStatus(paymentId, status));
  }

  reportPayment(paymentId: number) {
    this.paymentToPay.set(null);
    this.changeStatus(paymentId, 'PENDING');
  }

  deletePayment(paymentId: number) {
    if (!confirm('Usunąć tę płatność?')) return;
    this.runAction(this.paymentService.deletePayment(paymentId));
  }

  openForm(payment: PaymentResponse | null) {
    this.errorMessage.set(null);
    this.fieldErrors.set({});
    this.selectedPayment.set(payment);
    this.showForm.set(true);
  }

  closeForm() {
    this.errorMessage.set(null);
    this.selectedPayment.set(null);
    this.showForm.set(false);
  }

  private runAction(action: Observable<void>) {
    this.errorMessage.set(null);
    action.subscribe({
      error: (err) => this.errorMessage.set(err.error.message)
    });
  }
}
