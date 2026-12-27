import { Component, computed, inject, input, OnInit, output, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ISSUE_CATEGORY_LABELS, IssueCategory, IssueRequest } from '@models/issue';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '@services/auth';
import { ApartmentService } from '@services/apartment';
import { DocumentService } from '@services/document';
import { PaymentService } from '@services/payment';

@Component({
  selector: 'app-issue-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './issue-form.html',
})
export class IssueForm implements OnInit {
  private fb = inject(FormBuilder).nonNullable;
  public authService = inject(AuthService);
  private apartmentService = inject(ApartmentService);
  private documentService = inject(DocumentService);
  private paymentService = inject(PaymentService);

  loading = input(false);

  categoryLabels = ISSUE_CATEGORY_LABELS;
  // ogłoszenie wybiera się polem "Wyślij do wszystkich", nie z listy kategorii
  categories = (Object.keys(ISSUE_CATEGORY_LABELS) as IssueCategory[]).filter(c => c !== 'ANNOUNCEMENT');

  submitForm = output<{data: IssueRequest, files: File[]}>();
  cancel = output<void>();

  issueForm = this.fb.group({
    title: ['', [Validators.required]],
    description: ['', [Validators.required]],
    category: ['OTHER' as IssueCategory],
    relatedEntityId: [null as number | null],
    recipientId: [null as number | null],
    toEveryone: [false],
  });

  public selectedFiles = signal<File[]>([]);

  private category = toSignal(this.issueForm.controls.category.valueChanges, { initialValue: 'OTHER' as IssueCategory });

  // czego dotyczy zgłoszenie - lista zależy od wybranej kategorii
  relatedOptions = computed<{ id: number; label: string }[]>(() => {
    switch (this.category()) {
      case 'APARTMENT':
        return this.apartmentService.apartments().map(a => ({
          id: a.id,
          label: `${a.street} ${a.houseNumber}${a.apartmentNumber ? '/' + a.apartmentNumber : ''}, ${a.city}`
        }));
      case 'DOCUMENT':
        return this.documentService.documents().map(d => ({ id: d.id, label: d.name }));
      case 'PAYMENT':
        return this.paymentService.payments().map(p => ({ id: p.id, label: `${p.name} (${p.amount.toFixed(2)} zł)` }));
      default:
        return [];
    }
  });

  ngOnInit() {
    this.apartmentService.loadApartments();
    this.documentService.loadDocuments();
    this.paymentService.loadPayments();
  }

  onCategoryChange() {
    this.issueForm.controls.relatedEntityId.setValue(null);
  }

  onFileSelected(event: any) {
    const files = (event.target as HTMLInputElement).files;
    if (files) {
      const newFiles = Array.from(files);
      this.selectedFiles.update(current => [...current, ...newFiles]);
    }
  }

  removeSelectedFile(index: number) {
    this.selectedFiles.update(current => current.filter((_, i) => i !== index));
  }

  onSubmit() {
    if (this.issueForm.invalid) {
      this.issueForm.markAllAsTouched();
      return;
    }

    const { toEveryone, ...issue } = this.issueForm.getRawValue();
    const data = toEveryone ? { ...issue, category: 'ANNOUNCEMENT', relatedEntityId: null } : issue;

    this.submitForm.emit({
      data: data as IssueRequest,
      files: this.selectedFiles()
    });
  }
}
