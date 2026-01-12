<script lang="ts" setup>
import {
  IconAddCircle,
  IconRefreshLine,
  VButton,
  VCard,
  VEmpty,
  VEntityContainer,
  VLoading,
  VPageHeader,
  VPagination,
  VSpace,
  Dialog,
  Toast
} from "@halo-dev/components";
import { useQuery } from "@tanstack/vue-query";
import { useRouteQuery } from "@vueuse/router";
import { computed, ref, watch } from "vue";
import AnnouncementListItem from "@/components/AnnouncementListItem.vue";
import { announcementApiClient, announcementCoreApiClient } from '@/api'
import type { Announcement } from '@/api/generated'
import {chunk} from "es-toolkit";
import StreamlinePlumpAnnouncementMegaphone from '~icons/streamline-plump/announcement-megaphone';

const selectedAnnouncementNames = ref<string[]>([]);
const checkedAll = ref(false);

const page = useRouteQuery<number>("page", 1, {
  transform: Number,
});
const size = useRouteQuery<number>("size", 20, {
  transform: Number,
});
const selectedSort = useRouteQuery<string | undefined>("sort");
const selectedType = useRouteQuery<string | undefined>("type");
const selectedStatus = useRouteQuery<string | undefined>("status");
const keyword = useRouteQuery<string>("keyword", "");
const total = ref(0);


watch(
  () => [
    selectedType.value,
    selectedStatus.value,
    selectedSort.value,
    keyword.value,
  ],
  () => {
    page.value = 1;
  },
);

const handleClearFilters = () => {
  selectedSort.value = undefined;
  selectedType.value = undefined;
  selectedStatus.value = undefined;
};


const hasFilters = computed(() => {
  return (
    selectedSort.value ||
    selectedType.value ||
    selectedStatus.value
  );
});

const {
  data: announcements,
  isLoading,
  isFetching,
  refetch,
} = useQuery({
  queryKey: [
    "announcement:announcements",
    page,
    size,
    keyword,
    selectedSort,
    selectedType,
    selectedStatus.value,
  ],
  queryFn: async () => {
    const fieldSelector: string[] = [];

    if (selectedType.value) {
      fieldSelector.push(`spec.type=${selectedType.value}`);
    }

    if (selectedStatus.value) {
      fieldSelector.push(`spec.status=${selectedStatus.value}`);
    }

    const { data } = await announcementApiClient.announcement.listAnnouncements({
      fieldSelector,
      page: page.value,
      size: size.value,
      keyword: keyword.value,
      sort: [selectedSort.value].filter(Boolean) as string[],
    });

    total.value = data.total;
    return data.items;
  },
  refetchInterval: (data) => {
    const hasDeletingAnnouncement = data?.some(
            (announcement: Announcement) => announcement?.metadata.deletionTimestamp,
    );

    return hasDeletingAnnouncement ? 1000 : false;
  },
});

const handleCheckAllChange = (e: Event) => {
  const { checked } = e.target as HTMLInputElement;

  if (checked) {
    selectedAnnouncementNames.value =
            announcements.value?.map((announcement: Announcement) => {
        return announcement.metadata.name;
      }) || [];
  } else {
    selectedAnnouncementNames.value = [];
  }
};

const isSelection = (announcement: Announcement) => {
  return selectedAnnouncementNames.value.includes(announcement.metadata.name);
};

watch(selectedAnnouncementNames, (newVal) => {
  checkedAll.value = newVal.length === announcements.value?.length;
});

const handleDeleteTagInBatch = () => {
  Dialog.warning({
    title: "删除所选公告",
    description: "该操作不可恢复",
    confirmType: "danger",
    confirmText: "确认",
    cancelText: "取消",
    onConfirm: async () => {
      try {
        const commentChunk = chunk(selectedAnnouncementNames.value, 5);

        for (const item of commentChunk) {
          await Promise.all(
            item.map((name) => {
              return announcementCoreApiClient.announcement.deleteAnnouncement({
                name,
              });
            })
          );
        }

        selectedAnnouncementNames.value = [];

        Toast.success("删除成功");
      } catch (e) {
        console.error("Failed to delete announcements in batch", e);
      } finally {
        refetch();
      }
    },
  });
};

</script>
<template>
  <VPageHeader title="公告">
    <template #icon>
      <StreamlinePlumpAnnouncementMegaphone />
    </template>
    <template #actions>
      <VButton
        v-permission="['plugin:announcement:manage']"
        type="secondary"
        :route="{ name: 'AnnouncementCreate' }"
      >
        <template #icon>
          <IconAddCircle />
        </template>
        新建
      </VButton>
    </template>
  </VPageHeader>
  <div class=":uno: m-0 md:m-4">
    <VCard :body-class="[':uno: !p-0']">
      <template #header>
        <div class=":uno: block w-full bg-gray-50 px-4 py-3">
          <div
            class=":uno: relative flex h-9 flex-col flex-wrap items-start gap-4 sm:flex-row sm:items-center"
          >
            <HasPermission :permissions="['plugin:announcement:manage']">
              <div class=":uno: hidden items-center sm:flex">
                <input
                  v-model="checkedAll"
                  type="checkbox"
                  @change="handleCheckAllChange"
                />
              </div>
            </HasPermission>
            <div class=":uno: flex w-full flex-1 items-center sm:w-auto">
              <VSpace v-if="selectedAnnouncementNames.length > 0">
                <VButton type="danger" @click="handleDeleteTagInBatch">
                  删除
                </VButton>
              </VSpace>
              <SearchInput v-else v-model="keyword" />
            </div>
            <VSpace spacing="lg" class=":uno: flex-wrap">
              <FilterCleanButton
                v-if="hasFilters"
                @click="handleClearFilters"
              />
              <FilterDropdown
                v-model="selectedSort"
                label="排序"
                :items="[
                  {
                    label: '默认',
                  },
                  {
                    label: '较近创建',
                    value: 'metadata.creationTimestamp,desc',
                  },
                  {
                    label: '较早创建',
                    value: 'metadata.creationTimestamp,asc',
                  },
                ]"
              />
              <div class=":uno: flex flex-row gap-2">
                <div
                  class=":uno: group cursor-pointer rounded p-1 hover:bg-gray-200"
                  @click="refetch()"
                >
                  <IconRefreshLine
                    v-tooltip="'刷新'"
                    :class="{ ':uno: animate-spin text-gray-900': isFetching }"
                    class=":uno: h-4 w-4 text-gray-600 group-hover:text-gray-900"
                  />
                </div>
              </div>
            </VSpace>
          </div>
        </div>
      </template>
      <VLoading v-if="isLoading" />
      <Transition v-else-if="!announcements?.length" appear name="fade">
        <VEmpty
          message="你可以尝试刷新或者新建公告"
          title="当前没有公告"
        >
          <template #actions>
            <VSpace>
              <VButton @click="refetch">
                刷新
              </VButton>
              <VButton
                v-permission="['plugin:announcement:manage']"
                :route="{ name: 'AnnouncementCreate' }"
                type="secondary">
                <template #icon>
                  <IconAddCircle />
                </template>
                新建
              </VButton>
            </VSpace>
          </template>
        </VEmpty>
      </Transition>

      <Transition appear name="fade">
        <VEntityContainer>
          <AnnouncementListItem
            v-for="announcement in announcements"
            :key="announcement.metadata.name"
            :announcement="announcement"
            :is-selected="isSelection(announcement)"
          >
            <template #checkbox>
              <input
                v-model="selectedAnnouncementNames"
                :value="announcement.metadata.name"
                type="checkbox"
              />
            </template>
          </AnnouncementListItem>
        </VEntityContainer>
      </Transition>
      <template #footer>
        <VPagination
          v-model:page="page"
          v-model:size="size"
          page-label="页"
          size-label="条 / 页"
          :total-label="`共 ${total} 项数据`"
          :total="total"
          :size-options="[20, 30, 50, 100]"
        />
      </template>
    </VCard>
  </div>
</template>
