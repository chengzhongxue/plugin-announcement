import {AnnouncementSpecStatusEnum, AnnouncementSpecTypeEnum, AnnouncementSpecVisibleEnum} from '@/api/generated'

export const AnnouncementSpecStatusOptions = [
  {
    label: '普通',
    value: AnnouncementSpecStatusEnum.Info,
  },
  {
    label: '警告',
    value: AnnouncementSpecStatusEnum.Warning,
  },
  {
    label: '紧急',
    value: AnnouncementSpecStatusEnum.Danger,
  }
];


export const AnnouncementSpecTypeOptions = [
  {
    label: '系统',
    value: AnnouncementSpecTypeEnum.System,
  },
  {
    label: '活动',
    value: AnnouncementSpecTypeEnum.Event,
  },
];

export const AnnouncementSpecVisibleOptions = [
  {
    label: '所有人',
    value: AnnouncementSpecVisibleEnum.All,
  },
  {
    label: '登录用户',
    value: AnnouncementSpecVisibleEnum.Login,
  },
  {
    label: '角色组',
    value: AnnouncementSpecVisibleEnum.Role,
  }
];

