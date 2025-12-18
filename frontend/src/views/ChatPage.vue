<template>
  <div class="chat-page">
    <a-layout class="layout">
      <a-layout-header class="header">
        <div class="header-left">
          <span class="room">房间号：{{ roomId }}</span>
        </div>
        <div class="header-right">
          <a-button :disabled="startDisabled" type="primary" @click="startGame">开始</a-button>
          <a-button :disabled="endDisabled" danger @click="endGame" style="margin-left: 8px;">结束</a-button>
        </div>
      </a-layout-header>

      <a-layout-content class="content">
        <div class="messages" ref="msgRef">
          <div v-for="(m, idx) in messages" :key="idx" class="msg-row" :class="m.role">
            <a-avatar class="avatar" :size="32">{{ m.role === 'host' ? 'AI' : '我' }}</a-avatar>
            <div class="bubble">
              <div class="bubble-inner" v-html="format(m.content)"></div>
            </div>
          </div>
        </div>
      </a-layout-content>

      <a-layout-footer class="footer">
        <a-input-group compact style="display:flex;">
          <a-input
            v-model:value="input"
            :disabled="sending"
            placeholder="输入消息（也可以输入“开始 / 提示 / 结束”）"
            @pressEnter="send"
          />
          <a-button type="primary" :loading="sending" @click="send">发送</a-button>
        </a-input-group>
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from 'vue'
import { doChat, getHistory, type ChatHistory } from '../api'
import { message as antdMessage } from 'ant-design-vue'
import { useRoute } from 'vue-router'

type ChatMsg = { role: 'user' | 'host'; content: string }

const route = useRoute()
const roomId = Number(route.params.roomId)

const messages = reactive<ChatMsg[]>([])
const input = ref('')
const sending = ref(false)

const startDisabled = ref(false)
const endDisabled = ref(false)

const msgRef = ref<HTMLDivElement | null>(null)

function format(s: string) {
  // 把换行转成 <br/>，避免直接渲染 

  return (s ?? '').replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('\n', '<br/>')
}

async function scrollToBottom() {
  await nextTick()
  const el = msgRef.value
  if (el) el.scrollTop = el.scrollHeight
}

function setEndDisabledIfNeeded(hostText: string) {
  if (hostText.includes('【游戏已结束】')) {
    endDisabled.value = true
  }
}

async function startGame() {
  if (startDisabled.value) return
  await sendPrompt('开始', { addUserBubble: true })
  startDisabled.value = true
}

async function endGame() {
  if (endDisabled.value) return
  await sendPrompt('结束', { addUserBubble: true })
}

async function send() {
  const text = input.value.trim()
  if (!text) return
  input.value = ''
  // 用户输入“开始”也等同开始按钮效果（并置灰开始）
  if (text === '开始') startDisabled.value = true
  await sendPrompt(text, { addUserBubble: true })
}

async function sendPrompt(text: string, opts: { addUserBubble: boolean }) {
  try {
    sending.value = true
    if (opts.addUserBubble) messages.push({ role: 'user', content: text })

    const host = await doChat(roomId, text)
    messages.push({ role: 'host', content: host })
    setEndDisabledIfNeeded(host)

    await scrollToBottom()
  } catch (e: any) {
    console.error(e)
    antdMessage.error('请求失败：请确认后端已启动（8080端口）')
  } finally {
    sending.value = false
  }
}

async function hydrateHistory() {
  try {
    const data: ChatHistory = await getHistory(roomId)
    // 恢复历史消息
    data.history?.forEach(m => messages.push({ role: m.role, content: m.content }))
    startDisabled.value = data.started || data.ended
    endDisabled.value = data.ended
  } catch (e) {
    console.error(e)
  }
}

onMounted(async () => {
  await hydrateHistory()
  // 如果没有历史消息，给出招呼语
  if (messages.length === 0) {
    messages.push({ role: 'host', content: '主持人：准备好了吗？点击【开始】开始游戏～' })
  }
  await scrollToBottom()
})
</script>

<style scoped>
.chat-page { height: 100%; }
.layout { height: 100%; }
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-inline: 16px;
  background: #fff;
  border-bottom: 1px solid rgba(0,0,0,.06);
}
.room { font-weight: 600; }

.content {
  padding: 12px;
  overflow: hidden;
}
.messages {
  height: 100%;
  max-width: 860px;
  margin: 0 auto;
  overflow-y: auto;
  padding: 8px 4px;
}
.msg-row {
  display: flex;
  align-items: flex-start;
  margin: 10px 0;
  gap: 10px;
}
.msg-row.user { flex-direction: row-reverse; }
.avatar { flex: 0 0 auto; }
.bubble { max-width: 75%; }
.bubble-inner {
  background: #ffffff;
  border: 1px solid rgba(0,0,0,.08);
  padding: 10px 12px;
  border-radius: 12px;
  line-height: 1.6;
  word-break: break-word;
  white-space: normal;
}
.msg-row.user .bubble-inner {
  background: #e6f4ff;
  border-color: rgba(0,0,0,.05);
}

.footer {
  background: #fff;
  border-top: 1px solid rgba(0,0,0,.06);
  padding: 12px 16px;
}
</style>
