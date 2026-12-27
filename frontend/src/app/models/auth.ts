import {UserRole} from '@models/user';

export interface AuthResponse {
  token: string;
  type: string;
  username: string;
  roles: UserRole[];
}
export interface AuthRequest {
  email: string;
  password: string;
}

export function createAuthResponse(token: string, username: string): AuthResponse {
  return {
    roles: [],
    token, type: "Bearer", username
  };
}
