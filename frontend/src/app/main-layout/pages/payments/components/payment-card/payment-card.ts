import {Component, computed, input, output} from '@angular/core';
import {CommonModule} from '@angular/common';
import {PAYMENT_STATUS_LABELS, PAYMENT_TYPE_LABELS, PaymentResponse, PaymentStatus} from '@models/payment';

@Component({
  selector: 'app-payment-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment-card.html'
})
export class PaymentCard {
  payment = input.required<PaymentResponse>();
  isAdmin = input.required<boolean>();

  changeStatus = output<PaymentStatus>();
  pay = output<void>();
  edit = output<void>();
  remove = output<void>();

  statusLabels = PAYMENT_STATUS_LABELS;
  typeLabels = PAYMENT_TYPE_LABELS;

  isOverdue = computed(() => this.payment().status === 'NOT_PAID' && new Date(this.payment().dueDate) < new Date());

  getStatusClass(status: PaymentStatus) {
    switch (status) {
      case 'NOT_PAID':
        return 'badge-red';
      case 'PENDING':
        return 'badge-blue';
      case 'PAID':
        return 'badge-green';
      default:
        return 'badge-gray';
    }
  }
}
