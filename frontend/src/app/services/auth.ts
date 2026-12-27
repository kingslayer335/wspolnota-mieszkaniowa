import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import {Observable, tap} from 'rxjs';
import { AuthResponse, AuthRequest } from '@models/auth';
import {API_CONFIG} from '../api-endpoints';
import {Router} from '@angular/router';

@Injectable({ providedIn: 'root' })
export class AuthService {
  public router = inject(Router);
  private http = inject(HttpClient);

  private _token = signal<string | null>(localStorage.getItem('token'));
  private _username = signal<string | null>(localStorage.getItem('username'));
  private _roles = signal<string[]>(JSON.parse(localStorage.getItem('roles') || '[]'));
  public isAdmin = computed(() => this._roles().includes('ROLE_ADMIN'));

  public isAuthenticated = computed(() => !!this._token());
  public currentUser = computed(() => this._username());

  login(credentials: AuthRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(API_CONFIG.auth.login, credentials).pipe(
      tap(response => {
        this.setSession(response);
      })
    );
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
    localStorage.removeItem('roles');
    this._token.set(null);
    this._username.set(null);
    this._roles.set([]);
    this.router.navigate(['/login']);
  }

  private setSession(auth: AuthResponse) {
    localStorage.setItem('token', auth.token);
    localStorage.setItem('username', auth.username);
    localStorage.setItem('roles', JSON.stringify(auth.roles));
    this._token.set(auth.token);
    this._username.set(auth.username);
    this._roles.set(auth.roles);
  }

  getToken(): string | null {
    return this._token();
  }
}
