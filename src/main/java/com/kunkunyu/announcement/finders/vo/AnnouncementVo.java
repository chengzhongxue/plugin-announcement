package com.kunkunyu.announcement.finders.vo;

import com.kunkunyu.announcement.extension.Announcement;
import lombok.Builder;
import lombok.Value;
import run.halo.app.extension.MetadataOperator;
import run.halo.app.theme.finders.vo.ExtensionVoOperator;


@Value
@Builder
public class AnnouncementVo implements ExtensionVoOperator {
    
    MetadataOperator metadata;

    Announcement.AnnouncementSpec spec;
    
    public static AnnouncementVo from(Announcement announcement) {
        return AnnouncementVo.builder()
            .metadata(announcement.getMetadata())
            .spec(announcement.getSpec())
            .build();
    }
}
