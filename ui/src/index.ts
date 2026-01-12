import { definePlugin } from '@halo-dev/ui-shared'
import { markRaw } from 'vue'
import "uno.css";
import StreamlinePlumpAnnouncementMegaphone from '~icons/streamline-plump/announcement-megaphone';
import "./styles/github-markdown-light.css";

export default definePlugin({
  components: {},
  routes: [
    {
      parentName: 'Root',
      route: {
        path: 'announcement',
        children: [{
          path: "",
          name: "Announcements",
          component: () => import('./views/Announcements.vue'),
          meta: {
            title: "公告管理",
            searchable: true,
            permissions: ["plugin:announcement:view"],
            menu: {
              name: "公告管理",
              group: "system",
              icon: markRaw(StreamlinePlumpAnnouncementMegaphone),
            }
          }
        }, {
          path: "create",
          name: "AnnouncementCreate",
          component: () => import('./views/AnnouncementEditing.vue'),
          meta: {
            title: "新建公告",
            searchable: true,
            hideFooter: true,
            permissions: ["plugin:announcement:manage"],
          }
        }, {
          path: ":name",
          children: [{
            path: "detail",
            name: "AnnouncementDetail",
            component: () => import('./views/AnnouncementDetail.vue'),
            meta: {
              title: "公告详情",
              searchable: false,
              hideFooter: true,
              permissions: ["plugin:announcement:view"],
            }
          }, {
            path: "update",
            name: "AnnouncementUpdate",
            component: () => import('./views/AnnouncementEditing.vue'),
            meta: {
              title: "编辑公告",
              searchable: false,
              hideFooter: true,
              permissions: ["plugin:announcement:manage"],
            }
          }]
        }
        ]
      },
    },
  ],
  extensionPoints: {},
})
