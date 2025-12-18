<template>
  <div class="page">
    <a-card class="card">
      <h1 class="title">AI 急转弯</h1>
      <p class="sub">点击开始，进入聊天室</p>
      <a-button type="primary" size="large" block @click="goChat">点击开始</a-button>
    </a-card>

    <a-card class="history-card" title="往期对话记录">
      <template #extra>
        <a-button type="link" size="small" @click="loadRooms">刷新</a-button>
      </template>
      <a-empty v-if="rooms.length === 0" description="暂无记录" />
      <a-list v-else :data-source="rooms" item-layout="horizontal">
        <template #renderItem="{ item }">
          <a-list-item>
            <div class="room-row">
              <div>
                <div class="room-id">房间号：{{ item.roomId }}</div>
                <div class="meta">
                  {{ item.started ? '已开始' : '未开始' }} · {{ item.ended ? '已结束' : '进行中' }}
                </div>
              </div>
              <a-button type="link" @click="enterRoom(item.roomId)">查看记录</a-button>
            </div>
          </a-list-item>
        </template>
      </a-list>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getRooms, type RoomSummary } from '../api'

const router = useRouter()
const rooms = ref<RoomSummary[]>([])

function randomRoomId() {
  // 生成 6 位数字房间号
  return Math.floor(100000 + Math.random() * 900000)
}

function goChat() {
  const roomId = randomRoomId()
  router.push({ name: 'chat', params: { roomId } })
}

async function loadRooms() {
  rooms.value = await getRooms()
}

function enterRoom(roomId: number) {
  router.push({ name: 'chat', params: { roomId } })
}

onMounted(loadRooms)
</script>

<style scoped>
.page {
  height: 100%;
  display: grid;
  place-items: center;
  padding: 16px;
  gap: 16px;
  align-content: start;
}
.card, .history-card {
  width: min(720px, 100%);
  border-radius: 12px;
}
.title {
  margin: 0 0 8px;
  text-align: center;
}
.sub {
  margin: 0 0 16px;
  text-align: center;
  color: rgba(0,0,0,.65);
}
.room-row {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.room-id { font-weight: 600; }
.meta { color: rgba(0,0,0,.45); font-size: 12px; }
</style>
