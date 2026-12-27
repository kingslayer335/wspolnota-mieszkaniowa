import {inject, Injectable, signal } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {PasswordChangeRequest, UserRequest, UserResponse, UserRole, UserSummaryResponse, UserUpdateRequest} from '@models/user';
import {API_CONFIG} from '../api-endpoints';
import {Observable, tap} from 'rxjs';
import {ApartmentResponse} from '@models/apartment';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);

  private _users = signal<UserSummaryResponse[]>([]);
  private _currentUser = signal<UserResponse | null>(null);

  public users = this._users.asReadonly();
  public currentUser = this._currentUser.asReadonly();

  loadUsers(role?: UserRole) {
    this.getUsers(role).subscribe(data => this._users.set(data));
  }

  loadMyProfile() {
    this._currentUser.set(null);
    this.getMyProfile().subscribe(data => this._currentUser.set(data));
  }

  registerUser(request: UserRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(API_CONFIG.users.base, request).pipe(
      tap(() => { this.loadUsers()})
    );
  }

  getUsers(role?: UserRole): Observable<UserSummaryResponse[]> {
    let params = new HttpParams();
    if (role) params = params.set('role', role);
    return this.http.get<UserSummaryResponse[]>(API_CONFIG.users.base, { params });
  }

  getUserProfile(userId: number): Observable<UserResponse> {
    return this.http.get<UserResponse>(API_CONFIG.users.byId(userId));
  }

  getMyProfile(): Observable<UserResponse> {
    return this.http.get<UserResponse>(API_CONFIG.users.me.profile);
  }

  getApartments(userId?: number): Observable<ApartmentResponse[]> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId.toString());

    return this.http.get<ApartmentResponse[]>(API_CONFIG.apartments.base, { params });
  }

  updateMyProfile(request: UserUpdateRequest): Observable<UserResponse> {
    return this.http.put<UserResponse>(API_CONFIG.users.me.profile, request).pipe(
      tap(response => this._currentUser.set(response))
    );
  }

  changePassword(request: PasswordChangeRequest): Observable<void> {
    return this.http.patch<void>(API_CONFIG.users.me.password, request);
  }

  deleteUser(userId: number): Observable<void> {
    return this.http.delete<void>(API_CONFIG.users.byId(userId)).pipe(
      tap(() => { this.loadUsers()})
    );
  }

}
