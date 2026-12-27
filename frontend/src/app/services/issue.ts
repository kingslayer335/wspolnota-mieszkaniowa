import {inject, Injectable, signal } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {
  IssueDetailsResponse,
  IssueReplyRequest, IssueReplyResponse,
  IssueRequest,
  IssueResponse, IssueStatus, IssueStatusRequest,
  IssueSummaryResponse
} from '@models/issue';
import {API_CONFIG} from '../api-endpoints';
import {Observable, tap} from 'rxjs';
import {AttachmentService} from '@services/attachment';

@Injectable({ providedIn: 'root' })
export class IssueService {
  private http = inject(HttpClient);
  private attachmentService = inject(AttachmentService);

  private _issues = signal<IssueSummaryResponse[]>([]);
  public issues = this._issues.asReadonly();

  loadIssues(userId?: number, statusRequest?: IssueStatusRequest) {
    this.getIssues(userId, statusRequest).subscribe({
      next: (data) => this._issues.set(data),
      error: (err) => {
        this._issues.set([]);
      }
    });
  }

  createIssue(request: IssueRequest, files?: File[]): Observable<IssueResponse> {
    const data = this.attachmentService.convertToFormData(request, files)
    return this.http.post<IssueResponse>(API_CONFIG.issues.base, data).pipe(
      tap(() => this.loadIssues(undefined)));
  }

  replyToIssue(issueId: number, request: IssueReplyRequest, files?: File[]): Observable<IssueReplyResponse> {
    const data = this.attachmentService.convertToFormData(request, files)
    return this.http.post<IssueReplyResponse>(API_CONFIG.issues.reply(issueId), data);
  }

  getIssueWithReplies(issueId: number): Observable<IssueDetailsResponse> {
    return this.http.get<IssueDetailsResponse>(API_CONFIG.issues.withReplies(issueId));
 }

  getIssues(userId?: number, statusRequest?: IssueStatusRequest): Observable<IssueSummaryResponse[]> {
    let params = new HttpParams();
    if (userId) params = params.set('userId', userId.toString());
    if (statusRequest?.status) params = params.set('status', statusRequest.status);
    return this.http.get<IssueSummaryResponse[]>(API_CONFIG.issues.base, { params });
  }

  updateStatus(issueId: number, status: IssueStatus): Observable<void> {
    const body: IssueStatusRequest = { status };
    return this.http.patch<void>(API_CONFIG.issues.byId(issueId), body).pipe(
      tap(() => this.loadIssues(undefined)));
  }

  deleteIssue(issueId: number): Observable<void> {
    return this.http.delete<void>(API_CONFIG.issues.byId(issueId)).pipe(
      tap(() => this.loadIssues(undefined)));
  }

}
