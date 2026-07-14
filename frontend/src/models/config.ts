import type { LLMModelsConfig } from "./types";
import DeepSeekIcon from "/deepseek-color.svg?url";
import QwenIcon from "/qwen.svg?url";

export const MODEL_CONFIGS = {
  stream: true,
  enableMock: false,
};

export enum LLMProviders {
  SILICON_FLOW = "siliconflow",
  DEEP_SEEK = "deepseek",
  QWEN = "qwen",
  BACKEND = "backend",
}

export enum LLMClientKey {
  openai = "openai",
  backend = "backend",
}

export const LLM_MODELS: LLMModelsConfig[] = [
  {
    // 后端失物招领服务
    providerKey: LLMProviders.BACKEND,
    apiPath: "/api",
    apiKey: "",
    models: [
      { name: "失物招领助手(Qwen)", iconPath: QwenIcon },
    ],
    available: true,
    clientKey: LLMClientKey.backend,
  },
  {
    // DeepSeek 失物招领助手（后端服务，调用 deepseek-v4-pro 模型）
    providerKey: LLMProviders.BACKEND,
    apiPath: "/api",
    apiKey: "",
    models: [
      { name: "失物招领助手(DeepSeek)", modelName: "deepseek-v4-pro", iconPath: DeepSeekIcon },
    ],
    available: true,
    clientKey: LLMClientKey.backend,
  },
  {
    // DeepSeek 直连
    providerKey: LLMProviders.DEEP_SEEK,
    apiPath: "/deepseek-api",
    apiKey: "sk-6b72dc0dc67f48ee97ebbc1ed19ac164",
    models: [
      { name: "deepseek-v4-pro", modelName: "deepseek-v4-pro", iconPath: DeepSeekIcon },
    ],
    available: true,
    clientKey: LLMClientKey.openai,
  },
];
