package org.example.commonwealth.entity.interfaces;

import org.example.commonwealth.entity.Attachment;

import java.util.List;

public interface Attachable {
    Long getId();
    List<Attachment> getAttachments();
    void addAttachment(Attachment attachment);
    void removeAttachment(Attachment attachment);
}
