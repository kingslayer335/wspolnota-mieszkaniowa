import {Component, inject, OnInit, signal} from '@angular/core';
import {UserService} from '@services/user';
import {UserRequest} from '@models/user';
import {FieldErrors} from '@models/error';
import {UserCard} from './components/user-card/user-card';
import {UserForm} from './components/user-form/user-form';

@Component({
  selector: 'app-users-page',
  standalone: true,
  imports: [UserCard, UserForm],
  templateUrl: './users-page.html'
})
export class UsersPage implements OnInit {
  public userService = inject(UserService);

  public showForm = signal(false);
  public isSubmitting = signal(false);
  public errorMessage = signal<string | null>(null);
  public fieldErrors = signal<FieldErrors>({});

  ngOnInit() {
    this.userService.loadUsers();
  }

  registerUser(data: UserRequest) {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.fieldErrors.set({});

    this.userService.registerUser(data).subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.showForm.set(false);
      },
      error: (err) => {
        this.isSubmitting.set(false);
        if (err.error.errors) {
          this.fieldErrors.set(err.error.errors);
        } else {
          this.errorMessage.set(err.error.message);
        }
      }
    });
  }

  deleteUser(userId: number) {
    if (!confirm('Usunąć tego użytkownika?')) return;

    this.errorMessage.set(null);
    this.userService.deleteUser(userId).subscribe({
      error: (err) => this.errorMessage.set(err.error.message)
    });
  }

  toggleForm(visible: boolean) {
    this.errorMessage.set(null);
    this.fieldErrors.set({});
    this.showForm.set(visible);
  }
}
