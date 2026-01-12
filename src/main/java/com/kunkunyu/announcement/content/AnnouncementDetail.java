package com.kunkunyu.announcement.content;

import com.kunkunyu.announcement.extension.Announcement;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import run.halo.app.core.extension.Role;

import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Data
@Accessors(chain = true)
public class AnnouncementDetail {

    @Schema(requiredMode = REQUIRED)
    private Announcement announcement;

    private List<Role>  roles;

}
