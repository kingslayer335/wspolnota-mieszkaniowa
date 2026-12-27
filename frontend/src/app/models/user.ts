export type UserRole = 'ROLE_USER' | 'ROLE_ADMIN';

export interface UserResponse {
  id: number;
  name: string;
  surname: string;
  email: string;
  phone: string;
  createdAt: string;
  roles: UserRole[];
}

export interface UserSummaryResponse {
  id: number;
  name: string;
  surname: string;
  email: string;
  roles: UserRole[];
}

//----//

export interface UserRequest {
  name: string;
  surname: string;
  email: string;
  phone: string;
  password?: string;
}

export interface UserUpdateRequest {
  name: string;
  surname: string;
  phone: string;
}

export interface PasswordChangeRequest {
  oldPassword: string;
  newPassword: string;
}
