import {Component, inject, signal} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ApartmentService} from '@services/apartment';
import {ApartmentCard} from '@main-layout//pages/apartments/components/apartment-card/apartment-card';
import {ApartmentRequest, ApartmentResponse} from '@models/apartment';
import {ApartmentForm} from '@main-layout//pages/apartments/components/apartment-form/apartment-form';
import {AuthService} from '@services/auth';
import {ApartmentDetails} from '@main-layout//pages/apartments/components/apartment-details/apartment-details';

@Component({
  selector: 'app-apartments-page',
  standalone: true,
  imports: [CommonModule, ApartmentCard, ApartmentForm, ApartmentDetails],
  templateUrl: './apartments-page.html'
})
export class ApartmentsPage {
  authService = inject(AuthService);
  public apartmentService = inject(ApartmentService);
  public errorMessage = signal<string | null>(null);
  public showForm = signal(false);

  //loadDetails
  public selectedApartment = signal<ApartmentResponse | null>(null);
  public isLoadingDetails = signal(false);

  //createApartment
  public isSubmitting = signal(false);

  ngOnInit() {
    this.apartmentService.loadApartments(undefined);
  }

  createApartment(formData: ApartmentRequest, files?: File[]) {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.apartmentService.createApartment(formData, files).subscribe({
      next: (response) => {
        this.isSubmitting.set(false);
        this.showForm.set(false);
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  updateApartment(formData: ApartmentRequest, apartmentId: number, files?: File[]) {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    this.apartmentService.updateApartment(apartmentId, formData, files).subscribe({
      next: (response) => {
        this.selectedApartment.set(response);
        this.isSubmitting.set(false);
        this.showForm.set(false);
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  assignOrChangeOwner(apartmentId: number, ownerId: number) {
    this.isSubmitting.set(true);
    this.apartmentService.assignOrChangeOwner(apartmentId, ownerId).subscribe({
      next: (response) => {
        this.isSubmitting.set(false);
      },
      error: (err) => {
        this.errorMessage.set(err.error.message);
      }
    });
  }

  loadDetails(apartmentId: number) {
    this.errorMessage.set(null);

    this.isLoadingDetails.set(true);
    this.apartmentService.getApartmentById(apartmentId).subscribe({
      next: (data) => {
        this.selectedApartment.set(data);
        this.isLoadingDetails.set(false);
      }, error: (err) => {
        this.isLoadingDetails.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  onFormSubmit(event: {data: ApartmentRequest, files?: File[]}) {
    const selectedId = this.selectedApartment()?.id;

    if (selectedId) {
      // Jeśli mamy zaznaczony apartament, to znaczy że kliknęliśmy "Edytuj"
      this.updateApartment(event.data, selectedId, event.files);
    } else {
      // Jeśli nie, to znaczy że kliknęliśmy "Nowa nieruchomość"
      this.createApartment(event.data, event.files);
    }
  }

  onSelectApartment(apartmentId: number) {
    this.loadDetails(apartmentId);
  }

  closeDetails() {
    this.selectedApartment.set(null);
  }

}
