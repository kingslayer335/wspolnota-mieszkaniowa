import {Component, computed, effect, inject, input, OnInit, output} from '@angular/core';
import {FormBuilder, ReactiveFormsModule} from '@angular/forms';
import {PAYMENT_TYPE_LABELS, PaymentRequest, PaymentResponse, PaymentType} from '@models/payment';
import {FieldErrors} from '@models/error';
import {PaymentService} from '@services/payment';
import {ApartmentService} from '@services/apartment';

@Component({
  selector: 'app-payment-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './payment-form.html'
})
export class PaymentForm implements OnInit {
  private apartmentService = inject(ApartmentService);
  private paymentService = inject(PaymentService);
  private fb = inject(FormBuilder);

  payment = input<PaymentResponse | null>(null);
  loading = input<boolean>(false);
  errors = input<FieldErrors>({});

  submitForm = output<PaymentRequest>();
  cancel = output<void>();

  typeLabels = PAYMENT_TYPE_LABELS;
  types = Object.keys(PAYMENT_TYPE_LABELS) as PaymentType[];

  // płatność wystawiamy właścicielowi, więc puste mieszkania odpadają
  apartments = computed(() => this.apartmentService.apartments().filter(apartment => apartment.owner));

  // ostatnio użyte konto, żeby admin nie wpisywał go za każdym razem
  private lastPayment = this.paymentService.payments().find(payment => payment.accountNumber);

  paymentForm = this.fb.group({
    name: '',
    amount: null as number | null,
    type: 'RENT' as PaymentType,
    dueDate: '',
    apartmentId: null as number | null,
    recipientName: this.lastPayment?.recipientName ?? '',
    accountNumber: this.lastPayment?.accountNumber ?? ''
  });

  constructor() {
    effect(() => {
      const data = this.payment();
      if (data) {
        this.paymentForm.patchValue({
          name: data.name,
          amount: data.amount,
          type: data.type,
          dueDate: data.dueDate.slice(0, 10),
          apartmentId: data.apartment.id,
          recipientName: data.recipientName ?? '',
          accountNumber: data.accountNumber ?? ''
        });
      }
    });
  }

  ngOnInit() {
    this.apartmentService.loadApartments();
  }

  onSubmit() {
    const data = this.paymentForm.getRawValue();
    this.submitForm.emit({ ...data, dueDate: data.dueDate || null } as PaymentRequest);
  }
}
