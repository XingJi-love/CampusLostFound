import articleMd from '../mock-data/article.md?raw';
import formatDateMd from '../mock-data/formatDate.md?raw';
import greenTheme from '../mock-data/greenTheme.md?raw';
import helpMd from '../mock-data/help.md?raw';
import quickSortMd from '../mock-data/quicksort.md?raw';
import type { IMessageAvatar } from '../types/type-chat-view';

export const introPromptCn = {
  direction: 'horizontal',
  list: [
    {
      value: 'reportLost',
      label: '我要登记失物',
      iconConfig: { name: 'icon-info-o', color: '#5e7ce0' },
      desc: '描述你丢失的物品信息，快速登记备案',
    },
    {
      value: 'queryStatus',
      label: '查询招领进度',
      iconConfig: { name: 'icon-star', color: 'rgb(255, 215, 0)' },
      desc: '输入手机号查看物品匹配和认领状态',
    },
    {
      value: 'reportFound',
      label: '我捡到了东西',
      iconConfig: { name: 'icon-priority', color: '#3ac295' },
      desc: '发布拾获物品信息，帮助寻找失主',
    },
  ],
};
export const introPromptEn = {
  direction: 'horizontal',
  list: [
    {
      value: 'reportLost',
      label: 'Report Lost Item',
      iconConfig: { name: 'icon-info-o', color: '#5e7ce0' },
      desc: 'Describe your lost item for quick registration',
    },
    {
      value: 'queryStatus',
      label: 'Query Found Status',
      iconConfig: { name: 'icon-star', color: 'rgb(255, 215, 0)' },
      desc: 'Enter phone number to check item status',
    },
    {
      value: 'reportFound',
      label: 'I Found Something',
      iconConfig: { name: 'icon-priority', color: '#3ac295' },
      desc: 'Publish found item info to help find the owner',
    },
  ],
};

export const guessQuestionsCn = [
  { label: '我在食堂丢了一把雨伞怎么办', value: 'reportLost' },
  { label: '怎么查看我的失物有没有被找到', value: 'queryStatus' },
  { label: '捡到一张校园卡应该怎么处理', value: 'reportFound' },
  { label: '失物招领一般多久能有结果', value: 'faqTime' },
];
export const guessQuestionsEn = [
  { label: 'How to report a lost umbrella', value: 'reportLost' },
  { label: 'Check if my lost item was found', value: 'queryStatus' },
  { label: 'What to do with a found campus card', value: 'reportFound' },
  { label: 'How long does it take to find results', value: 'faqTime' },
];

export const mockAnswer = {
  quickSort: quickSortMd,
  theme: greenTheme,
  helpMd: helpMd,
  article: articleMd,
  formatDate: formatDateMd,
};

export const customerAvatar: IMessageAvatar = {
  imgSrc: 'https://matechat.gitcode.com/png/demo/userAvatar.svg',
  width: 32,
  height: 32,
};
export const aiModelAvatar: IMessageAvatar = {
  imgSrc: 'https://matechat.gitcode.com/logo.svg',
  width: 32,
  height: 32,
};
