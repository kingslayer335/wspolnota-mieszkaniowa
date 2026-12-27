import {Component, computed, inject, input, output, signal} from '@angular/core';
import { CommonModule } from '@angular/common';
import { IssueDetailsResponse, IssueReplyRequest, IssueStatus } from '@models/issue';
import { AuthService } from '@services/auth';
import {AttachmentGallery} from '../../../../../attachments/attachment-gallery';

@Component({
  selector: 'app-issue-details',
  standalone: true,
  imports: [CommonModule, AttachmentGallery],
  templateUrl: './issue-details.html'
})
export class IssueDetails {
  public authService = inject(AuthService);

  // Signal Input (Wymagany)
  data = input.required<IssueDetailsResponse>();

  isAnnouncement = computed(() => this.data().issue.category === 'ANNOUNCEMENT');

  errorMessage = input<string | null>(null);

  // New Output API
  deleteIssue = output<void>();
  close = output<void>();
  sendReply = output<{ data: IssueReplyRequest, files: File[] }>();
  changeStatus = output<IssueStatus>();

  public selectedFiles = signal<File[]>([]);

  onChangeStatus(newStatus: IssueStatus) {
    if (newStatus === this.data().issue.status) return;
    this.changeStatus.emit(newStatus);
  }

  onFileSelected(event: any) {
    const files: FileList = event.target.files;
    if (files) {
      const newFiles = Array.from(files);
      this.selectedFiles.update(current => [...current, ...newFiles]);
    }
  }

  removeFile(index: number) {
    this.selectedFiles.update(current => current.filter((_, i) => i !== index));
  }

  onReply(input: HTMLTextAreaElement) {
    const message = input.value.trim();
    if (!message && this.selectedFiles().length === 0) return;

    const replyData: IssueReplyRequest = {
      message: message
    };

    this.sendReply.emit({
      data: replyData,
      files: this.selectedFiles()
    });

    input.value = '';
    this.selectedFiles.set([]);
  }
}
