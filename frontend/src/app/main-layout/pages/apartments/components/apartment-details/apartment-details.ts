import {Component, inject, input, output} from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApartmentResponse } from '@models/apartment';
import {AttachmentGallery} from '../../../../../attachments/attachment-gallery';


@Component({
  selector: 'app-apartment-details',
  standalone: true,
  imports: [CommonModule, AttachmentGallery,],
  templateUrl: './apartment-details.html'
})
export class ApartmentDetails {
  apartment = input.required<ApartmentResponse>();
  isAdmin = input.required<boolean>();
  edit = output<void>();
  close = output<void>();

}
