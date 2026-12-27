import { inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { API_CONFIG } from '../api-endpoints';
import {
  DocumentRequest,
  DocumentResponse,
  DocumentType
} from '@models/document';
import {AttachmentService} from '@services/attachment';

@Injectable({ providedIn: 'root' })
export class DocumentService {
  private http = inject(HttpClient);
  private attachmentService = inject(AttachmentService);

  private _documents = signal<DocumentResponse[]>([]);
  public documents = this._documents.asReadonly();

  loadDocuments(type?: DocumentType, ownerId?: number) {
    this.getDocuments(type, ownerId).subscribe(data => {
      this._documents.set(data);
    });
  }

  getDocuments(type?: DocumentType, userId?: number): Observable<DocumentResponse[]> {
    let params = new HttpParams();
    if (type) params = params.set('type', type);
    if (userId) params = params.set('userId', userId.toString());

    return this.http.get<DocumentResponse[]>(API_CONFIG.documents.base, { params });
  }

  createDocument(request: DocumentRequest, files?: File[]): Observable<DocumentResponse> {
    const data = this.attachmentService.convertToFormData(request, files);
    return this.http.post<DocumentResponse>(API_CONFIG.documents.base, data).pipe(
      tap(() => this.loadDocuments())
    );
  }

  updateDocument(documentId: number, request: DocumentRequest, files?: File[]): Observable<DocumentResponse> {
    const data = this.attachmentService.convertToFormData(request, files);
    return this.http.put<DocumentResponse>(API_CONFIG.documents.byId(documentId), data).pipe(
      tap(() => this.loadDocuments())
    );
  }

  getDocumentDetails(id: number): Observable<DocumentResponse> {
    return this.http.get<DocumentResponse>(API_CONFIG.documents.byId(id));
  }

  deleteDocument(id: number): Observable<void> {
    return this.http.delete<void>(API_CONFIG.documents.byId(id)).pipe(
      tap(() => this.loadDocuments())
    );
  }

}
