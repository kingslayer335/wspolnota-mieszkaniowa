import {Component, computed, input, output, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {PaymentResponse} from '@models/payment';

@Component({
  selector: 'app-payment-transfer',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment-transfer.html'
})
export class PaymentTransfer {
  payment = input.required<PaymentResponse>();

  report = output<void>();
  close = output<void>();

  copied = signal(false);

  // 12 3456 7890 ... jak na wyciągu z banku
  formattedAccount = computed(() =>
    (this.payment().accountNumber ?? '').replace(/^(\d{2})(\d{4})(\d{4})(\d{4})(\d{4})(\d{4})(\d{4})$/, '$1 $2 $3 $4 $5 $6 $7')
  );

  copyAccount() {
    navigator.clipboard.writeText(this.payment().accountNumber ?? '').then(() => this.copied.set(true));
  }
}
