export type NotificationType =
  | 'USER_PASSWORD_CHANGE'
  | 'USER_PROFILE_UPDATE'
  | 'ISSUE_CREATE'
  | 'ISSUE_CREATE_ADMIN'
  | 'ISSUE_STATUS_CHANGE'
  | 'ISSUE_STATUS_CLOSED'
  | 'ISSUE_REPLY'
  | 'APARTMENT_UPDATE'
  | 'APARTMENT_OWNER_ASSIGNMENT'
  | 'DOCUMENT_CREATE'
  | 'DOCUMENT_UPDATE'
  | 'DOCUMENT_DELETE'
  | 'PAYMENT_CREATE'
  | 'PAYMENT_REPORTED_ADMIN'
  | 'PAYMENT_STATUS_CHANGE'
  | 'ISSUE_ANNOUNCEMENT';
export type NotificationStatus = 'SENT' | 'SEEN';

export interface NotificationResponse {
  id: number;
  message: string;
  createdAt: string;
  targetId: number;
  type: NotificationType;
  status: NotificationStatus;
}

