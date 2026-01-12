package com.kunkunyu.announcement.router;

import com.kunkunyu.announcement.extension.Announcement;
import reactor.core.publisher.Mono;
import run.halo.app.extension.ListOptions;

import java.util.function.Predicate;

/**
 * The reactive query announcement predicate resolver.
 *
 */
public interface ReactiveQueryAnnouncementPredicateResolver {

    Mono<Predicate<Announcement>> getPredicate();

    Mono<ListOptions> getListOptions();
}
