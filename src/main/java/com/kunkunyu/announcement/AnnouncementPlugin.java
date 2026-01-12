package com.kunkunyu.announcement;

import com.kunkunyu.announcement.extension.Announcement;
import org.springframework.stereotype.Component;
import run.halo.app.core.extension.content.Post;
import run.halo.app.extension.Scheme;
import run.halo.app.extension.SchemeManager;
import run.halo.app.extension.index.IndexSpecs;
import run.halo.app.plugin.BasePlugin;
import run.halo.app.plugin.PluginContext;
import java.util.Optional;
import java.util.Set;

/**
 * <p>Plugin main class to manage the lifecycle of the plugin.</p>
 * <p>This class must be public and have a public constructor.</p>
 * <p>Only one main class extending {@link BasePlugin} is allowed per plugin.</p>
 *
 * @author chengzhongxue
 * @since 1.0.0
 */
@Component
public class AnnouncementPlugin extends BasePlugin {

    private final SchemeManager schemeManager;

    public AnnouncementPlugin(PluginContext pluginContext, SchemeManager schemeManager) {
        super(pluginContext);
        this.schemeManager = schemeManager;
    }

    @Override
    public void start() {
        schemeManager.register(Announcement.class, indexSpecs -> {
            indexSpecs.add(IndexSpecs.<Announcement, String>single("spec.title", String.class)
                .indexFunc(announcement -> Optional.ofNullable(announcement.getSpec())
                    .map(Announcement.AnnouncementSpec::getTitle)
                    .orElse(null)
                )
            );
            indexSpecs.add(IndexSpecs.<Announcement, Boolean>single("spec.pinned", Boolean.class)
                .indexFunc(announcement -> Optional.ofNullable(announcement.getSpec())
                    .map(Announcement.AnnouncementSpec::getPinned)
                    .orElse(false)
                )
            );
            indexSpecs.add(IndexSpecs.<Announcement, Announcement.AnnouncementType>single("spec.type", Announcement.AnnouncementType.class)
                .indexFunc(announcement -> Optional.ofNullable(announcement.getSpec())
                    .map(Announcement.AnnouncementSpec::getType)
                    .orElse(null)
                )
            );
            indexSpecs.add(IndexSpecs.<Announcement, Announcement.AnnouncementStatus>single("spec.status", Announcement.AnnouncementStatus.class)
                .indexFunc(announcement -> Optional.ofNullable(announcement.getSpec())
                    .map(Announcement.AnnouncementSpec::getStatus)
                    .orElse(null)
                )
            );
            indexSpecs.add(IndexSpecs.<Announcement, Announcement.VisibleEnum>single("spec.visible", Announcement.VisibleEnum.class)
                .indexFunc(announcement -> Optional.ofNullable(announcement.getSpec())
                    .map(Announcement.AnnouncementSpec::getVisible)
                    .orElse(null)
                )
            );
            indexSpecs.add(IndexSpecs.<Announcement, String>multi("spec.roles", String.class)
                .indexFunc(
                    announcement -> Optional.ofNullable(announcement.getSpec())
                        .map(Announcement.AnnouncementSpec::getRoles)
                        .map(Set::copyOf)
                        .orElse(Set.of())
                )
            );
        });
    }

    @Override
    public void stop() {
        schemeManager.unregister(Scheme.buildFromType(Announcement.class));
    }
}
