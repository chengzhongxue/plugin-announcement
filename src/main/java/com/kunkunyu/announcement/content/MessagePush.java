package com.kunkunyu.announcement.content;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

@Data
public class MessagePush {

    @Schema(requiredMode = REQUIRED, description = "推送")
    private Boolean push;

    @Schema(description = "推送类型")
    private PushType pushType;

    @Schema(description = "通知的角色组")
    private List<String> roles;

    @Schema(description = "通知的用户")
    private List<String> users;

    public enum PushType {
        all, // 全部
        role, // 角色
        user; // 用户
    }
}
