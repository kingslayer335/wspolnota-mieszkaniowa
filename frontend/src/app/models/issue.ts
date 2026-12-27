import {UserSummaryResponse} from '@models/user';
import {AttachmentResponse} from '@models/attachment';

export type IssueStatus = 'NEW' | 'IN_PROGRESS' | 'CLOSED';
export type IssueCategory = 'APARTMENT' | 'DOCUMENT' | 'PAYMENT' | 'OTHER' | 'ANNOUNCEMENT';
export type IssueStatusFilter = IssueStatus | 'ALL';

export const ISSUE_CATEGORY_LABELS: Record<IssueCategory, string> = {
  APARTMENT: 'Mieszkanie',
  DOCUMENT: 'Dokumenty',
  PAYMENT: 'Płatności',
  OTHER: 'Inne',
  ANNOUNCEMENT: 'Ogłoszenie'
};

export const ISSUE_STATUS_LABELS: Record<IssueStatus, string> = {
  NEW: 'Nowe',
  IN_PROGRESS: 'W toku',
  CLOSED: 'Zamknięte'
};

export interface IssueResponse {
  id: number;
  title: string;
  description: string;
  issueDate: string;
  status: IssueStatus;
  sender: UserSummaryResponse;
  category: IssueCategory;
  attachments: AttachmentResponse[];
}

export interface IssueReplyResponse {
  id: number;
  message: string;
  responder: UserSummaryResponse;
  replyDate: string;
  attachments: AttachmentResponse[];
}

export interface IssueDetailsResponse {
  id: number;
  issue: IssueResponse;
  replies: IssueReplyResponse[];
}

export interface IssueSummaryResponse {
  id: number;
  title: string;
  issueDate: string;
  category: IssueCategory;
  status: IssueStatus;
  sender: UserSummaryResponse;
}

//----//

export interface IssueRequest {
  title: string;
  description: string;
  category: IssueCategory;
  relatedEntityId?: number;
  recipientId?: number;
}

export interface IssueStatusRequest {
  status?: IssueStatus;
}

export interface IssueReplyRequest {
  message: string;
}

