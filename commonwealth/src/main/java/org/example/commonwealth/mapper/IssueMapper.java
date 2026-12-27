package org.example.commonwealth.mapper;

import org.example.commonwealth.dto.request.issue.IssueReplyRequest;
import org.example.commonwealth.dto.request.issue.IssueRequest;
import org.example.commonwealth.dto.response.Issue.*;
import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.IssueReply;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = CommonMapper.class)
public interface IssueMapper {
    @Mapping(target = "attachments", source = "attachments")
    IssueResponse toIssueResponse(Issue issue);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "issueDate", ignore = true)
    @Mapping(target = "sender", ignore = true)
    @Mapping(target = "recipient", ignore = true)
    @Mapping(target = "relatedEntityId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "category", ignore = true)
    Issue toEntity(IssueRequest request);

    @Mapping(target = "attachments", source = "attachments")
    IssueReplyResponse toIssueReplyResponse(IssueReply reply);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "replyDate", ignore = true)
    @Mapping(target = "issue", ignore = true)
    @Mapping(target = "responder", ignore = true)
    @Mapping(target = "status", ignore = true)
    IssueReply toReplyEntity(IssueReplyRequest request);

    IssueSummaryResponse toIssueSummaryResponse(Issue issue);

    IssueDetailsResponse toIssueDetailsResponse(IssueResponse issue, List<IssueReplyResponse> replies);
}