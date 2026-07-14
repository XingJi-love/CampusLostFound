import { aiModelAvatar, customerAvatar } from "@/mock-data/mock-chat-view";
import { Client, type LLMService } from "@/models";
import { MODEL_CONFIGS } from "@/models/config";
import type { IMessage } from "@/types";
import dayjs from "dayjs";
import { defineStore } from "pinia";
import { ref } from "vue";
import { useChatHistoryStore } from "./history-store";
import { useChatModelStore } from "./model-store";
import { useChatStatusStore } from "./status-store";
import type { ChunkResponse } from "@/models/types";

export const useChatMessageStore = defineStore("chat-message", () => {
  const chatStatusStore = useChatStatusStore();
  const chatHistoryStore = useChatHistoryStore();
  const chatModelStore = useChatModelStore();
  const messages = ref<IMessage[]>([]);
  const messageChangeCount = ref(0);
  let client: LLMService;

  function ask(question: string, answer?: string) {
    if (question === "") {
      return;
    }
    if (!messages.value.length) {
      chatStatusStore.startChat = true;
      chatStatusStore.newChatId();
    }
    chatHistoryStore.addHistory(
      chatStatusStore.currentChatId,
      dayjs().format("YYYY-MM-DD HH:mm"),
      messages.value,
      chatModelStore.currentModel
    );
    messages.value.push({
      from: "user",
      content: question,
      avatarPosition: "side-right",
      avatarConfig: { ...customerAvatar },
    });
    messageChangeCount.value++;
    getAIAnswer(answer ?? question);
  }

  const getAIAnswer = (content: string) => {
    const now = Date.now();
    messages.value.push({
      from: "assistant",
      content: "",
      reasoning_content: "",
      avatarPosition: "side-left",
      avatarConfig: { ...aiModelAvatar },
      loading: true,
      complete: false,
      startTime: now,  // 初始化 startTime，确保思考耗时计算正确
    });

    if (MODEL_CONFIGS.enableMock) {
      /* 模拟流式数据返回 */
      setTimeout(async () => {
        messages.value.at(-1).loading = false;
        for (let i = 0; i < content.length; ) {
          await new Promise((r) => setTimeout(r, 300 * Math.random()));
          const step = Math.max(
            5,
            Math.floor(content.length / 20) * Math.random()
          );
          i += step;
          messages.value[messages.value.length - 1].content = content.slice(
            0,
            i
          );
          messageChangeCount.value++;
        }
        chatHistoryStore.addHistory(
          chatStatusStore.currentChatId,
          dayjs().format("YYYY-MM-DD HH:mm"),
          messages.value,
          chatModelStore.currentModel
        );
      }, 1000);
    } else {
      // 使用后端 API 调用
      let request: any = {
        content,
      };

      if (!chatModelStore.currentModel) {
        return;
      }

      client = new Client(
        chatModelStore.currentModel.clientKey,
        chatModelStore.currentModel.providerKey,
        chatStatusStore.currentChatId
      ).client;

      // OpenAI 客户端使用流式回调接收 reasoning_content
      if (chatModelStore.currentModel.clientKey === 'openai') {
        client.chat({
          ...request,
          messages: messages.value.slice(0, -1).map(m => ({
            from: m.from,
            content: String(m.content),
          })),
          streamOptions: {
            onMessage: onMessageChange,
            onComplete: () => {
              onMessageComplete();
              chatHistoryStore.addHistory(
                chatStatusStore.currentChatId,
                dayjs().format("YYYY-MM-DD HH:mm"),
                messages.value,
                chatModelStore.currentModel
              );
            },
          },
        });
      } else {
        // 后端 API（返回 JSON 含可选 reasoningContent）
        // 【关键】直接用 request 对象传入（不用展开），这样 backend-api.ts 挂载的 _reasoningContent
        // 和 .then() 中读取的是同一个引用
        request.messages = messages.value.slice(0, -1).map(m => ({
          from: m.from,
          content: String(m.content),
        }));
        request.streamOptions = {
          onMessage: onMessageChange,
          onComplete: () => {
            onMessageComplete();
            chatHistoryStore.addHistory(
              chatStatusStore.currentChatId,
              dayjs().format("YYYY-MM-DD HH:mm"),
              messages.value,
              chatModelStore.currentModel
            );
          },
        };
        client.chat(request).then(async (res) => {
          messages.value.at(-1).loading = false;

          // 【调试】确认 _reasoningContent 是否成功挂载
          const reasoningText = (request as any)._reasoningContent || '';
          console.log('[MessageStore] _reasoningContent 长度:', reasoningText.length);
          if (reasoningText) {
            console.log('[MessageStore] reasoningContent 前100字:', reasoningText.slice(0, 100));
          }

          // 先模拟 reasoning_content 打字效果
          if (reasoningText) {
            for (let i = 0; i < reasoningText.length; ) {
              await new Promise((r) => setTimeout(r, 10 + Math.random() * 15));
              const step = Math.max(3, Math.floor(Math.random() * 8));
              i += step;
              messages.value[messages.value.length - 1].reasoning_content = reasoningText.slice(0, i);
              messageChangeCount.value++;
            }
            // 思考完成，记录时间
            if (!messages.value.at(-1).endTime) {
              messages.value.at(-1).endTime = Date.now();
            }
          }

          // 再模拟 content 打字效果
          for (let i = 0; i < res.length; ) {
            await new Promise((r) => setTimeout(r, 20 + Math.random() * 30));
            const step = Math.max(1, Math.floor(Math.random() * 3) + 1);
            i += step;
            messages.value[messages.value.length - 1].content = res.slice(0, i);
            messageChangeCount.value++;
          }

          messages.value.at(-1).complete = true;

          // 打字动画结束后保存历史记录
          chatHistoryStore.addHistory(
            chatStatusStore.currentChatId,
            dayjs().format("YYYY-MM-DD HH:mm"),
            messages.value,
            chatModelStore.currentModel
          );
        });
      }
    }
  };

  const onMessageChange = (msg: ChunkResponse) => {
    messages.value.at(-1).loading = false;
    const currentMessage = messages.value[messages.value.length - 1];
    if (!currentMessage.startTime) {
      currentMessage.startTime = Date.now();
    }
    if (!currentMessage.endTime && (msg.content || msg.reasoning_content)) {
      currentMessage.endTime = Date.now();
    }
    currentMessage.reasoning_content += msg.reasoning_content || '';
    currentMessage.content += msg.content || '';
    messageChangeCount.value++;
  };

  const onMessageComplete = () => {
    messages.value.at(-1).loading = false;
    messages.value.at(-1).complete = true;
  };

  return { messages, messageChangeCount, ask };
});
