package org.example.commonwealth.service;

import org.example.commonwealth.dto.request.issue.IssueReplyRequest;
import org.example.commonwealth.dto.request.issue.IssueRequest;
import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.IssueReply;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.entity.enums.issue.IssueCategory;
import org.example.commonwealth.entity.enums.issue.IssueStatus;
import org.example.commonwealth.entity.enums.notification.NotificationType;
import org.example.commonwealth.exception.ConflictException;
import org.example.commonwealth.exception.TooManyRequestsException;
import org.example.commonwealth.exception.UnauthorizedException;
import org.example.commonwealth.mapper.IssueMapper;
import org.example.commonwealth.repository.IssueReplyRepository;
import org.example.commonwealth.repository.IssueRepository;
import org.example.commonwealth.service.auth.SecurityService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock private IssueRepository issueRepository;
    @Mock private IssueReplyRepository issueReplyRepository;
    @Mock private UserService userService;
    @Mock private ApartmentService apartmentService;
    @Mock private DocumentService documentService;
    @Mock private PaymentService paymentService;
    @Mock private IssueMapper issueMapper;
    @Mock private AttachmentService attachmentService;
    @Mock private NotificationService notificationService;
    @Spy private SecurityService securityService = new SecurityService();

    @InjectMocks private IssueService issueService;

    private final User admin = User.builder().id(1L).email("admin@example.com").roles(Set.of(UserRole.ROLE_USER, UserRole.ROLE_ADMIN)).build();
    private final User sender = User.builder().id(2L).email("user@example.com").roles(Set.of(UserRole.ROLE_USER)).build();
    private final User stranger = User.builder().id(3L).email("obcy@example.com").roles(Set.of(UserRole.ROLE_USER)).build();

    private final IssueRequest request = new IssueRequest("Cieknący kran", "Kapie od wczoraj", IssueCategory.OTHER, null, null);
    private final IssueRequest announcement = new IssueRequest("Przerwa w dostawie wody", "Jutro od 9:00 do 12:00", IssueCategory.ANNOUNCEMENT, null, null);
    private final IssueReplyRequest replyRequest = new IssueReplyRequest("Hydraulik będzie jutro");

    @Test
    void cannotCreateIssueRightAfterPreviousOne() {
        when(userService.findUserByEmail(sender.getEmail())).thenReturn(sender);
        when(issueRepository.existsBySenderAndIssueDateAfter(eq(sender), any())).thenReturn(true);

        assertThrows(TooManyRequestsException.class, () -> issueService.createIssue(request, null, sender.getEmail()));
        verify(issueRepository, never()).save(any());
    }

    @Test
    void cannotHaveMoreThanThreeActiveIssues() {
        when(userService.findUserByEmail(sender.getEmail())).thenReturn(sender);
        when(issueRepository.countBySenderAndStatusIn(eq(sender), any())).thenReturn(3);

        assertThrows(ConflictException.class, () -> issueService.createIssue(request, null, sender.getEmail()));
        verify(issueRepository, never()).save(any());
    }

    @Test
    void adminReplyMovesNewIssueToInProgress() {
        Issue issue = givenIssue(IssueStatus.NEW);
        when(userService.findUserByEmail(admin.getEmail())).thenReturn(admin);
        when(issueMapper.toReplyEntity(replyRequest)).thenReturn(new IssueReply());

        issueService.replyToIssue(10L, replyRequest, null, admin.getEmail());

        assertEquals(IssueStatus.IN_PROGRESS, issue.getStatus());
        verify(notificationService).sendNotification(sender.getId(), NotificationType.ISSUE_REPLY, 10L);
    }

    @Test
    void cannotReplyToClosedIssue() {
        givenIssue(IssueStatus.CLOSED);

        assertThrows(ConflictException.class, () -> issueService.replyToIssue(10L, replyRequest, null, sender.getEmail()));
    }

    @Test
    void strangerCannotReadIssue() {
        givenIssue(IssueStatus.NEW);
        when(userService.findUserByEmail(stranger.getEmail())).thenReturn(stranger);

        assertThrows(UnauthorizedException.class, () -> issueService.getIssueWithReplies(10L, stranger.getEmail()));
    }

    @Test
    void senderIsNotifiedWhenIssueIsClosed() {
        givenIssue(IssueStatus.IN_PROGRESS);
        when(userService.findUserByEmail(admin.getEmail())).thenReturn(admin);

        issueService.updateStatus(10L, IssueStatus.CLOSED, admin.getEmail());

        verify(notificationService).sendNotification(sender.getId(), NotificationType.ISSUE_STATUS_CLOSED, 10L);
    }

    @Test
    void announcementNotifiesAllResidents() {
        when(userService.findUserByEmail(admin.getEmail())).thenReturn(admin);
        when(issueMapper.toEntity(announcement)).thenReturn(new Issue());
        when(issueRepository.save(any())).thenReturn(Issue.builder().id(10L).build());

        issueService.createIssue(announcement, null, admin.getEmail());

        verify(notificationService).sendNotificationToAllUsers(10L, NotificationType.ISSUE_ANNOUNCEMENT);
    }

    @Test
    void residentCannotSendAnnouncement() {
        when(userService.findUserByEmail(sender.getEmail())).thenReturn(sender);

        assertThrows(UnauthorizedException.class, () -> issueService.createIssue(announcement, null, sender.getEmail()));
        verify(issueRepository, never()).save(any());
    }

    @Test
    void everyoneCanReadAnnouncementButNobodyCanReply() {
        givenIssue(IssueStatus.NEW).setCategory(IssueCategory.ANNOUNCEMENT);
        when(userService.findUserByEmail(stranger.getEmail())).thenReturn(stranger);

        assertDoesNotThrow(() -> issueService.getIssueWithReplies(10L, stranger.getEmail()));
        assertThrows(ConflictException.class, () -> issueService.replyToIssue(10L, replyRequest, null, stranger.getEmail()));
    }

    private Issue givenIssue(IssueStatus status) {
        Issue issue = Issue.builder().id(10L).sender(sender).status(status).build();
        when(issueRepository.findById(10L)).thenReturn(Optional.of(issue));
        return issue;
    }
}
