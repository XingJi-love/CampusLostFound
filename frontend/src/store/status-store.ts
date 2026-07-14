import { defineStore } from 'pinia';
import { v4 as uuidv4 } from 'uuid';
import { ref, watch } from 'vue';

const CHAT_ID_STORAGE_KEY = 'campus-lost-found-current-chat-id';

function loadChatId(): string {
  try {
    return localStorage.getItem(CHAT_ID_STORAGE_KEY) || '';
  } catch {
    return '';
  }
}

function saveChatId(id: string) {
  try {
    localStorage.setItem(CHAT_ID_STORAGE_KEY, id);
  } catch {
    // 忽略写入失败
  }
}

export const useChatStatusStore = defineStore('chat-status', () => {
  const startChat = ref(false);
  const currentChatId = ref(loadChatId());

  watch(currentChatId, (val) => saveChatId(val));

  const newChatId = () => {
    currentChatId.value = uuidv4();
  };

  return { startChat, currentChatId, newChatId };
});
