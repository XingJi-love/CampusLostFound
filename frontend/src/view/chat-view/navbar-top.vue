<template>
  <div class="navbar-top-container" ref="navbarRef">
    <div class="navbar-left">
      <McHeader
        :logoImg="GlobalConfig.logoPath || Logo"
        :title="$t('welcome.title') || GlobalConfig.title || 'MateChat'"
      ></McHeader>
    </div>
    <div class="navbar-right">
      <div class="switch-lang-container" @click.stop="toggleHistory">
        <i class="icon-history" />
      </div>
      <div v-if="showHistory" class="history-dropdown">
        <HistoryList class="navbar-top-history" />
      </div>
      <SwitchLang v-if="!GlobalConfig.language" />
      <Theme v-if="!GlobalConfig.theme" />
      <d-popover :position="['bottom-end']" trigger="hover">
        <template #content>
          <span class="devui-text">{{ $t("navbar.systemSetting") }}</span>
        </template>
        <div class="switch-lang-container">
          <i class="icon-setting system-setting" />
        </div>
      </d-popover>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from "vue";
import GlobalConfig from "@/global-config";
import { SwitchLang } from "@/view/navbar";
import { Theme } from "@/view/theme";
import { HistoryList } from "@view/history";
import Logo from "/logo.svg?url";

const navbarRef = ref<HTMLElement>();
const showHistory = ref(false);

const toggleHistory = () => {
  showHistory.value = !showHistory.value;
};

const closeHistory = (e: MouseEvent) => {
  if (showHistory.value && navbarRef.value && !navbarRef.value.contains(e.target as Node)) {
    showHistory.value = false;
  }
};

onMounted(() => {
  document.addEventListener("click", closeHistory);
});

onUnmounted(() => {
  document.removeEventListener("click", closeHistory);
});
</script>

<style scoped lang="scss">
@import "devui-theme/styles-var/devui-var.scss";

.navbar-top-container {
  display: none;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  height: 32px;
  padding: 0 8px;
  margin-top: 8px;

  .navbar-left,
  .navbar-right {
    display: flex;
    align-items: center;
  }

  .navbar-right {
    position: relative;

    .icon-history {
      display: none;
      cursor: pointer;
    }
  }

  .history-dropdown {
    position: absolute;
    top: 100%;
    right: -8px;
    margin-top: 8px;
    z-index: 1000;
    border-radius: 8px;
    box-shadow: $devui-shadow-length-connected-overlay $devui-shadow;
    background-color: $devui-global-bg;
    overflow: hidden;
    max-height: 60vh;
    width: 320px;
  }

  :deep(.mc-header-logo-container) {
    cursor: pointer;

    .mc-header-title {
      font-size: $devui-font-size !important;
    }
  }

  :deep(.switch-lang-container) {
    width: 28px;
    height: 28px;
    line-height: 28px;
    text-align: center;
    margin-left: 8px;
    color: $devui-text;
    border-radius: $devui-border-radius-card;
    cursor: pointer;

    &:hover {
      background-color: var(--mc-icon-hover-bg);
    }

    i {
      font-size: 16px;
    }
  }
}

.navbar-top-history {
  width: 320px;
  height: auto;
  max-height: 60vh;
  border-right: none;
}

.devui-text {
  color: $devui-text;
}

@media screen and (max-width: 940px) {
  .navbar-top-container {
    display: flex;
  }
}

@media screen and (max-width: 860px) {
  .icon-history {
    display: inline-block !important;
  }
}

body[ui-theme="infinity-theme"] {
  .navbar-top-history {
    backdrop-filter: blur(50px);
    background-color: rgba(249, 249, 249, 0.8);
  }
}

body[ui-theme="galaxy-theme"] {
  .navbar-top-history {
    background-color: $devui-global-bg;
  }
}
</style>
