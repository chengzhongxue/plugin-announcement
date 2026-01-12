<script lang="ts" setup>
import {
  Toast,
  VPageHeader,
  VSpace,
  VButton,
  IconSave
} from "@halo-dev/components";
import { useRoute, useRouter } from "vue-router";
import { ref, onMounted, computed } from "vue";
import { useMutation } from "@tanstack/vue-query";
import { type AnnouncementRequest } from '@/api/generated'
import { announcementApiClient, announcementCoreApiClient } from '@/api'
import type {AxiosRequestConfig} from "axios";
import {ucApiClient} from "@halo-dev/api-client";
import HaloEditor from "@/components/editor/HaloEditor.vue";
import StreamlinePlumpAnnouncementMegaphone from '~icons/streamline-plump/announcement-megaphone';
import {AnnouncementSpecStatusOptions, AnnouncementSpecTypeOptions, AnnouncementSpecVisibleOptions} from '@/constant'

const route = useRoute();
const router = useRouter();
const formState = ref<AnnouncementRequest>({
  announcement: {
    apiVersion: "announcement.kunkunyu.com/v1alpha1",
    kind: "Announcement",
    metadata: {
      generateName: "announcement-",
      name: ""
    },
    spec: {
      title: "",
      content: "",
      pinned: false,
      type: 'system',
      status: 'info',
      visible: 'all'
    }
  },
  messagePush: {
    push: false,
    pushType: 'all'
  }
});


const isUpdateMode = computed(() => {
  return !!formState.value.announcement.metadata.creationTimestamp;
});

const handleSave = () => {
  isUpdateMode.value ? handleUpdate(formState.value) : handleCreate(formState.value)
};

const { mutateAsync: handleCreate, isLoading: createIsLoading } = useMutation({
  mutationFn: async (announcementRequest: AnnouncementRequest) => {
    return await announcementApiClient.announcement.createAnnouncement(
      {
        announcementRequest: announcementRequest
      }
    );
  },
  onSuccess(data) {
    Toast.success('创建成功');
    router.push({
      name: "Announcements",
    });
  }
});

const { mutateAsync: handleUpdate, isLoading: updateIsLoading } = useMutation({
  mutationFn: async (announcementRequest: AnnouncementRequest) => {
    return await announcementCoreApiClient.announcement.updateAnnouncement(
      {
        name: formState.value.announcement.metadata.name,
        announcement: announcementRequest.announcement
      }
    );
  },
  onSuccess() {
    Toast.success('更新成功');
    router.back();
  }
});


onMounted(async () => {
  if(route.name == "AnnouncementUpdate") {
    const {data} = await announcementCoreApiClient.announcement.getAnnouncement({
      name: route.params.name as string
    });
    formState.value.announcement = data;
  }
});

// Upload image
async function handleUploadImage(file: File, options?: AxiosRequestConfig) {

  const { data } = await ucApiClient.storage.attachment.createAttachmentForPost(
    {
      file,
      postName: formState.value.announcement.metadata.name,
      waitForPermalink: true,
    },
    options
  );
  return data;
}

</script>
<template>
  <VPageHeader :title="isUpdateMode ? formState.announcement.spec.title + ' (编辑)' : '新建公告'">
    <template #icon>
      <StreamlinePlumpAnnouncementMegaphone  />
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
        <VButton
          :loading="createIsLoading"
          size="md"
          type="secondary"
          @click="$formkit.submit('announcement-form')"
        >
          <template #icon>
            <IconSave class=":uno: h-full w-full" />
          </template>
          保存
        </VButton>
      </VSpace>
    </template>
  </VPageHeader>
  <div class=":uno: flex h-full flex-col overflow-hidden border-t gap-4 lg:flex-row bg-white p-3" style="height: calc(100vh - 3.5rem)">
    <div class=":uno: flex min-w-0 flex-1 shrink flex-col gap-4">
      <HaloEditor
        v-model:content="formState.announcement.spec.content"
        v-model:title="formState.announcement.spec.title"
        :upload-image="handleUploadImage"
      />
    </div>
    <div class=":uno: w-full rounded-lg overflow-auto !border p-3 lg:w-94">
      <OverlayScrollbarsComponent
        element="div"
        :options="{ scrollbars: { autoHide: 'scroll' } }"
        class=":uno: m-4"
        defer
      >
        <FormKit
          id="announcement-form"
          type="form"
          name="announcement-form"
          :config="{ validationVisibility: 'submit' }"
          :preserve="true"
          @submit="handleSave"
        >
          <FormKit
            v-model="formState.announcement.spec.title"
            type="text"
            label="标题"
            name="title"
            validation="required|length:0,100"
          />
          <FormKit
            v-model="formState.announcement.spec.pinned"
            type="switch"
            label="置顶"
            name="pinned"
          />
          <FormKit
            v-model="formState.announcement.spec.type"
            type="radio"
            label="类型"
            name="type"
            :options="AnnouncementSpecTypeOptions"
            validation="required"
          />
          <FormKit
            v-model="formState.announcement.spec.status"
            type="radio"
            label="状态"
            name="status"
            :options="AnnouncementSpecStatusOptions"
            validation="required"
          />
          <FormKit
            v-model="formState.announcement.spec.visible"
            type="radio"
            label="可见性"
            name="visible"
            :options="AnnouncementSpecVisibleOptions"
            validation="required"
          />
          <FormKit
            v-if="formState.announcement.spec.visible == 'role'"
            v-model="formState.announcement.spec.roles"
            type="roleSelect"
            label="可见的角色组"
            name="roles"
            multiple
            validation="required"
          />
          <FormKit
            v-if="!isUpdateMode"
            type="group"
            label="推送配置"
            v-model="formState.messagePush"
          >
            <FormKit
              type="switch"
              label="推送"
              name="push"
              validation="required"
            />
            <FormKit
              v-if="formState.messagePush.push"
              type="radio"
              label="推送类型"
              name="pushType"
              :options="[
                  {
                    label: '全部',
                    value: 'all',
                  },
                  {
                    label: '角色',
                    value: 'role',
                  },
                  {
                    label: '用户',
                    value: 'user',
                  },
                ]"
              validation="required"
            />
            <FormKit
              v-if="formState.messagePush.pushType == 'role'"
              type="roleSelect"
              label="通知的角色组"
              name="roles"
              multiple
              validation="required"
            />
            <FormKit
              v-if="formState.messagePush.pushType == 'user'"
              type="userSelect"
              label="通知的用户"
              name="users"
              multiple
              validation="required"
            />
          </FormKit>
        </FormKit>
      </OverlayScrollbarsComponent>
    </div>
  </div>
</template>
