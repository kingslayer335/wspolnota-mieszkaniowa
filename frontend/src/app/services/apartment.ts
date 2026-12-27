import { inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import {API_CONFIG} from '../api-endpoints'
import { ApartmentRequest, ApartmentResponse } from '@models/apartment';
import {AttachmentService} from '@services/attachment';

@Injectable({ providedIn: 'root' })
export class ApartmentService {
  private http = inject(HttpClient);
  private attachmentService = inject(AttachmentService);

  private _apartments = signal<ApartmentResponse[]>([]);
  public apartments = this._apartments.asReadonly();

  loadApartments(userId?: number) {
    this.getApartments(userId).subscribe(data => {
      this._apartments.set(data);
    });
  }

  createApartment(request: ApartmentRequest, files?: File[]): Observable<ApartmentResponse> {
    const data = this.attachmentService.convertToFormData(request, files);
    return this.http.post<ApartmentResponse>(API_CONFIG.apartments.base, data).pipe(
      tap(() => this.loadApartments())
    );
  }

  updateApartment(apartmentId: number, request: ApartmentRequest, files?: File[]): Observable<ApartmentResponse> {
    const data = this.attachmentService.convertToFormData(request, files);
    return this.http.put<ApartmentResponse>(API_CONFIG.apartments.byId(apartmentId), data).pipe(
      tap(() => this.loadApartments())
    );
  }

  assignOrChangeOwner(apartmentId: number, ownerId: number): Observable<string> {
    const params = new HttpParams().set('ownerId', ownerId.toString());
    return this.http.patch(API_CONFIG.apartments.assignOwner(apartmentId), null, {
      params,
      responseType: 'text'
    }).pipe(
      tap(() => this.loadApartments())
    );
  }

  getApartments(userId?: number): Observable<ApartmentResponse[]> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId.toString());

    return this.http.get<ApartmentResponse[]>(API_CONFIG.apartments.base, { params });
  }

  getApartmentById(apartmentId: number): Observable<ApartmentResponse> {
    return this.http.get<ApartmentResponse>(API_CONFIG.apartments.byId(apartmentId));
  }
}
