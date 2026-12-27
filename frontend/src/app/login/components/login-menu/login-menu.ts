import {Component, inject, signal} from '@angular/core';
import {Router} from '@angular/router';
import {AuthService} from '@services/auth';
import {FormBuilder, FormsModule, ReactiveFormsModule, Validators} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {AuthRequest} from '@models/auth';

@Component({
  selector: 'app-login-menu',
  templateUrl: './login-menu.html',
  imports: [FormsModule, CommonModule, ReactiveFormsModule],
  standalone: true
})
export class LoginMenu {
  private formBuilder = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  isLoading = signal(false);
  errorMessage= signal<string | null>(null);

  loginForm = this.formBuilder.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  onLogin() {
    if (this.loginForm.valid) {
      this.isLoading.set(true);
      this.errorMessage.set(null);

      const request = this.loginForm.getRawValue() as AuthRequest;
      this.authService.login(request).subscribe({
        next: () => {
          this.router.navigate([''])
        },
        error: (err) => {
          this.isLoading.set(false);
          this.errorMessage.set(err.error?.message ?? 'Brak połączenia z serwerem');
        }
      })
    }
  }
}
