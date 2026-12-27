import {Component, inject, input, output} from '@angular/core';
import {FormBuilder, ReactiveFormsModule} from '@angular/forms';
import {UserRequest} from '@models/user';
import {FieldErrors} from '@models/error';

@Component({
  selector: 'app-user-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './user-form.html'
})
export class UserForm {
  private fb = inject(FormBuilder).nonNullable;

  loading = input<boolean>(false);
  errors = input<FieldErrors>({});

  submitForm = output<UserRequest>();
  cancel = output<void>();

  userForm = this.fb.group({
    name: '',
    surname: '',
    email: '',
    phone: '',
    password: ''
  });

  onSubmit() {
    this.submitForm.emit(this.userForm.getRawValue());
  }
}
