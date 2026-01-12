<script lang="ts" setup>
import {useRoute} from "vue-router";
import {useQuery} from "@tanstack/vue-query";
import {computed} from "vue";
import {
  VPageHeader,
  VSpace,
  VButton,
  VDescription,
  VDescriptionItem, 
  VStatusDot,
  VTag
} from "@halo-dev/components";
import StreamlinePlumpAnnouncementMegaphone from '~icons/streamline-plump/announcement-megaphone';
import {announcementApiClient} from "@/api";
import {AnnouncementSpecStatusOptions, AnnouncementSpecTypeOptions, AnnouncementSpecVisibleOptions} from "@/constant";
import type {Role} from "@halo-dev/api-client";

const route = useRoute();

const { data: detail, refetch: refetchDetail } = useQuery({
  queryKey: ["announcement:announcement-detail", route.params.name],
  queryFn: async () => {
    const name = route.params.name;
    const { data } = await announcementApiClient.announcement.getAnnouncementDetails(
    {
      name: name as string
    })
    return data;
  },
  refetchOnWindowFocus: false,
  enabled: computed(() => !!route.params.name),
});

const typeText = computed(() => {
  const type = AnnouncementSpecTypeOptions.find(type => type.value == detail.value?.announcement.spec.type);
  return type ? type.label : "未知"
});

const statusText = computed(() => {
  const status = AnnouncementSpecStatusOptions.find(status => status.value == detail.value?.announcement.spec.status);
  return status ? status.label : "未知"
});

const statusState = computed(() => {
  let status = detail.value?.announcement.spec.status;
  if (status == 'warning') {
    return "warning";
  }
  if (status == 'danger') {
    return 'error';
  }
  return 'default';
});

const visibleText = computed(() => {
  const visible = AnnouncementSpecVisibleOptions.find(visible => visible.value == detail.value?.announcement.spec.visible);
  return visible ? visible.label : "未知"
});

function getRoleDisplayName(role: Role) {
  return role.metadata.annotations?.["rbac.authorization.halo.run/display-name"];
}

</script>
<template>
  <VPageHeader :title="detail?.announcement.spec.title">
    <template #icon>
      <StreamlinePlumpAnnouncementMegaphone/>
    </template>
    <template #actions>
      <VSpace>
        <VButton
          size="sm"
          type="default"
          @click="$router.back()"
        >
          返回
        </VButton>
      </VSpace>
    </template>
  </VPageHeader>
  <div class=":uno: flex h-full flex-col overflow-hidden border-t gap-4 lg:flex-row bg-white p-3" style="height: calc(100vh - 3.5rem)">
    <div class=":uno: flex min-w-0 flex-1 shrink flex-col gap-4 rounded-lg overflow-auto !border p-3">
      <article class="markdown-body" v-html="detail?.announcement.spec.content">
      </article>
    </div>
    <div class=":uno: w-full rounded-lg overflow-auto !border lg:w-94">
      <VDescription>
        <VDescriptionItem
          label="置顶"
          :content="detail?.announcement.spec.pinned  ? '是' : '否'"
        />
        <VDescriptionItem
          label="类型"
          :content="typeText"
        />
        <VDescriptionItem
          label="状态"
        >
          <VStatusDot
            :state="statusState"
            :text="statusText"
            animate
          />
        </VDescriptionItem>
        <VDescriptionItem
          label="可见性"
          :content="visibleText"
        >
        </VDescriptionItem>
        <VDescriptionItem
          label="可见的角色组"
          v-if="detail?.announcement.spec.visible == 'role'"
        >
          <div class=":uno: flex gap-1">
            <template v-for="(role,index) in detail?.roles" :key="index">
              <VTag>
                {{ getRoleDisplayName(role) }}
              </VTag>
            </template>
          </div>
        </VDescriptionItem>
      </VDescription>
    </div>
  </div>
</template>
