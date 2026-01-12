package com.kunkunyu.announcement.extension;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import run.halo.app.extension.AbstractExtension;
import run.halo.app.extension.GVK;

import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

/**
 * 公告
 *
 */
@Data
@ToString(callSuper = true)
@GVK(kind = Announcement.KIND, group = "announcement.kunkunyu.com",
    version = "v1alpha1", singular = "announcement", plural = "announcements")
@EqualsAndHashCode(callSuper = true)
public class Announcement extends AbstractExtension {

    public static final String KIND = "Announcement";

    @Schema(requiredMode = REQUIRED)
    private AnnouncementSpec spec;

    @Data
    public static class AnnouncementSpec {

        @Schema(requiredMode = REQUIRED, description = "标题")
        private String title;

        @Schema(requiredMode = REQUIRED, description = "内容")
        private String content;

        @Schema(requiredMode = REQUIRED, defaultValue = "false", description = "置顶")
        private Boolean pinned;

        @Schema(requiredMode = REQUIRED, description = "类型")
        private AnnouncementType type;

        @Schema(requiredMode = REQUIRED, description = "状态")
        private AnnouncementStatus status;

        @Schema(requiredMode = REQUIRED, defaultValue = "all", description = "可见")
        private VisibleEnum visible;

        @Schema(description = "可见的角色组")
        private List<String> roles;
    }

    public enum AnnouncementType {
        system, // 系统
        event; // 活动
    }

    public enum AnnouncementStatus {
        info, // 普通
        warning, // 警告
        danger; // 紧急
    }

    public enum VisibleEnum {
        all, // 所有人
        login, // 登录用户
        role; // 角色组
    }
}
