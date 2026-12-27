import {FormBuilder, ReactiveFormsModule} from '@angular/forms';
import {Component, effect, inject, signal} from '@angular/core';
import {UserService} from '@services/user';
import {ErrorResponse, FieldErrors} from '@models/error';

@Component({
  selector: 'app-settings-page',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './settings-page.html'
})
export class SettingsPage {
  public userService = inject(UserService);
  private fb = inject(FormBuilder).nonNullable;

  public errorMessage = signal<string | null>(null);
  public successMessage = signal<string | null>(null);
  public fieldErrors = signal<FieldErrors>({});

  profileForm = this.fb.group({
    name: '',
    surname: '',
    phone: ''
  });

  passwordForm = this.fb.group({
    oldPassword: '',
    newPassword: '',
    repeatPassword: ''
  });

  constructor() {
    effect(() => {
      const user = this.userService.currentUser();
      if (user) {
        this.profileForm.patchValue({ name: user.name, surname: user.surname, phone: user.phone });
      }
    });
  }

  saveProfile() {
    this.clearMessages();
    this.userService.updateMyProfile(this.profileForm.getRawValue()).subscribe({
      next: () => this.successMessage.set('Dane zostały zapisane'),
      error: (err) => this.showError(err.error)
    });
  }

  changePassword() {
    this.clearMessages();

    const { oldPassword, newPassword, repeatPassword } = this.passwordForm.getRawValue();
    if (newPassword !== repeatPassword) {
      this.errorMessage.set('Podane hasła nie są takie same');
      return;
    }

    this.userService.changePassword({ oldPassword, newPassword }).subscribe({
      next: () => {
        this.passwordForm.reset();
        this.successMessage.set('Hasło zostało zmienione');
      },
      error: (err) => this.showError(err.error)
    });
  }

  private showError(error: ErrorResponse) {
    if (error.errors) {
      this.fieldErrors.set(error.errors);
    } else {
      this.errorMessage.set(error.message);
    }
  }

  private clearMessages() {
    this.errorMessage.set(null);
    this.fieldErrors.set({});
    this.successMessage.set(null);
  }
}
