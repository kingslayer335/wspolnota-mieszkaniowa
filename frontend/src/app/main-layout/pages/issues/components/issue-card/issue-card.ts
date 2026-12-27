import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ISSUE_CATEGORY_LABELS, ISSUE_STATUS_LABELS, IssueStatus, IssueSummaryResponse } from '@models/issue';

@Component({
  selector: 'app-issue-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './issue-card.html'
})
export class IssueCard {
  issue = input.required<IssueSummaryResponse>();

  categoryLabels = ISSUE_CATEGORY_LABELS;
  statusLabels = ISSUE_STATUS_LABELS;

  getStatusClass(status: IssueStatus) {
    switch (status) {
      case 'NEW': return 'badge-green';
      case 'IN_PROGRESS': return 'badge-blue';
      default: return 'badge-gray';
    }
  }
}
