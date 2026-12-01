import { request } from './http'
import { getCurrentUser } from '../utils/auth'

const STATION_STATUS = { 0: '已关闭', 1: '运营中' }
const PILE_STATUS = { 1: '空闲', 2: '充电中', 3: '故障', 4: '维护中' }
const PILE_TYPE = { 1: '快充', 2: '慢充' }
const ORDER_STATUS = { 1: '充电中', 2: '已完成', 3: '已取消' }

function pick(source, keys, fallback = '') {
  for (const key of keys) {
    if (source?.[key] !== undefined && source?.[key] !== null) {
      return source[key]
    }
  }
  return fallback
}

function normalizeList(payload) {
  if (Array.isArray(payload)) {
    return payload
  }
  if (payload?.records && Array.isArray(payload.records)) {
    return payload.records
  }
  if (payload?.list && Array.isArray(payload.list)) {
    return payload.list
  }
  if (payload?.rows && Array.isArray(payload.rows)) {
    return payload.rows
  }
  return []
}

function requireUser() {
  const user = getCurrentUser()
  if (!user?.userId) {
    throw new Error('未获取到登录用户ID，请重新登录')
  }
  return user
}

function normalizeLoginResult(payload, role) {
  return {
    userId: pick(payload, ['userId', 'id', 'operatorId', 'carOwnerId']),
    username: pick(payload, ['username', 'account', 'loginName']),
    name: pick(payload, ['name', 'nickname', 'realName', 'username']),
    role
  }
}

export async function login(form) {
  const role = form.role || 'operator'
  const path = role === 'carOwner' ? '/car-owner/login' : '/operator/login'
  const data = await request(path, {
    method: 'POST',
    body: JSON.stringify({
      username: form.username,
      password: form.password
    })
  })
  return normalizeLoginResult(data || {}, role)
}

export async function register(form) {
  const role = form.role || 'operator'
  const path = role === 'carOwner' ? '/car-owner/register' : '/operator/register'

  return request(path, {
    method: 'POST',
    body: JSON.stringify({
      username: form.username,
      password: form.password,
      name: form.name,
      phone: form.phone,
      email: role === 'operator' ? form.email : undefined,
      plateNumber: role === 'carOwner' ? form.plateNumber : undefined
    })
  })
}

export async function fetchStations() {
  const user = requireUser()
  const list = normalizeList(
    await request('/operator/stations', {
      params: { operatorId: user.userId }
    })
  )

  return list.map((item) => ({
    id: pick(item, ['id', 'stationId']),
    name: pick(item, ['stationName', 'name']),
    address: pick(item, ['address']),
    status: pick(item, ['statusText'], STATION_STATUS[pick(item, ['status'], '')] || '未知'),
    operator: user.name || user.username || '-',
    pileCount: Number(pick(item, ['pileCount', 'totalPiles'], 0)),
    freeCount: Number(pick(item, ['freeCount', 'idleCount', 'availableCount'], 0))
  }))
}

export async function createStation(payload) {
  const user = requireUser()
  return request('/operator/stations', {
    method: 'POST',
    params: { operatorId: user.userId },
    body: JSON.stringify(payload)
  })
}

export async function fetchPiles(query = {}) {
  const user = requireUser()
  const path = user.role === 'carOwner' ? '/car-owner/piles' : '/operator/piles'
  const params = user.role === 'carOwner'
    ? query
    : { operatorId: user.userId, ...query }

  const list = normalizeList(await request(path, { params }))

  return list.map((item) => ({
    id: pick(item, ['id', 'pileId']),
    stationId: pick(item, ['stationId']),
    code: pick(item, ['pileCode', 'code']),
    type: pick(item, ['typeText'], PILE_TYPE[pick(item, ['type'], '')] || '-'),
    power: Number(pick(item, ['power'], 0)),
    price: Number(pick(item, ['pricePerKwh', 'price'], 0)),
    status: pick(item, ['statusText'], PILE_STATUS[pick(item, ['status'], '')] || '未知'),
    stationName: pick(item, ['stationName'], '-')
  }))
}

export async function createPile(payload) {
  const user = requireUser()
  return request('/operator/piles', {
    method: 'POST',
    params: { operatorId: user.userId },
    body: JSON.stringify(payload)
  })
}

export async function updatePile(pileId, payload) {
  return request(`/operator/piles/${pileId}`, {
    method: 'PUT',
    body: JSON.stringify(payload)
  })
}

export async function deletePile(pileId) {
  return request(`/operator/piles/${pileId}`, {
    method: 'DELETE'
  })
}

export async function fetchOrders(query = {}) {
  const user = requireUser()
  const path = user.role === 'carOwner' ? '/car-owner/orders' : '/operator/orders'
  const params = user.role === 'carOwner'
    ? { carOwnerId: user.userId, ...query }
    : { operatorId: user.userId, ...query }

  const list = normalizeList(await request(path, { params }))

  return list.map((item) => ({
    id: pick(item, ['id', 'orderId']),
    orderNo: pick(item, ['orderNo']),
    owner: pick(item, ['carOwnerName', 'ownerName', 'owner'], user.name || user.username),
    stationName: pick(item, ['stationName'], '-'),
    pileCode: pick(item, ['pileCode'], '-'),
    amount: Number(pick(item, ['totalAmount', 'amount'], 0)),
    power: Number(pick(item, ['powerConsumed', 'power'], 0)),
    status: pick(item, ['statusText'], ORDER_STATUS[pick(item, ['status'], '')] || '未知'),
    startTime: pick(item, ['startTime', 'createdAt'], '-')
  }))
}

export async function submitOrder(payload) {
  const user = requireUser()
  return request('/car-owner/orders/start', {
    method: 'POST',
    params: { carOwnerId: user.userId },
    body: JSON.stringify(payload)
  })
}

export async function endOrder(orderId, payload) {
  const user = requireUser()
  return request(`/car-owner/orders/${orderId}/end`, {
    method: 'PUT',
    params: { carOwnerId: user.userId },
    body: JSON.stringify(payload)
  })
}

export async function fetchPileUsage() {
  const user = requireUser()
  return request('/operator/piles/usage', {
    params: { operatorId: user.userId }
  })
}
