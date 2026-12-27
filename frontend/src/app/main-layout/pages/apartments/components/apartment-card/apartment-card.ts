import { Component, input, output } from '@angular/core';
import { ApartmentResponse } from '@models/apartment';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-apartment-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './apartment-card.html'
})
export class ApartmentCard {
  apartment = input.required<ApartmentResponse>();

  select = output<number>();

  onCardClick() {
    this.select.emit(this.apartment().id);
  }
}
