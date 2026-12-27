import {Component, input, output} from '@angular/core';
import {CommonModule} from '@angular/common';
import {DOCUMENT_TYPE_LABELS, DocumentResponse} from '@models/document';
import {AttachmentGallery} from '../../../../../attachments/attachment-gallery';

@Component({
  selector: 'app-document-details',
  standalone: true,
  imports: [CommonModule, AttachmentGallery],
  templateUrl: './document-details.html'
})
export class DocumentDetails {
  document = input.required<DocumentResponse>();
  isAdmin = input.required<boolean>();
  typeLabels = DOCUMENT_TYPE_LABELS;

  edit = output<void>();
  remove = output<void>();
  close = output<void>();
}
