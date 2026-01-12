package com.kunkunyu.announcement.finders;


import com.kunkunyu.announcement.finders.vo.AnnouncementVo;
import org.springframework.lang.Nullable;
import reactor.core.publisher.Mono;
import run.halo.app.extension.ListResult;
import java.util.Map;


/**
 * A finder for {@link Announcement}.
 *
 */
public interface AnnouncementFinder {

    Mono<AnnouncementVo> getByName(String name);

    /**
     * Lists posts by query params.
     *
     * @param params query params see {@link AnnouncementQuery}
     */
    Mono<ListResult<AnnouncementVo>> list(Map<String, Object> params);


    Mono<ListResult<AnnouncementVo>> list(@Nullable Integer page, @Nullable Integer size);

}
