package com.kunkunyu.announcement.endpoint;

import com.kunkunyu.announcement.router.ReactiveQueryAnnouncementPredicateResolver;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.query.AnnouncementQuery;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import lombok.RequiredArgsConstructor;
import org.springdoc.webflux.core.fn.SpringdocRouteBuilder;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import run.halo.app.core.extension.endpoint.CustomEndpoint;
import run.halo.app.extension.GroupVersion;
import run.halo.app.extension.ListOptions;
import run.halo.app.extension.ListResult;
import run.halo.app.extension.PageRequestImpl;
import run.halo.app.extension.ReactiveExtensionClient;

import static org.springdoc.core.fn.builders.apiresponse.Builder.responseBuilder;
import static org.springdoc.core.fn.builders.parameter.Builder.parameterBuilder;


@Component
@RequiredArgsConstructor
public class AnnouncementQueryEndpoint implements CustomEndpoint {

    private final ReactiveExtensionClient client;

    private final ReactiveQueryAnnouncementPredicateResolver announcementPredicateResolver;

    @Override
    public RouterFunction<ServerResponse> endpoint() {
        final var tag = "api.announcement.kunkunyu.com/v1alpha1/Announcement";
        return SpringdocRouteBuilder.route()
            .GET("announcements", this::listAnnouncements,
                builder -> {
                    builder.operationId("QueryAnnouncements")
                        .description("分页查询公告")
                        .tag(tag)
                        .response(responseBuilder()
                            .implementation(
                                ListResult.generateGenericClass(Announcement.class))
                        );
                    AnnouncementQuery.buildParameters(builder);
                }
            )
            .GET("announcements/{name}", this::getAnnouncementByName,
                builder -> builder.operationId("QueryAnnouncementByName")
                    .description("获取公告")
                    .tag(tag)
                    .parameter(parameterBuilder()
                        .in(ParameterIn.PATH)
                        .name("name")
                        .description("Announcement name")
                        .required(true)
                    )
                    .response(responseBuilder()
                        .implementation(Announcement.class)
                    )
            )
            .build();
    }

    private Mono<ServerResponse> listAnnouncements(ServerRequest request) {
        var query = new AnnouncementQuery(request);
        PageRequestImpl pageRequest = PageRequestImpl.of(query.getPage(), query.getSize(), defaultSort());
        ListOptions queryOptions = query.toListOptions();
        return announcementPredicateResolver.getListOptions()
            .map(option -> {
                var fieldSelector = queryOptions.getFieldSelector();
                if (fieldSelector != null) {
                    option.setFieldSelector(option.getFieldSelector()
                        .andQuery(fieldSelector.query()));
                }
                var labelSelector = queryOptions.getLabelSelector();
                if (labelSelector != null) {
                    option.setLabelSelector(labelSelector);
                }
                return option;
            })
            .flatMap(listOptions -> client.listBy(Announcement.class, listOptions, pageRequest))
            .flatMap(announcements -> ServerResponse.ok().bodyValue(announcements));
    }

    private Mono<ServerResponse> getAnnouncementByName(ServerRequest request) {
        String name = request.pathVariable("name");

        return announcementPredicateResolver.getPredicate()
            .flatMap(predicate -> client.fetch(Announcement.class, name)
                .filter(predicate)
            )
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "公告不存在！")))
            .flatMap(announcement -> ServerResponse.ok().bodyValue(announcement));
    }

    static Sort defaultSort() {
        return Sort.by(Sort.Order.desc("spec.pinned"),
            Sort.Order.desc("metadata.creationTimestamp"),
            Sort.Order.asc("metadata.name")
        );
    }

    @Override
    public GroupVersion groupVersion() {
        return GroupVersion.parseAPIVersion("api.announcement.kunkunyu.com/v1alpha1");
    }
}
