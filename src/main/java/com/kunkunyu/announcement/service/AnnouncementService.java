package com.kunkunyu.announcement.service;

import com.kunkunyu.announcement.content.AnnouncementDetail;
import com.kunkunyu.announcement.content.AnnouncementRequest;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.query.AnnouncementQuery;
import reactor.core.publisher.Mono;
import run.halo.app.extension.ListResult;
import java.util.stream.IntStream;


public interface AnnouncementService {

    Mono<ListResult<Announcement>> listAnnouncement(AnnouncementQuery query);

    Mono<Announcement> createAnnouncement(AnnouncementRequest announcementRequest);

    Mono<AnnouncementDetail> getAnnouncementDetails(String name);
}
