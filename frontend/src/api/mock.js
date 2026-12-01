const stations = [
  { id: 1, name: '大学城一号充电站', address: '南校区东门停车场', status: '运营中', operator: '校园能源中心', pileCount: 12, freeCount: 5 },
  { id: 2, name: '科技园快充站', address: '科技楼地下停车区', status: '运营中', operator: '绿能出行', pileCount: 8, freeCount: 2 },
  { id: 3, name: '北门综合服务站', address: '北门商业街西侧', status: '维护中', operator: '校园能源中心', pileCount: 6, freeCount: 0 }
]

const piles = [
  { id: 1, stationId: 1, code: 'P001', type: '快充', power: 120, price: 1.68, status: '空闲' },
  { id: 2, stationId: 1, code: 'P002', type: '慢充', power: 60, price: 1.02, status: '充电中' },
  { id: 3, stationId: 1, code: 'P003', type: '快充', power: 120, price: 1.68, status: '故障' },
  { id: 4, stationId: 2, code: 'P101', type: '快充', power: 180, price: 1.88, status: '充电中' },
  { id: 5, stationId: 2, code: 'P102', type: '慢充', power: 80, price: 1.16, status: '空闲' },
  { id: 6, stationId: 3, code: 'P201', type: '慢充', power: 40, price: 0.92, status: '维护中' }
]

let orders = [
  { id: 1, orderNo: 'EV20260705001', owner: '张同学', stationName: '大学城一号充电站', pileCode: 'P002', amount: 48.5, power: 28.6, status: '已完成', startTime: '2026-07-04 14:10' },
  { id: 2, orderNo: 'EV20260705002', owner: '李同学', stationName: '科技园快充站', pileCode: 'P101', amount: 63.2, power: 33.4, status: '充电中', startTime: '2026-07-05 09:20' },
  { id: 3, orderNo: 'EV20260705003', owner: '王老师', stationName: '大学城一号充电站', pileCode: 'P001', amount: 35.8, power: 20.1, status: '已取消', startTime: '2026-07-05 11:00' }
]

export function getOverview() {
  return {
    stationTotal: stations.length,
    pileTotal: piles.length,
    activeOrderTotal: orders.filter((item) => item.status === '充电中').length,
    todayIncome: '266.40'
  }
}

export function getStations() {
  return stations
}

export function getPiles() {
  return piles.map((pile) => ({
    ...pile,
    stationName: stations.find((station) => station.id === pile.stationId)?.name ?? '-'
  }))
}

export function getOrders() {
  return orders
}

export function createOrder(payload) {
  const order = {
    id: orders.length + 1,
    orderNo: `EV${Date.now()}`,
    owner: payload.owner,
    stationName: payload.stationName,
    pileCode: payload.pileCode,
    amount: payload.amount,
    power: payload.power,
    status: '充电中',
    startTime: new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
  }

  orders = [order, ...orders]
  return order
}
