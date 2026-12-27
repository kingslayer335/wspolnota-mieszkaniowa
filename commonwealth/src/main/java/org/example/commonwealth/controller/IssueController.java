package org.example.commonwealth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.issue.IssueReplyRequest;
import org.example.commonwealth.dto.request.issue.IssueRequest;
import org.example.commonwealth.dto.request.issue.IssueStatusRequest;
import org.example.commonwealth.dto.response.Issue.IssueDetailsResponse;
import org.example.commonwealth.dto.response.Issue.IssueReplyResponse;
import org.example.commonwealth.dto.response.Issue.IssueResponse;
import org.example.commonwealth.dto.response.Issue.IssueSummaryResponse;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import org.example.commonwealth.service.IssueService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/issues")
@RequiredArgsConstructor

public class IssueController {
    private final IssueService issueService;

    @PostMapping
    public ResponseEntity<IssueResponse> createIssue(@Valid @RequestPart("request") IssueRequest request,
                                                     @RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                     Principal principal) {
        IssueResponse response = issueService.createIssue(request, files, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{issueId}/replies")
    public ResponseEntity<IssueReplyResponse> replyToIssue(@PathVariable Long issueId,
                                                           @Valid @RequestPart IssueReplyRequest request,
                                                           @RequestPart(value = "files", required = false) List<MultipartFile> files,
                                                           Principal principal) {
        IssueReplyResponse response = issueService.replyToIssue(issueId, request, files, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{issueId}")
    public ResponseEntity<IssueDetailsResponse> getIssueWithReplies(@PathVariable Long issueId,
                                                                    Principal principal) {
        return ResponseEntity.ok(issueService.getIssueWithReplies(issueId, principal.getName()));
    }

    @GetMapping
    public ResponseEntity<List<IssueSummaryResponse>> getIssues(@RequestParam(required = false) Long userId,
                                                                @RequestParam(required = false) IssueStatus status,
                                                                Principal principal) {
        return ResponseEntity.ok(issueService.getFilteredIssues(userId, status, principal.getName()));
    }

    @PatchMapping("/{issueId}")
    public ResponseEntity<Void> updateStatus(@PathVariable Long issueId,
                                             @RequestBody IssueStatusRequest request,
                                             Principal principal) {
        issueService.updateStatus(issueId, request.status(), principal.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{issueId}")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long issueId) {
        issueService.deleteIssue(issueId);
        return ResponseEntity.noContent().build();
    }
}
