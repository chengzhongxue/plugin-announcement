import { axiosInstance } from "@halo-dev/api-client";
import {
  AnnouncementV1alpha1Api,
  ConsoleApiAnnouncementKunkunyuComV1alpha1AnnouncementApi,
} from '@/api/generated'

const announcementCoreApiClient = {
  announcement: new AnnouncementV1alpha1Api(undefined, "", axiosInstance),

}

const announcementApiClient = {
  announcement: new ConsoleApiAnnouncementKunkunyuComV1alpha1AnnouncementApi(undefined, "", axiosInstance),
}



export { announcementCoreApiClient, announcementApiClient };
