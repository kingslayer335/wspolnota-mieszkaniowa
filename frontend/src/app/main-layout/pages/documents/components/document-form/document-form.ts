import {Component, effect, inject, input, OnInit, output, signal} from '@angular/core';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {DOCUMENT_TYPE_LABELS, DocumentRequest, DocumentResponse, DocumentType} from '@models/document';
import {AttachmentService} from '@services/attachment';
import {UserService} from '@services/user';

@Component({
  selector: 'app-document-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './document-form.html'
})
export class DocumentForm implements OnInit {
  private userService = inject(UserService);
  private attachmentService = inject(AttachmentService);
  private fb = inject(FormBuilder);

  users = this.userService.users;
  document = input<DocumentResponse | null>(null);
  loading = input<boolean>(false);

  submitForm = output<{ data: DocumentRequest, files: File[] }>();
  cancel = output<void>();

  typeLabels = DOCUMENT_TYPE_LABELS;
  types = Object.keys(DOCUMENT_TYPE_LABELS) as DocumentType[];

  public selectedFiles = signal<File[]>([]);
  public isLoadingFiles = signal(false);
  public filesError = signal<string | null>(null);

  documentForm = this.fb.group({
    name: ['', [Validators.required]],
    documentType: ['CONTRACT' as DocumentType, [Validators.required]],
    userId: [null as number | null, [Validators.required]]
  });

  constructor() {
    effect(async () => {
      const data = this.document();
      if (!data) return;

      this.documentForm.patchValue({
        name: data.name,
        documentType: data.documentType,
        userId: data.owner.id
      });

      this.isLoadingFiles.set(true);
      try {
        this.selectedFiles.set(await this.attachmentService.convertAttachmentsToFiles(data.attachments));
        this.isLoadingFiles.set(false);
      } catch (e) {
        // zapis zostaje zablokowany, żeby nie zgubić plików, których nie udało się pobrać
        this.filesError.set('Nie udało się pobrać zapisanych plików');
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
      this.filesError.set(null);
    }
  }

  removeSelectedFile(index: number) {
    this.selectedFiles.update(current => current.filter((_, i) => i !== index));
  }

  onSubmit() {
    if (this.documentForm.invalid) {
      this.documentForm.markAllAsTouched();
      return;
    }
    if (this.selectedFiles().length === 0) {
      this.filesError.set('Dodaj przynajmniej jeden plik');
      return;
    }

    this.submitForm.emit({
      data: this.documentForm.getRawValue() as DocumentRequest,
      files: this.selectedFiles()
    });
  }
}
