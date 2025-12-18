import axios from 'axios'

export const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

export async function doChat(roomId: number, userPrompt: string) {
  const res = await api.post(`/${roomId}/chat`, null, { params: { userPrompt } })
  return res.data as string
}

export type RoomSummary = {
  roomId: number
  started: boolean
  ended: boolean
  createdAt: string
}

export async function getRooms() {
  const res = await api.get('/rooms')
  return res.data as RoomSummary[]
}

export type ChatHistory = {
  roomId: number
  started: boolean
  ended: boolean
  currentRiddleId?: string
  history: { role: 'user' | 'host'; content: string; time: string }[]
}

export async function getHistory(roomId: number) {
  const res = await api.get(`/${roomId}/history`)
  return res.data as ChatHistory
}
