package com.kunkunyu.announcement.finders.impl;

import com.kunkunyu.announcement.finders.vo.AnnouncementVo;
import com.kunkunyu.announcement.router.ReactiveQueryAnnouncementPredicateResolver;
import com.kunkunyu.announcement.extension.Announcement;
import com.kunkunyu.announcement.finders.AnnouncementFinder;
import com.kunkunyu.announcement.utils.SortUtils;
import lombok.Data;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import run.halo.app.extension.ListOptions;
import run.halo.app.extension.ListResult;
import run.halo.app.extension.PageRequest;
import run.halo.app.extension.PageRequestImpl;
import run.halo.app.extension.ReactiveExtensionClient;
import run.halo.app.infra.utils.JsonUtils;
import run.halo.app.theme.finders.Finder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static run.halo.app.extension.index.query.Queries.equal;

@Finder("announcementFinder")
public class AnnouncementFinderImpl implements AnnouncementFinder {

    private final ReactiveExtensionClient client;

    private final ReactiveQueryAnnouncementPredicateResolver announcementPredicateResolver;

    public AnnouncementFinderImpl(ReactiveExtensionClient client,
        ReactiveQueryAnnouncementPredicateResolver announcementPredicateResolver) {
        this.client = client;
        this.announcementPredicateResolver = announcementPredicateResolver;
    }


    @Override
    public Mono<AnnouncementVo> getByName(String name) {
        return announcementPredicateResolver.getPredicate()
            .flatMap(predicate -> client.fetch(Announcement.class, name)
                .filter(predicate)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "公告不存在！")))
                .map(AnnouncementVo::from)
            );
    }

    @Override
    public Mono<ListResult<AnnouncementVo>> list(Map<String, Object> params) {
        var query = Optional.ofNullable(params)
            .map(map -> JsonUtils.mapToObject(map, AnnouncementQuery.class))
            .orElseGet(AnnouncementQuery::new);

        return list(query.toListOptions(), query.toPageRequest());
    }

    @Override
    public Mono<ListResult<AnnouncementVo>> list(Integer page, Integer size) {
        var listOptions = ListOptions.builder()
            .build();
        return list(listOptions, getPageRequest(page, size));
    }

    private PageRequestImpl getPageRequest(Integer page, Integer size) {
        return PageRequestImpl.of(pageNullSafe(page), sizeNullSafe(size), defaultSort());
    }

    private Mono<ListResult<AnnouncementVo>> list(ListOptions queryOptions, PageRequest page) {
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
            .flatMap(listOptions -> client.listBy(Announcement.class, listOptions, page))
            .flatMap(listResult -> Flux.fromStream(listResult.get())
                .map(AnnouncementVo::from)
                .collectList()
                .map(list -> new ListResult<>(
                    listResult.getPage(), listResult.getSize(), listResult.getTotal(), list
                ))
            );
    }

    @Data
    public static class AnnouncementQuery {
        private Integer page;
        private Integer size;
        private String type;
        private String status;
        private List<String> sort;

        public ListOptions toListOptions() {
            var builder = ListOptions.builder();
            if (StringUtils.isNotBlank(type)) {
                builder.andQuery(equal("spec.type", type));
            }
            if (StringUtils.isNotBlank(status)) {
                builder.andQuery(equal("spec.status", status));
            }
            return builder.build();
        }

        public PageRequest toPageRequest() {
            return PageRequestImpl.of(pageNullSafe(getPage()),
                sizeNullSafe(getSize()), SortUtils.resolve(sort).and(defaultSort()));
        }
    }

    static int pageNullSafe(Integer page) {
        return ObjectUtils.defaultIfNull(page, 1);
    }

    static int sizeNullSafe(Integer size) {
        return ObjectUtils.defaultIfNull(size, 10);
    }

    static Sort defaultSort() {
        return Sort.by(Sort.Order.desc("spec.pinned"),
            Sort.Order.desc("metadata.creationTimestamp"),
            Sort.Order.asc("metadata.name")
        );
    }

}
