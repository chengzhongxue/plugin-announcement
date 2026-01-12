package com.kunkunyu.announcement;


import com.kunkunyu.announcement.content.MessagePush;
import com.kunkunyu.announcement.event.AnnouncementMessagePushEevent;
import com.kunkunyu.announcement.extension.Announcement;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import run.halo.app.core.extension.User;
import run.halo.app.core.extension.notification.Reason;
import run.halo.app.core.extension.notification.Subscription;
import run.halo.app.extension.ListOptions;
import run.halo.app.extension.ReactiveExtensionClient;
import run.halo.app.extension.router.selector.FieldSelector;
import run.halo.app.infra.ExternalLinkProcessor;
import run.halo.app.notification.NotificationCenter;
import run.halo.app.notification.NotificationReasonEmitter;
import run.halo.app.notification.UserIdentity;
import reactor.core.publisher.Mono;

import static run.halo.app.extension.ExtensionUtil.defaultSort;

import static run.halo.app.extension.index.query.Queries.in;
import static run.halo.app.extension.index.query.Queries.notEqual;
import static run.halo.app.extension.index.query.Queries.or;

@Component
public class AnnouncementMessagePushNotificationPublisher {

    private static final String REASON_TYPE = "announcement-message-push";
    private final ReactiveExtensionClient client;
    private final NotificationReasonEmitter notificationReasonEmitter;
    private final NotificationCenter notificationCenter;
    private final ExternalLinkProcessor externalLinkProcessor;

    @Async
    @EventListener({AnnouncementMessagePushEevent.class})
    public Mono<Void> onEvent(AnnouncementMessagePushEevent event) {
        Announcement announcement = event.getAnnouncement();
        MessagePush messagePush = event.getMessagePush();

        if (messagePush.getPush()) {
            var pushType = messagePush.getPushType();
            var listOptions = new ListOptions();
            FieldSelector fieldSelector = FieldSelector.of(
                or(notEqual("metadata.name", "anonymousUser"),
                    notEqual("metadata.name", "ghost"))
            );
            if (pushType.equals(MessagePush.PushType.role) && messagePush.getRoles() != null) {
                fieldSelector = fieldSelector.andQuery(in("spec.roles", messagePush.getRoles()));
            }
            if (pushType.equals(MessagePush.PushType.user) && messagePush.getUsers() != null) {
                fieldSelector = fieldSelector.andQuery(in("metadata.name", messagePush.getUsers()));
            }
            listOptions.setFieldSelector(fieldSelector);
            return client.listAll(User.class, listOptions, defaultSort())
                .flatMap(user -> sendNotification(user, announcement))
                .then();
        }
        return Mono.empty();
    }

    public Mono<Void> sendNotification(User user, Announcement announcement) {
        String username = user.getMetadata().getName();
        var spec = announcement.getSpec();
        var subscribeNotification = userVerificationEmail(username);
        String url = this.externalLinkProcessor.processLink("/announcements/" + announcement.getMetadata().getName());
        var reasonSubject = Reason.Subject.builder()
            .apiVersion(announcement.getApiVersion())
            .kind(announcement.getKind())
            .name(announcement.getMetadata().getName())
            .title("公告推送")
            .url(url)
            .build();

        var emitReasonMono = notificationReasonEmitter.emit(REASON_TYPE,
            builder -> builder.attribute("title", spec.getTitle())
                .attribute("content", spec.getContent())
                .attribute("type", spec.getType().name())
                .attribute("status", spec.getStatus().name())
                .attribute("user", username)
                .attribute("url", url)
                .author(UserIdentity.of(username))
                .subject(reasonSubject)
        );
        return Mono.when(subscribeNotification).then(emitReasonMono);
    }


    Mono<Void> userVerificationEmail(String username) {
        Subscription.Subscriber subscriber = new Subscription.Subscriber();
        subscriber.setName(username);
        var interestReason = new Subscription.InterestReason();
        interestReason.setReasonType(REASON_TYPE);
        interestReason.setExpression("props.user == '%s'".formatted(username));
        return notificationCenter.subscribe(subscriber, interestReason).then();
    }

    public AnnouncementMessagePushNotificationPublisher(ReactiveExtensionClient client,
        NotificationReasonEmitter notificationReasonEmitter, NotificationCenter notificationCenter, ExternalLinkProcessor externalLinkProcessor) {
        this.client = client;
        this.notificationReasonEmitter = notificationReasonEmitter;
        this.notificationCenter = notificationCenter;
        this.externalLinkProcessor = externalLinkProcessor;
    }
}