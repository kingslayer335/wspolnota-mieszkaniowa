package org.example.commonwealth.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.commonwealth.dto.request.issue.IssueReplyRequest;
import org.example.commonwealth.dto.request.issue.IssueRequest;
import org.example.commonwealth.dto.request.issue.IssueStatusRequest;
import org.example.commonwealth.dto.response.Issue.IssueDetailsResponse;
import org.example.commonwealth.dto.response.Issue.IssueReplyResponse;
import org.example.commonwealth.dto.response.Issue.IssueResponse;
import org.example.commonwealth.dto.response.Issue.IssueSummaryResponse;
import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.IssueReply;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.issue.IssueReplyStatus;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.entity.interfaces.Ownable;
import org.example.commonwealth.exception.*;
import org.example.commonwealth.mapper.IssueMapper;
import org.example.commonwealth.repository.IssueReplyRepository;
import org.example.commonwealth.repository.IssueRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class IssueService {
    private final IssueRepository issueRepository;
    private final IssueReplyRepository issueReplyRepository;
    private final UserService userService;
    private final ApartmentService apartmentService;
    private final DocumentService documentService;
    private final PaymentService paymentService;
    private final IssueMapper issueMapper;
    private final AttachmentService attachmentService;
    private final SecurityService securityService;
    private final NotificationService notificationService;

    @Transactional
    public IssueResponse createIssue(IssueRequest request, List<MultipartFile> files, String email) {
        User user = userService.findUserByEmail(email);
        validateIssueRequirements(request, user);
        IssueCategory category = request.category();
        Long relatedEntityId = request.relatedEntityId();
        Issue issue = issueMapper.toEntity(request);
        issue.setSender(user);
        issue.setCategory(category);
        issue.setStatus(IssueStatus.NEW);
        issue.setRelatedEntityId(relatedEntityId);
        if (request.recipientId() != null) {
            issue.setRecipient(userService.findUserById(request.recipientId()));
        }
        attachmentService.handleAttachments(issue, files);
        Issue savedIssue = issueRepository.save(issue);
        if (issue.isAnnouncement()) {
            notificationService.sendNotificationToAllUsers(savedIssue.getId(), NotificationType.ISSUE_ANNOUNCEMENT);
        } else {
            notificationService.sendNotification(NotificationType.ISSUE_CREATE_ADMIN, savedIssue.getId());
            notificationService.sendNotification(issue.getOwner().getId(), NotificationType.ISSUE_CREATE, savedIssue.getId());
        }
        return issueMapper.toIssueResponse(savedIssue);
    }

    @Transactional
    public IssueReplyResponse replyToIssue(Long issueId, IssueReplyRequest request, List<MultipartFile> files, String responderEmail) {
        Issue issue = findById(issueId);
        if (issue.getStatus() == IssueStatus.CLOSED) {
            throw new ConflictException("issue.already_closed");
        }
        if (issue.isAnnouncement()) {
            throw new ConflictException("issue.announcement_reply");
        }
        User responder = userService.findUserByEmail(responderEmail);
        securityService.validateOwnershipByResource(responder, issue);
        IssueReply reply = issueMapper.toReplyEntity(request);
        reply.setStatus(IssueReplyStatus.SENT);
        reply.setIssue(issue);
        reply.setResponder(responder);
        validateUserIssueReplyRestrictions(issue, responder);
        updateReplyStatusIfLastReplySent(issue, responder);
        updateIssueStatusOnReply(issue, responder);
        attachmentService.handleAttachments(reply, files);
        createNotificationForReply(reply);
        return issueMapper.toIssueReplyResponse(issueReplyRepository.save(reply));
    }

    @Transactional
    public void updateStatus(Long issueId, IssueStatus status, String email) {
        User user = userService.findUserByEmail(email);
        Issue issue = findById(issueId);
        securityService.validateOwnershipByResource(user, issue);
        if (issue.getStatus() == status) {
            throw new ConflictException("issue.bad_status");
        }
        NotificationType type = status == IssueStatus.CLOSED ? NotificationType.ISSUE_STATUS_CLOSED : NotificationType.ISSUE_STATUS_CHANGE;
        notificationService.sendNotification(issue.getSender().getId(), type, issue.getId());
        issue.setStatus(status);
        issueRepository.save(issue);
    }

    @Transactional
    public void deleteIssue(Long issueId) {
        Issue issue = findById(issueId);
        issueReplyRepository.deleteAll(issueReplyRepository.findByIssueOrderByReplyDateAsc(issue));
        issueRepository.delete(issue);
    }

    private void updateIssueStatusOnReply(Issue issue, User responder) {
        if (issue.getStatus() == IssueStatus.NEW && !issue.getSender().equals(responder)) {
            issue.setStatus(IssueStatus.IN_PROGRESS);
            issueRepository.save(issue);
        }
    }

    private void updateReplyStatusIfLastReplySent(Issue issue, User currentUser) {
        issueReplyRepository.findFirstByIssueOrderByReplyDateDesc(issue)
                .filter(reply -> reply.getStatus() == IssueReplyStatus.SENT)
                .filter(reply -> !reply.getResponder().equals(currentUser))
                .ifPresent(reply -> reply.setStatus(IssueReplyStatus.SEEN));
    }

    public void createNotificationForReply(IssueReply reply) {
        if (!shouldSendNotificationForReply(reply.getIssue(), reply.getResponder())) {
            return;
        }
        Issue issue = reply.getIssue();
        User recipient = issue.getSender().equals(reply.getResponder()) ? issue.getRecipient() : issue.getSender();
        if (recipient != null) {
            notificationService.sendNotification(recipient.getId(), NotificationType.ISSUE_REPLY, issue.getId());
        }
    }

    // walidacje

    private void validateIssueRequirements(IssueRequest request, User user) {
        if (request.category() == IssueCategory.ANNOUNCEMENT && !securityService.isAdmin(user)) {
            throw new UnauthorizedException("sys.access_denied");
        }
        if (request.relatedEntityId() != null && request.category() != IssueCategory.OTHER) {
            Ownable resource = switch (request.category()) {
                case APARTMENT -> apartmentService.findById(request.relatedEntityId());
                case DOCUMENT -> documentService.findById(request.relatedEntityId());
                case PAYMENT -> paymentService.findById(request.relatedEntityId());
                default -> throw new BadRequestException("issue.bad_category");
            };
            securityService.validateOwnershipByResource(user, resource);
        }
        validateUserCreateIssueRestrictions(user, request);
    }

    public void validateUserCreateIssueRestrictions(User user, IssueRequest request) {
        if (securityService.isAdmin(user)) {
            return;
        }
        if (issueRepository.existsBySenderAndTitle(user, request.title())) {
            throw new ConflictException("issue.already_exists");
        }
        if (issueRepository.existsBySenderAndIssueDateAfter(user, LocalDateTime.now().minusMinutes(2))) {
            throw new TooManyRequestsException("too_many_requests");
        }
        long activeIssuesCount = issueRepository.countBySenderAndStatusIn(user, List.of(IssueStatus.NEW, IssueStatus.IN_PROGRESS));
        if (activeIssuesCount >= 3) {
            throw new ConflictException("issue.conflict");
        }
    }

    private void validateUserIssueReplyRestrictions(Issue issue, User responder) {
        if (securityService.isAdmin(responder)) {
            return;
        }
        securityService.validateOwnershipByResource(responder, issue);
        if (shouldCheckResponseTimeout(issue, responder)) {
            if (issueReplyRepository.existsByResponderAndReplyDateAfter(responder, LocalDateTime.now().minusMinutes(2))) {
                throw new TooManyRequestsException("too_many_requests");
            }
        }
    }

    private boolean shouldCheckResponseTimeout(Issue issue, User responder) {
        if (securityService.isAdmin(responder)) return false;

        return issueReplyRepository.findFirstByIssueOrderByReplyDateDesc(issue)
                .map(lastReply -> !securityService.isAdmin(lastReply.getResponder()))
                .orElse(true);
    }

    private boolean shouldSendNotificationForReply(Issue issue, User responder) {

        return issueReplyRepository.findFirstByIssueOrderByReplyDateDesc(issue)
                .map(lastReply -> !lastReply.getResponder().equals(responder))
                .orElse(true);
    }

    // fetchery

    public List<IssueSummaryResponse> getFilteredIssues(Long userId, IssueStatus status, String email) {
        User currentUser = userService.findUserByEmail(email);
        Long senderOrRecipientId;
        if (securityService.isAdmin(currentUser)) {
            senderOrRecipientId = userId;
        } else {
            senderOrRecipientId = currentUser.getId();
        }
        List<Issue> issues = issueRepository.findByOptionalSenderIdOrRecipientIdAndStatus(senderOrRecipientId, status);
        return mapList(issues, issueMapper::toIssueSummaryResponse);
    }

    @Transactional
    public IssueDetailsResponse getIssueWithReplies(Long issueId, String email) {
        User user = userService.findUserByEmail(email);
        Issue issue = findById(issueId);
        // ogłoszenie może przeczytać każdy
        if (!issue.isAnnouncement()) {
            securityService.validateOwnershipByResource(user, issue);
        }
        updateReplyStatusIfLastReplySent(issue, user);
        return issueMapper.toIssueDetailsResponse(issueMapper.toIssueResponse(issue), mapList(issueReplyRepository.findByIssueOrderByReplyDateAsc(issue), issueMapper::toIssueReplyResponse));
    }

    // helpery

    private <T, R> List<R> mapList(List<T> source, Function<T, R> mapper) {
        return source.stream().map(mapper).toList();
    }

    public Issue findById(Long issueId) {
        return issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("issue.resource_not_found"));
    }

    public IssueReply findReplyById(Long issueReplyId) {
        return issueReplyRepository.findById(issueReplyId)
                .orElseThrow(() -> new ResourceNotFoundException("issue_reply.resource_not_found"));
    }

}
