package com.kunkunyu.announcement.router;

import static run.halo.app.extension.index.query.Queries.and;
import static run.halo.app.extension.index.query.Queries.equal;
import static run.halo.app.extension.index.query.Queries.in;
import static run.halo.app.extension.index.query.Queries.notEqual;
import static run.halo.app.extension.index.query.Queries.or;


import java.util.function.Predicate;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.utils.AuthorityUtils;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import run.halo.app.extension.ListOptions;
import run.halo.app.extension.router.selector.FieldSelector;

/**
 * The default implementation of {@link ReactiveQueryAnnouncementPredicateResolver}.
 *
 * @author guqing
 * @since 2.9.0
 */
@Component
public class DefaultQueryAnnouncementPredicateResolver implements ReactiveQueryAnnouncementPredicateResolver {

    @Override
    public Mono<Predicate<Announcement>> getPredicate() {
        return getCurrentUser()
            .map(user -> {
                if (isAuthenticatedUser(user)) {
                    var roles = AuthorityUtils.authoritiesToRoles(user.getAuthorities());
                    Predicate<Announcement> predicate = announcement -> !announcement.getSpec().getVisible().equals(Announcement.VisibleEnum.role)
                        || announcement.getSpec().getRoles().contains(roles);
                    return predicate;
                }else {
                    Predicate<Announcement> predicate =
                        announcement -> announcement.getSpec().getVisible().equals(Announcement.VisibleEnum.all);
                    return predicate;
                }
            });
    }

    @Override
    public Mono<ListOptions> getListOptions() {
        return getCurrentUser()
            .map(user -> {
                FieldSelector fieldSelector = null;
                if (isAuthenticatedUser(user)) {
                    var roles = AuthorityUtils.authoritiesToRoles(user.getAuthorities());
                    fieldSelector = FieldSelector.of(
                        or(
                            notEqual("spec.visible", Announcement.VisibleEnum.role.name()),
                            and(
                                equal("spec.visible", Announcement.VisibleEnum.role.name()),
                                in("spec.roles", roles))
                        )
                    );
                }else {
                    fieldSelector = FieldSelector.of(
                        equal("spec.visible", Announcement.VisibleEnum.all.name())
                    );
                }
                var listOptions = new ListOptions();
                listOptions.setFieldSelector(fieldSelector);
                return listOptions;
            });
    }

    private static boolean isAuthenticatedUser(Authentication authentication) {
        return authentication != null && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private Mono<Authentication> getCurrentUser() {
        return ReactiveSecurityContextHolder.getContext()
            .map(SecurityContext::getAuthentication);
    }
}
