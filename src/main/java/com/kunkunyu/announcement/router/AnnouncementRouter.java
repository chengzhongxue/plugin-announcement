package com.kunkunyu.announcement.router;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
import static run.halo.app.theme.router.PageUrlUtils.totalPage;

import java.util.Map;
import com.kunkunyu.announcement.finders.AnnouncementFinder;
import com.kunkunyu.announcement.finders.vo.AnnouncementVo;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.HandlerFunction;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import run.halo.app.plugin.ReactiveSettingFetcher;
import run.halo.app.theme.TemplateNameResolver;
import run.halo.app.theme.router.ModelConst;
import run.halo.app.theme.router.PageUrlUtils;
import run.halo.app.theme.router.UrlContextListResult;

/**
 * Provides a <code>/announcement</code> route for the topic end to handle routing.
 *
 */
@Component
@AllArgsConstructor
public class AnnouncementRouter {
    
    private AnnouncementFinder announcementFinder;
    
    private final ReactiveSettingFetcher settingFetcher;

    private final TemplateNameResolver templateNameResolver;
    
    /**
     * Provides a <code>/announcement</code> route for the topic end to handle routing.
     *
     * @return a {@link RouterFunction} instance
     */
    @Bean
    RouterFunction<ServerResponse> equipmentRouter() {
        return route(GET("/announcement").or(GET("/announcement/page/{page:\\d+}")),handlerFunction())
            .andRoute(GET("/announcement/{name:\\S+}"), handlerAnnouncement());
    }
    
    private HandlerFunction<ServerResponse> handlerFunction() {
        return request -> templateNameResolver.resolveTemplateNameOrDefault(request.exchange(), "announcements")
            .flatMap(templateName -> ServerResponse.ok().render(templateName,
                Map.of(
                    "announcements", announcementList(request),
                    ModelConst.TEMPLATE_ID, templateName,
                    "title", getEquipmentTitle()
                ))
            );

    }

    private HandlerFunction<ServerResponse> handlerAnnouncement() {
        return request -> {
            String name = request.pathVariable("name");
            return templateNameResolver.resolveTemplateNameOrDefault(request.exchange(), "announcement")
                .flatMap(templateName -> ServerResponse.ok().render(templateName,
                    Map.of(
                        "name", name,
                        "announcement", announcementFinder.getByName(name),
                        ModelConst.TEMPLATE_ID, templateName,
                        "title", getEquipmentTitle()
                    ))
                );
        };
    }
    
    private Mono<UrlContextListResult<AnnouncementVo>> announcementList(ServerRequest request) {
        String path = request.path();
        int pageNum = pageNumInPathVariable(request);
        return this.settingFetcher.get("base")
            .map(item -> item.get("pageSize").asInt(10))
            .defaultIfEmpty(10)
            .flatMap(pageSize -> announcementFinder.list(pageNum, pageSize)
                .map(list -> new UrlContextListResult.Builder<AnnouncementVo>()
                    .listResult(list)
                    .nextUrl(PageUrlUtils.nextPageUrl(path, totalPage(list)))
                    .prevUrl(PageUrlUtils.prevPageUrl(path))
                    .build()
                )
            );
        
    }
    
    private int pageNumInPathVariable(ServerRequest request) {
        String page = request.pathVariables().get("page");
        return NumberUtils.toInt(page, 1);
    }
    
    Mono<String> getEquipmentTitle() {
        return this.settingFetcher.get("base").map(
            setting -> setting.get("title").asText("公告")).defaultIfEmpty(
            "公告");
    }
}
