import {inject, Injectable, signal } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {API_CONFIG} from '../api-endpoints'
import {firstValueFrom, map, Observable} from 'rxjs';
import {AttachmentResponse} from '@models/attachment';

@Injectable({ providedIn: 'root' })
export class AttachmentService {

  private http = inject(HttpClient);

  downloadFile(attachmentId: number): Observable<Blob> {
    return this.http.get(API_CONFIG.attachments.download(attachmentId), {
      responseType: 'blob'
    })
  }

  getImageUrl(attachmentId: number): Observable<string> {
    return this.downloadFile(attachmentId).pipe(
      map(blob => window.URL.createObjectURL(blob))
    );
  }

  saveBlobToDisk(blob: Blob, filename: string) {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  // backend przy edycji podmienia cały zestaw plików, więc trzeba odesłać też te już zapisane
  async convertAttachmentsToFiles(attachments: AttachmentResponse[]): Promise<File[]> {
    return Promise.all(attachments.map(async (att) => {
      const blob = await firstValueFrom(this.downloadFile(att.id));
      return new File([blob], att.fileName, { type: att.fileType });
    }));
  }

  convertToFormData<T>(request: T, files?: File[]): FormData {
    const formData = new FormData();

    const jsonBlob = new Blob([JSON.stringify(request)], { type: 'application/json' });
    formData.append('request', jsonBlob);

    if (files && files.length > 0) {
      files.forEach(file => formData.append('files', file));
    }
    return formData;
  }
}
