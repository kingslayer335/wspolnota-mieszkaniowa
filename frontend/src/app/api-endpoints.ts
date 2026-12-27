import { environment } from '../environments/environment';

const BASE_URL = environment.apiUrl;

export const API_CONFIG = {
  auth: {
    login: `${BASE_URL}/auth`,
  },

  users: {
    base: `${BASE_URL}/users`,
    byId: (userId: number) => `${BASE_URL}/users/${userId}`,
    me: {
      profile: `${BASE_URL}/users/me`,
      password: `${BASE_URL}/users/me/password`,
    }
  },

  issues: {
    base: `${BASE_URL}/issues`,
    byId: (issueId: number)=> `${BASE_URL}/issues/${issueId}`,
    reply: (issueId: number) => `${BASE_URL}/issues/${issueId}/replies`,
    withReplies: (issueId: number) => `${BASE_URL}/issues/${issueId}`,
  },

  documents: {
    base: `${BASE_URL}/documents`,
    byId: (documentId: number) => `${BASE_URL}/documents/${documentId}`,
  },

  apartments: {
    base: `${BASE_URL}/apartments`,
    byId: (apartmentId: number) => `${BASE_URL}/apartments/${apartmentId}`,
    assignOwner: (apartmentId: number) => `${BASE_URL}/apartments/${apartmentId}/owner`,
  },

  payments: {
    base: `${BASE_URL}/payments`,
    byId: (paymentId: number) => `${BASE_URL}/payments/${paymentId}`,
    status: (paymentId: number) => `${BASE_URL}/payments/${paymentId}/status`,
  },
  notifications: {
    base: `${BASE_URL}/notifications`,
    subscribe: (userId: number) => `${BASE_URL}/notifications/subscribe/${userId}`,
    markRead: (notificationId: number) => `${BASE_URL}/notifications/${notificationId}/read`,
  },

  attachments: {
    download: (attachmentId: number) => `${BASE_URL}/attachments/${attachmentId}`,
  }
};
