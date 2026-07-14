import type { ModelOption } from "@/models/types";
import type { HistoryList, IMessage } from "@/types";
import { defineStore } from "pinia";
import { ref, watch } from "vue";
import { BackendApiService } from "@/models/backend-api";

const HISTORY_STORAGE_KEY = "campus-lost-found-chat-history";
const ACTIVE_ID_STORAGE_KEY = "campus-lost-found-chat-active-id";

function loadFromStorage<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function saveToStorage(key: string, value: unknown) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // 忽略写入失败（如容量不足或隐私模式）
  }
}

export const useChatHistoryStore = defineStore("chat-history", () => {
  const historyList = ref<HistoryList>(
    loadFromStorage<HistoryList>(HISTORY_STORAGE_KEY, [])
  );

  /**
   * 从后端加载对话历史（应用启动时自动调用）。
   *
   * <p>采用"后端优先 + 本地回退"策略：
   * <ol>
   *   <li>优先调用 GET /api/history 从数据库获取最新历史</li>
   *   <li>成功则覆盖 localStorage 和 Pinia Store</li>
   *   <li>失败（网络错误/服务不可用）则静默降级到本地缓存</li>
   * </ol>
   */
  const fetchFromBackend = async () => {
    const backendData = await BackendApiService.getHistoryList();
    if (backendData !== null) {
      // 后端数据有效：更新 Store 和 localStorage
      historyList.value = backendData;
      saveToStorage(HISTORY_STORAGE_KEY, backendData);
      console.log('[HistoryStore] 已从后端加载对话历史, 共', backendData.length, '个会话');
    } else {
      // 后端不可用：保持 localStorage 中的缓存数据（已在初始化时加载）
      console.log('[HistoryStore] 后端不可用，使用本地缓存, 共', historyList.value.length, '个会话');
    }
  };

  // 应用启动时立即从后端同步数据
  fetchFromBackend();
  const activeHistoryId = ref<string>(
    loadFromStorage<string>(ACTIVE_ID_STORAGE_KEY, "")
  );

  // activeHistoryId 变化时持久化（频率低，可直接 watch）
  watch(activeHistoryId, (val) => saveToStorage(ACTIVE_ID_STORAGE_KEY, val));

  const persistHistory = () => saveToStorage(HISTORY_STORAGE_KEY, historyList.value);

  const addHistory = (
    chatId: string,
    date: string,
    messages: IMessage[],
    chatModel?: ModelOption
  ) => {
    const index = historyList.value.findIndex((item) => item.chatId === chatId);
    const [d, time] = date.split(" ");
    setActiveHistoryId(chatId);
    if (index !== -1) {
      historyList.value[index].messages = messages;
      historyList.value[index].updateDate = d;
      historyList.value[index].updateTime = time;
      historyList.value[index].chatModel = chatModel;
    } else {
      historyList.value.unshift({
        chatId,
        chatModel,
        updateDate: d,
        updateTime: time,
        messages,
      });
    }
    persistHistory();
  };

  const deleteHistory = (chatId: string) => {
    const index = historyList.value.findIndex((item) => item.chatId === chatId);
    historyList.value.splice(index, 1);
    if (activeHistoryId.value === chatId) {
      activeHistoryId.value = "";
    }
    persistHistory();
  };

  const setActiveHistoryId = (chatId: string) => {
    activeHistoryId.value = chatId;
  };

  return {
    historyList,
    activeHistoryId,
    addHistory,
    deleteHistory,
    setActiveHistoryId,
  };
});
