import {UserSummaryResponse} from '@models/user';

export type PaymentStatus = 'NOT_PAID' | 'PENDING' | 'PAID' | 'REFUNDED';
export type PaymentType = 'RENT' | 'WATER' | 'ELECTRICITY' | 'GAS' | 'INTERNET' | 'OTHER';
export type PaymentStatusFilter = PaymentStatus | 'ALL';

export const PAYMENT_STATUS_LABELS: Record<PaymentStatus, string> = {
  NOT_PAID: 'Nieopłacone',
  PENDING: 'Do potwierdzenia',
  PAID: 'Opłacone',
  REFUNDED: 'Zwrócone'
};

export const PAYMENT_TYPE_LABELS: Record<PaymentType, string> = {
  RENT: 'Czynsz',
  WATER: 'Woda',
  ELECTRICITY: 'Prąd',
  GAS: 'Gaz',
  INTERNET: 'Internet',
  OTHER: 'Inne'
};

export interface ApartmentSummaryResponse {
  id: number;
  city: string;
  street: string;
  houseNumber: string;
  apartmentNumber: string;
}

export interface PaymentResponse {
  id: number;
  name: string;
  amount: number;
  type: PaymentType;
  recipientName: string | null;
  accountNumber: string | null;
  status: PaymentStatus;
  createdDate: string;
  dueDate: string;
  payer: UserSummaryResponse;
  apartment: ApartmentSummaryResponse;
}

//----//

export interface PaymentRequest {
  name: string;
  amount: number;
  type: PaymentType;
  dueDate: string | null;
  apartmentId: number;
  recipientName: string;
  accountNumber: string;
}

export interface PaymentStatusRequest {
  status: PaymentStatus;
}
