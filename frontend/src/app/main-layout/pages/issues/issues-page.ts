import {CommonModule} from '@angular/common';
import {IssueService} from '@services/issue';
import {Component, computed, inject, OnInit, signal} from '@angular/core';
import {
  IssueDetailsResponse,
  IssueReplyRequest,
  IssueRequest,
  IssueStatus,
  IssueStatusFilter,
  IssueStatusRequest
} from '@models/issue';
import {IssueForm} from './components/issue-form/issue-form'
import {IssueCard} from './components/issue-card/issue-card';
import {IssueDetails} from '@main-layout//pages/issues/components/issue-details/issue-details';

@Component({
  selector: 'app-issues-page',
  standalone: true,
  imports: [CommonModule, IssueCard, IssueForm, IssueDetails],
  templateUrl: './issues-page.html'
})
export class IssuesPage implements OnInit {
  public issueService = inject(IssueService);

  public selectedStatus = signal<IssueStatusFilter>('NEW');
  public sortOrder = signal<'DESC' | 'ASC'>('DESC');
  public showForm = signal(false);

  public errorMessage = signal<string | null>(null);

  //loadDetails
  public selectedIssue = signal<IssueDetailsResponse | null>(null);
  public isLoadingDetails = signal(false);

  //createIssue
  public isSubmitting = signal(false);


  filterOptions: {label: string; value: IssueStatusFilter}[] = [
    {label: 'Wszystkie', value: 'ALL'},
    {label: 'Nowe', value: 'NEW'},
    {label: 'W toku', value: 'IN_PROGRESS'},
    {label: 'Zamknięte', value: 'CLOSED'}
  ];

  public sortedIssues = computed(() => {
    const issues = this.issueService.issues();
    return [...issues].sort((a, b) => {
      const dateA = new Date(a.issueDate).getTime();
      const dateB = new Date(b.issueDate).getTime();
      return this.sortOrder() === 'DESC' ? dateB - dateA : dateA - dateB;
    });
  });

  toggleSortOrder() {
    this.sortOrder.set(this.sortOrder() === 'DESC' ? 'ASC' : 'DESC');
  }

  ngOnInit() {
    this.refreshIssues();
  }

  refreshIssues() {
    const status = this.selectedStatus();
    const request: IssueStatusRequest = status === 'ALL' ? {} : { status };
    this.issueService.loadIssues(undefined, request);
  }

  createIssue(formData: IssueRequest, files?: File[]) {
    this.isSubmitting.set(true);
    this.errorMessage.set(null);
    this.issueService.createIssue(formData, files).subscribe({
      next: (response) => {
        this.isSubmitting.set(false);
        this.showForm.set(false);
        // serwis po zapisie wczytuje całą listę, filtr musi to pokazywać
        this.selectedStatus.set('ALL');
      },
      error: (err) => {
        this.isSubmitting.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  changeStatus(newStatus: IssueStatus) {
    const current = this.selectedIssue();
    if (!current) return;
    this.errorMessage.set(null);
    this.issueService.updateStatus(current.issue.id, newStatus).subscribe({
      next: () => {
        this.selectedStatus.set('ALL');
        this.loadDetails(current.issue.id);
      },
      error: (err) => this.errorMessage.set(err.error.message)
    });
  }

  deleteIssue() {
    const current = this.selectedIssue();
    if (!current || !confirm('Usunąć zgłoszenie razem z odpowiedziami?')) return;

    this.errorMessage.set(null);
    this.issueService.deleteIssue(current.issue.id).subscribe({
      next: () => {
        this.selectedStatus.set('ALL');
        this.closeDetails();
      },
      error: (err) => this.errorMessage.set(err.error.message)
    });
  }

  openForm() {
    this.errorMessage.set(null);
    this.showForm.set(true);
  }

  filterStatus(status: IssueStatusFilter) {
    this.selectedStatus.set(status);
    this.refreshIssues();
  }

  loadDetails(issueId: number) {
    this.errorMessage.set(null);

    this.isLoadingDetails.set(true);
    this.issueService.getIssueWithReplies(issueId).subscribe({
      next: (data) => {
        this.selectedIssue.set(data);
        this.isLoadingDetails.set(false);
      }, error: (err) => {
        this.isLoadingDetails.set(false);
        this.errorMessage.set(err.error.message);
      }
    });
  }

  handleNewReply(formData: IssueReplyRequest, files: File[]) {
    const currentDetails = this.selectedIssue();
    if (!currentDetails) return;
    this.errorMessage.set(null);
    this.issueService.replyToIssue(currentDetails.issue.id, formData, files).subscribe({
      next: () => {
        // odpowiedź może zmienić status zgłoszenia
        this.loadDetails(currentDetails.issue.id);
        this.refreshIssues();
      },
      error: (err) => {
        this.errorMessage.set(err.error.message);
      }
    });
  }

  onSelectIssue(issueId: number) {
    this.loadDetails(issueId);
  }

  closeDetails() {
    this.errorMessage.set(null);
    this.selectedIssue.set(null);
  }

}
