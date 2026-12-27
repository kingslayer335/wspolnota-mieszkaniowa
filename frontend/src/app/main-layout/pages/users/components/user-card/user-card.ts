import {Component, computed, input, output} from '@angular/core';
import {UserSummaryResponse} from '@models/user';

@Component({
  selector: 'app-user-card',
  standalone: true,
  templateUrl: './user-card.html'
})
export class UserCard {
  user = input.required<UserSummaryResponse>();
  remove = output<void>();

  isAdmin = computed(() => this.user().roles.includes('ROLE_ADMIN'));
}
