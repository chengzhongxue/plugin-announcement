<script lang="ts" setup>
import {
  VDropdownItem,
  VEntity,
  VEntityField,
  VStatusDot,
  Dialog,
  Toast,
  VTag
} from "@halo-dev/components";
import type {Announcement} from "@/api/generated";
import { utils } from '@halo-dev/ui-shared'
import { announcementCoreApiClient } from '@/api'
import { useRouter } from "vue-router";
import {useQueryClient} from "@tanstack/vue-query";
import { computed } from 'vue'
import {AnnouncementSpecStatusOptions, AnnouncementSpecTypeOptions, AnnouncementSpecVisibleOptions} from '@/constant'

const router = useRouter();
const queryClient = useQueryClient();

const props = withDefaults(
  defineProps<{
    announcement: Announcement;
    isSelected?: boolean;
  }>(),
  { isSelected: false }
);

const handleDelete = async () => {
  Dialog.warning({
    title: "确定要删除该商品吗？",
    description: "删除之后将无法恢复。",
    confirmType: "danger",
    confirmText: "确定",
    cancelText: "取消",
    onConfirm: async () => {
      try {
        await announcementCoreApiClient.announcement.deleteAnnouncement({
          name: props.announcement.metadata.name as string
        })

        Toast.success("删除成功");
      } catch (error) {
        console.error("Failed to delete announcement", error);
      } finally {
        queryClient.invalidateQueries({ queryKey: ["announcement:announcements"] });
      }
    },
  });
};

const typeText = computed(() => {
  const type = AnnouncementSpecTypeOptions.find(type => type.value == props.announcement.spec.type);
  return type ? type.label : "未知"
});

const statusText = computed(() => {
  const status = AnnouncementSpecStatusOptions.find(status => status.value == props.announcement.spec.status);
  return status ? status.label : "未知"
});

const statusState = computed(() => {
  let status = props.announcement.spec.status;
  if (status == 'warning') {
    return "warning";
  }
  if (status == 'danger') {
    return 'error';
  }
  return 'default';
});

const visibleText = computed(() => {
  const visible = AnnouncementSpecVisibleOptions.find(visible => visible.value == props.announcement.spec.visible);
  return visible ? visible.label : "未知"
});

function handleRouteToDetail() {
  router.push({
    name: "AnnouncementDetail",
    params: { name: props.announcement.metadata.name },
  });
}


function handleRouteToUpdate() {
  router.push({
    name: "AnnouncementUpdate",
    params: { name: props.announcement.metadata.name },
  });
}

</script>
<template>
  <VEntity :is-selected="isSelected">
    <template #checkbox>
      <HasPermission :permissions="['plugin:announcement:manage']">
        <slot name="checkbox" />
      </HasPermission>
    </template>
    <template #start>
      <VEntityField :title="announcement.spec.title" @click="handleRouteToDetail">
      </VEntityField>
    </template>
    <template #end>
      <VEntityField>
        <template #description>
          <VTag >
            {{typeText}}
          </VTag>
        </template>
      </VEntityField>
      <VEntityField>
        <template #description>
          <VStatusDot
            :state="statusState"
            :text="statusText"
            animate
          />
        </template>
      </VEntityField>
      <VEntityField :description="visibleText">
      </VEntityField>
      <VEntityField>
        <template #description>
          <span class=":uno: truncate text-xs tabular-nums text-gray-500">
            {{ utils.date.format(announcement.metadata.creationTimestamp) }}
          </span>
        </template>
      </VEntityField>
      <VEntityField v-if="announcement.metadata.deletionTimestamp">
        <template #description>
          <VStatusDot
            v-tooltip="'刪除中'"
            state="warning"
            animate
          />
        </template>
      </VEntityField>
    </template>
    <template #dropdownItems>
      <VDropdownItem @click="handleRouteToDetail">
        详情
      </VDropdownItem>
      <HasPermission :permissions="['plugin:announcement:manage']">
        <VDropdownItem @click="handleRouteToUpdate">
          编辑
        </VDropdownItem>
        <VDropdownItem type="danger" @click="handleDelete">
          删除
        </VDropdownItem>
      </HasPermission>
    </template>
  </VEntity>
</template>
