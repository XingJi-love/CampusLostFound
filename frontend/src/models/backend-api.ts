import type { LLMService } from '.';
import type { ChatRequest } from './types';
import { LLM_MODELS } from './config';
import type { ModelOption } from './types';
import { useChatModelStore } from '@/store';
import type { HistoryList, IMessage } from '@/types';
import { aiModelAvatar, customerAvatar } from '@/mock-data/mock-chat-view';

/**
 * 后端 API 返回的响应结构（对应后端 ChatResponseDto）
 */
interface BackendChatResponse {
  content: string;
  reasoningContent?: string | null;
}

/**
 * 后端返回的单条消息项（对应后端 ChatHistoryResponseDto.ChatMessageItem）
 */
interface BackendHistoryMessageItem {
  from: 'user' | 'assistant';
  content: unknown;
}

/**
 * 归一化消息内容：支持多种后端返回格式
 * 1. 纯文本字符串 → 直接使用
 * 2. JSON 对象 { content: "xxx" } → 提取 .content
 * 3. Java toString 格式 "ChatResponseDto(content=xxx, ...)" → 正则提取 content 值
 */
function normalizeMessageContent(content: unknown): string {
  // 字符串类型
  if (typeof content === 'string') {
    const str = content.trim();

    // 尝试解析 JSON 对象格式（新数据）：{"content":"xxx","reasoningContent":"yyy"}
    if (str.startsWith('{')) {
      try {
        const parsed = JSON.parse(str) as Record<string, unknown>;
        if (typeof parsed.content === 'string') return parsed.content;
      } catch {
        // 不是有效 JSON，继续尝试其他格式
      }
    }

    // 兼容 Java toString 格式（旧数据）：ChatResponseDto(content=xxx, reasoningContent=yyy)
    const javaToStringMatch = str.match(/content=(.*?)(?:,\s*reasoningContent|}$)/s);
    if (javaToStringMatch?.[1]) {
      // 去除可能的首尾引号（Java toString 中字符串值会带双引号）
      return javaToStringMatch[1].trim().replace(/^["']|["']$/g, '');
    }

    return str; // 普通文本
  }
  
  // 对象类型（如果后端直接返回了对象而非序列化后的字符串）
  if (content !== null && typeof content === 'object') {
    const obj = content as Record<string, unknown>;
    if (typeof obj.content === 'string') return obj.content;
  }
  
  return String(content ?? '');
}

/**
 * 后端返回的对话历史项（对应后端 ChatHistoryResponseDto）
 */
interface BackendHistoryItem {
  chatId: string;
  messages: BackendHistoryMessageItem[];
  updateDate: string;
  updateTime: string;
  /** 该会话使用的模型标签（对应前端 ModelOption.label），旧数据可能为 null */
  model?: string | null;
}

/**
 * 构建从 ModelOption.label 到完整 ModelOption 的映射表。
 * 与 chat-model.vue 中构建 agentList 的逻辑保持一致。
 */
function buildModelOptionMap(): Map<string, ModelOption> {
  const map = new Map<string, ModelOption>();
  for (const item of LLM_MODELS) {
    if (item.models?.length) {
      for (const model of item.models) {
        const label = model.name;
        if (!map.has(label)) {
          map.set(label, {
            label,
            modelName: model.modelName ?? model.name,
            providerKey: item.providerKey,
            clientKey: item.clientKey,
            active: false,
            iconPath: model.iconPath,
            enableThink: model.enableThink,
          });
        }
      }
    }
  }
  return map;
}

const modelOptionMap = buildModelOptionMap();

/**
 * 根据模型标签查找对应的 ModelOption。
 * 找不到（旧数据/配置已删除）时返回 undefined，由调用方 fallback 到当前选中模型。
 */
function resolveModelOption(label?: string | null): ModelOption | undefined {
  if (!label) return undefined;
  return modelOptionMap.get(label);
}

export class BackendApiService implements LLMService {
  private sessionId: string;

  constructor(sessionId?: string) {
    this.sessionId = sessionId || `USER${Date.now()}`;
  }

  async chat(request: ChatRequest): Promise<string> {
    try {
      const chatModelStore = useChatModelStore();
      const modelName = chatModelStore.currentModel?.modelName || '';
      // 模型标签（label）作为唯一标识存储到后端，便于历史记录还原显示
      const modelLabel = chatModelStore.currentModel?.label || '';

      const params = new URLSearchParams({
        sessionId: this.sessionId,
        chat: request.content,
        ...(modelName ? { model: modelName } : {}),
        ...(modelLabel ? { modelLabel } : {}),
      });

      const response = await fetch(`/api/help?${params.toString()}`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      // 解析 JSON 响应（ChatResponseDto）
      const data: BackendChatResponse = await response.json();

      console.log('[BackendApi] 完整响应:', JSON.stringify(data));
      console.log('[BackendApi] reasoningContent 长度:', data.reasoningContent?.length ?? 0);
      (request as any)._reasoningContent = data.reasoningContent || '';

      return data.content || '服务返回为空，请稍后再试';
    } catch (error) {
      console.error('后端API调用失败:', error);
      return '连接服务器失败，请检查后端服务是否启动';
    }
  }

  /**
   * 删除指定对话的所有聊天历史记录。
   *
   * @param chatId 对话唯一标识（UUID格式）
   * @returns Promise<boolean> 是否删除成功
   */
  static async deleteHistory(chatId: string): Promise<boolean> {
    try {
      const response = await fetch(`/api/history/${chatId}`, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      console.log('[BackendApi] 删除对话历史成功, chatId:', chatId);
      return true;
    } catch (error) {
      console.error('[BackendApi] 删除对话历史失败:', error);
      return false;
    }
  }

  /**
   * 获取所有对话历史列表（从后端数据库查询）。
   *
   * @returns Promise<HistoryList | null> 成功返回历史列表，失败返回 null
   */
  static async getHistoryList(): Promise<HistoryList | null> {
    try {
      const response = await fetch('/api/history', {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json',
        },
      });

      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }

      const data: BackendHistoryItem[] = await response.json();

      // 获取当前模型信息作为 fallback（旧数据后端不返回 model 字段时使用）
      const chatModelStore = useChatModelStore();

      // 将后端数据转换为前端 IHistoryItem 格式
      const historyList: HistoryList = data.map((item) => ({
        chatId: item.chatId,
        updateDate: item.updateDate,
        updateTime: item.updateTime,
        // 优先使用后端返回的 model 标签映射回 ModelOption；找不到时 fallback 到当前选中模型
        chatModel: resolveModelOption(item.model) ?? chatModelStore.currentModel ?? undefined,
        messages: item.messages.map((msg) => {
          const isUser = msg.from === 'user';
          // AI 消息的 content 是 JSON 序列化的 ChatResponseDto，尝试提取 reasoningContent
          let reasoningContent = '';
          let normalizedContent = normalizeMessageContent(msg.content);
          
          if (!isUser && typeof msg.content === 'string' && msg.content.trim().startsWith('{')) {
            try {
              const parsed = JSON.parse(msg.content.trim()) as Record<string, unknown>;
              if (typeof parsed.reasoningContent === 'string' && parsed.reasoningContent) {
                reasoningContent = parsed.reasoningContent;
              }
              // 如果有独立的 content 字段且 reasoningContent 已提取，使用它
              if (typeof parsed.content === 'string' && parsed.content && reasoningContent) {
                normalizedContent = parsed.content;
              }
            } catch {
              // 不是有效 JSON，保持 normalizedContent 不变
            }
          }

          return {
            from: msg.from,
            content: normalizedContent,
            avatarPosition: isUser ? 'side-right' : 'side-left',
            avatarConfig: isUser ? { ...customerAvatar } : { ...aiModelAvatar },
            // AI 消息补充关键字段，确保渲染正确
            ...(isUser ? {} : {
              reasoning_content: reasoningContent || undefined,
              complete: true,
              loading: false,
              isThinkShrink: true, // 默认折叠思考过程
            }),
          };
        }) as IMessage[],
      }));

      console.log('[BackendApi] 获取对话历史成功, 共', historyList.length, '个会话');
      return historyList;
    } catch (error) {
      console.error('[BackendApi] 获取对话历史失败:', error);
      return null;
    }
  }
}
