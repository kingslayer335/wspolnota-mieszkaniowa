import {Component, computed, inject, OnInit, signal} from '@angular/core';
import {AuthService} from '@services/auth';
import {DocumentService} from '@services/document';
import {DOCUMENT_TYPE_LABELS, DocumentRequest, DocumentResponse, DocumentType, DocumentTypeFilter} from '@models/document';
import {DocumentCard} from './components/document-card/document-card';
import {DocumentForm} from './components/document-form/document-form';
import {DocumentDetails} from './components/document-details/document-details';

@Component({
  selector: 'app-documents-page',
  standalone: true,
  imports: [DocumentCard, DocumentForm, DocumentDetails],
  templateUrl: './documents-page.html'
})
export class DocumentsPage implements OnInit {
  public authService = inject(AuthService);
  public documentService = inject(DocumentService);

  public selectedType = signal<DocumentTypeFilter>('ALL');
  public selectedDocument = signal<DocumentResponse | null>(null);
  public showForm = signal(false);
  public isSubmitting = signal(false);
  public errorMessage = signal<string | null>(null);

  filterOptions: {label: string; value: DocumentTypeFilter}[] = [
    {label: 'Wszystkie', value: 'ALL'},
    ...(Object.keys(DOCUMENT_TYPE_LABELS) as DocumentType[]).map(type => ({label: DOCUMENT_TYPE_LABELS[type], value: type}))
  ];

  public filteredDocuments = computed(() => {
    const type = this.selectedType();
    return this.documentService.documents().filter(doc => type === 'ALL' || doc.documentType === type);
  });

  ngOnInit() {
    this.documentService.loadDocuments();
  }

  onFormSubmit(event: {data: DocumentRequest, files: File[]}) {
    const selectedId = this.selectedDocument()?.id;
    const request = selectedId
      ? this.documentService.updateDocument(selectedId, event.data, event.files)
      : this.documentService.createDocument(event.data, event.files);

    this.isSubmitting.set(true);
    this.errorMessage.set(null);

    request.subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.closeAll();
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  deleteDocument(documentId: number) {
    if (!confirm('Usunąć ten dokument?')) return;

    this.documentService.deleteDocument(documentId).subscribe({
      next: () => this.closeAll(),
      error: (err) => {
        this.closeAll();
        this.errorMessage.set(err.error.message);
      }
    });
  }

  openNewForm() {
    this.closeAll();
    this.showForm.set(true);
  }

  closeAll() {
    this.showForm.set(false);
    this.selectedDocument.set(null);
    this.errorMessage.set(null);
  }
}
