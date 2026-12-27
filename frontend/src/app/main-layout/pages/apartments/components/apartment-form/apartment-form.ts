import { Component, inject, OnInit, input, output, effect, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApartmentRequest, ApartmentResponse } from '@models/apartment';
import { UserService } from '@services/user';
import { AttachmentService } from '@services/attachment'; // Importuj serwis

@Component({
  selector: 'app-apartment-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './apartment-form.html'
})
export class ApartmentForm implements OnInit {
  private userService = inject(UserService);
  private attachmentService = inject(AttachmentService); // Wstrzyknij serwis
  private fb = inject(FormBuilder);

  users = this.userService.users;
  apartment = input<ApartmentResponse | null>(null);
  loading = input<boolean>(false);

  submitForm = output<{ data: ApartmentRequest, files: File[] }>();
  cancel = output<void>();

  public selectedFiles = signal<File[]>([]);
  public isLoadingFiles = signal(false);

  apartmentForm = this.fb.group({
    country: ['Polska', [Validators.required]],
    city: ['Szczecin', [Validators.required]],
    street: ['', [Validators.required]],
    postalCode: ['21-370', [Validators.required, Validators.pattern(/^\d{2}-\d{3}$/)]],
    houseNumber: ['', [Validators.required]],
    apartmentNumber: [''],
    floor: [0, [Validators.required, Validators.min(-1)]],
    m2: [null as number | null, [Validators.required, Validators.min(1)]],
    ownerId: [null as number | null]
  });

  constructor() {
    effect(async () => {
      const data = this.apartment();
      if (data) {
        this.apartmentForm.patchValue({
          ...data,
          ownerId: data.owner?.id ?? null
        });

        if (data.attachments && data.attachments.length > 0) {
          this.isLoadingFiles.set(true);
          try {
            this.selectedFiles.set(await this.attachmentService.convertAttachmentsToFiles(data.attachments));
            this.isLoadingFiles.set(false);
          } catch (e) {
            // zapis zostaje zablokowany, żeby nie zgubić plików, których nie udało się pobrać
            console.error('Błąd przy pobieraniu plików mieszkania:', e);
          }
        }
      } else {
        this.apartmentForm.reset({ country: 'Polska', city: 'Szczecin', floor: 0 });
        this.selectedFiles.set([]);
      }
    });
  }

  ngOnInit() {
    this.userService.loadUsers();
  }

  onFileSelected(event: any) {
    const files: FileList = event.target.files;
    if (files) {
      const newFiles = Array.from(files);
      this.selectedFiles.update(current => [...current, ...newFiles]);
    }
  }

  removeSelectedFile(index: number) {
    // 4. Użyj update, aby usunąć plik
    this.selectedFiles.update(current => current.filter((_, i) => i !== index));
  }

  onSubmit() {
    if (this.apartmentForm.invalid) {
      this.apartmentForm.markAllAsTouched();
      return;
    }
    this.submitForm.emit({
      data: {
        ...this.apartmentForm.getRawValue(),
        apartmentNumber: this.apartmentForm.value.apartmentNumber ?? ''
      } as ApartmentRequest,
      // 5. Pobierz wartość z sygnału za pomocą ()
      files: this.selectedFiles()
    });
  }
}
