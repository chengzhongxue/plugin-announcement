package com.kunkunyu.announcement.content;

import com.kunkunyu.announcement.extension.Announcement;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Data
public class AnnouncementRequest {

    @Schema(requiredMode = REQUIRED, description = "公告")
    private Announcement announcement;

    @Schema(requiredMode = REQUIRED, description = "消息推送")
    private MessagePush messagePush;
}

