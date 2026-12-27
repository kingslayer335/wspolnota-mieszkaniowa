import {UserSummaryResponse} from './user';
import {AttachmentResponse} from '@models/attachment';

export type UserRole = 'ADMIN' | 'USER';

export interface ApartmentResponse {
  country: string;
  postalCode: string;
  street: string;
  city: string;
  houseNumber: string;
  apartmentNumber: string;
  propertyOfOwnerSince: string;
  createdAt: string;
  attachments: AttachmentResponse[];

  id: number;
  floor: number | null;
  m2: number;

  owner: UserSummaryResponse;
}

export interface ApartmentRequest {
  country: string;
  postalCode: string;
  street: string;
  city: string;
  houseNumber: string;
  apartmentNumber: string;

  floor: number | null;
  m2: number;

  ownerId: number | null;
}

