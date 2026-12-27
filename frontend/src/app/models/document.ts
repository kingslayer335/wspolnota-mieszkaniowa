import {UserSummaryResponse} from '@models/user';
import {AttachmentResponse} from '@models/attachment';

export type DocumentType = 'CONTRACT' | 'INVOICE' | 'RECEIPT' | 'REPORT' | 'OTHER';
export type DocumentTypeFilter = DocumentType | 'ALL';

export const DOCUMENT_TYPE_LABELS: Record<DocumentType, string> = {
  CONTRACT: 'Umowa',
  INVOICE: 'Faktura',
  RECEIPT: 'Rachunek',
  REPORT: 'Raport',
  OTHER: 'Inne'
};

export interface DocumentResponse {
  id: number;
  name: string;
  documentType: DocumentType;
  documentDate: string;
  owner: UserSummaryResponse;
  attachments: AttachmentResponse[];
}

//----//

export interface DocumentRequest {
  name: string;
  documentType: DocumentType;
  userId: number;
}
