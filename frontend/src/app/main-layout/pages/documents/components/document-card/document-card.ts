import {Component, input} from '@angular/core';
import {CommonModule} from '@angular/common';
import {DOCUMENT_TYPE_LABELS, DocumentResponse} from '@models/document';

@Component({
  selector: 'app-document-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './document-card.html'
})
export class DocumentCard {
  document = input.required<DocumentResponse>();
  typeLabels = DOCUMENT_TYPE_LABELS;
}
