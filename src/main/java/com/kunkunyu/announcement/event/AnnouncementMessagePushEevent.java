package com.kunkunyu.announcement.event;

import com.kunkunyu.announcement.content.MessagePush;
import com.kunkunyu.announcement.extension.Announcement;
import org.springframework.context.ApplicationEvent;

public class AnnouncementMessagePushEevent extends ApplicationEvent {
    private Announcement announcement;
    private MessagePush messagePush;

    public AnnouncementMessagePushEevent(Object source, Announcement announcement, MessagePush messagePush) {
        super(source);
        this.announcement = announcement;
        this.messagePush = messagePush;
    }

    public Announcement getAnnouncement() {
        return this.announcement;
    }

    public MessagePush getMessagePush() {
        return this.messagePush;
    }
}
