package com.kunkunyu.announcement.service.impl;

import com.kunkunyu.announcement.content.AnnouncementDetail;
import com.kunkunyu.announcement.content.AnnouncementRequest;
import com.kunkunyu.announcement.event.AnnouncementMessagePushEevent;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.query.AnnouncementQuery;
import com.kunkunyu.announcement.service.AnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import reactor.core.publisher.Mono;
import run.halo.app.core.extension.Role;
import run.halo.app.core.user.service.RoleService;
import run.halo.app.extension.ListResult;
import run.halo.app.extension.ReactiveExtensionClient;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {


    private final ReactiveExtensionClient client;

    private final ApplicationEventPublisher eventPublisher;

    private final RoleService roleService;

    @Override
    public Mono<ListResult<Announcement>> listAnnouncement(AnnouncementQuery query) {
        return client.listBy(Announcement.class, query.toListOptions(),query.toPageRequest());
    }

    @Override
    public Mono<Announcement> createAnnouncement(AnnouncementRequest announcementRequest) {
        eventPublisher.publishEvent(new AnnouncementMessagePushEevent(this, announcementRequest.getAnnouncement(), announcementRequest.getMessagePush()));
        return client.create(announcementRequest.getAnnouncement());
    }

    @Override
    public Mono<AnnouncementDetail> getAnnouncementDetails(String name) {
        return client.get(Announcement.class, name)
            .flatMap(this::getAnnouncementDetail);
    }


    public Mono<AnnouncementDetail> getAnnouncementDetail(Announcement announcement) {
        Assert.notNull(announcement, "The announcement must not be null.");

        var announcementDetail = new AnnouncementDetail().setAnnouncement(announcement);

        Mono<List<Role>> rolesMono = Mono.just(new ArrayList<Role>());
        if (announcement.getSpec().getVisible().equals(Announcement.VisibleEnum.role)) {
            List<String> roles = announcement.getSpec().getRoles();
            rolesMono = roleService.list(new HashSet<>(roles))
                .collectList()
                .doOnNext(announcementDetail::setRoles);
        }

        return Mono.when(rolesMono)
            .thenReturn(announcementDetail);
    }

}
