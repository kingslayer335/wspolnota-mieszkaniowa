import {inject, Injectable, signal} from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import {API_CONFIG} from '../api-endpoints';
import {PaymentRequest, PaymentResponse, PaymentStatus, PaymentStatusRequest} from '@models/payment';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private http = inject(HttpClient);

  private _payments = signal<PaymentResponse[]>([]);
  public payments = this._payments.asReadonly();

  loadPayments(userId?: number) {
    this.getPayments(userId).subscribe(data => {
      this._payments.set(data);
    });
  }

  getPayments(userId?: number): Observable<PaymentResponse[]> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId.toString());

    return this.http.get<PaymentResponse[]>(API_CONFIG.payments.base, { params });
  }

  createPayment(request: PaymentRequest): Observable<PaymentResponse> {
    return this.http.post<PaymentResponse>(API_CONFIG.payments.base, request).pipe(
      tap(() => this.loadPayments())
    );
  }

  updatePayment(paymentId: number, request: PaymentRequest): Observable<PaymentResponse> {
    return this.http.put<PaymentResponse>(API_CONFIG.payments.byId(paymentId), request).pipe(
      tap(() => this.loadPayments())
    );
  }

  updateStatus(paymentId: number, status: PaymentStatus): Observable<void> {
    const body: PaymentStatusRequest = { status };
    return this.http.patch<void>(API_CONFIG.payments.status(paymentId), body).pipe(
      tap(() => this.loadPayments())
    );
  }

  deletePayment(paymentId: number): Observable<void> {
    return this.http.delete<void>(API_CONFIG.payments.byId(paymentId)).pipe(
      tap(() => this.loadPayments())
    );
  }
}
