package com.kunkunyu.announcement.endpoint;

import com.kunkunyu.announcement.content.AnnouncementDetail;
import com.kunkunyu.announcement.content.AnnouncementRequest;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.query.AnnouncementQuery;
import com.kunkunyu.announcement.service.AnnouncementService;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.fn.builders.schema.Builder;
import org.springdoc.webflux.core.fn.SpringdocRouteBuilder;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import run.halo.app.core.extension.endpoint.CustomEndpoint;
import run.halo.app.extension.GroupVersion;
import run.halo.app.extension.ListResult;

import static org.springdoc.core.fn.builders.apiresponse.Builder.responseBuilder;
import static org.springdoc.core.fn.builders.content.Builder.contentBuilder;
import static org.springdoc.core.fn.builders.parameter.Builder.parameterBuilder;
import static org.springdoc.core.fn.builders.requestbody.Builder.requestBodyBuilder;


@Slf4j
@Component
@RequiredArgsConstructor
public class AnnouncementEndpoint implements CustomEndpoint {

    private final AnnouncementService announcementService;

    @Override
    public RouterFunction<ServerResponse> endpoint() {
        final var tag = "console.api.announcement.kunkunyu.com/v1alpha1/Announcement";
        var namePathParam = parameterBuilder().name("name")
            .in(ParameterIn.PATH)
            .required(true)
            .implementation(String.class);
        return SpringdocRouteBuilder.route()
            .GET("announcements", this::listAnnouncement, builder -> {
                    builder.operationId("ListAnnouncements")
                        .description("分页查询公告")
                        .tag(tag)
                        .response(
                            responseBuilder()
                                .implementation(ListResult.generateGenericClass(Announcement.class))
                        );
                    AnnouncementQuery.buildParameters(builder);
                }
            )
            .GET("announcements/{name}", this::getAnnouncementDetails, builder -> {
                    builder.operationId("GetAnnouncementDetails")
                        .tag(tag)
                        .description("查询公告")
                        .parameter(namePathParam)
                        .response(
                            responseBuilder()
                                .implementation(AnnouncementDetail.class)
                        );
                }
            )
            .POST("announcements", this::createAnnouncement, builder -> {
                    builder.operationId("CreateAnnouncement")
                        .description("订单定价")
                        .tag(tag)
                        .requestBody(requestBodyBuilder()
                            .required(true)
                            .content(contentBuilder()
                                .mediaType(MediaType.APPLICATION_JSON_VALUE)
                                .schema(Builder.schemaBuilder()
                                    .implementation(AnnouncementRequest.class))
                            ))
                        .response(responseBuilder()
                            .implementation(Announcement.class));
                }
            )
            .build();
    }

    Mono<ServerResponse> listAnnouncement(ServerRequest request) {
        var query = new AnnouncementQuery(request);
        return announcementService.listAnnouncement(query)
            .flatMap(announcements -> ServerResponse.ok().bodyValue(announcements));
    }

    Mono<ServerResponse> getAnnouncementDetails(ServerRequest request) {
        var name = request.pathVariable("name");
        return announcementService.getAnnouncementDetails(name)
            .flatMap(announcementDetails -> ServerResponse.ok().bodyValue(announcementDetails));
    }

    Mono<ServerResponse> createAnnouncement(ServerRequest request) {
        return request.bodyToMono(AnnouncementRequest.class)
            .flatMap(announcementService::createAnnouncement)
            .flatMap(announcement -> ServerResponse.ok().bodyValue(announcement));
    }

    @Override
    public GroupVersion groupVersion() {
        return GroupVersion.parseAPIVersion("console.api.announcement.kunkunyu.com/v1alpha1");
    }
}
