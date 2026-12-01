<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchOrders, fetchPileUsage, fetchPiles, fetchStations } from '../api/charging'
import { getCurrentUser } from '../utils/auth'

const loading = ref(true)
const error = ref('')
const stations = ref([])
const orders = ref([])
const piles = ref([])
const pileUsage = ref([])
const currentUser = getCurrentUser()
const isCarOwner = currentUser?.role === 'carOwner'

const overview = computed(() => {
  if (isCarOwner) {
    return {
      stationTotal: orders.value.length,
      pileTotal: orders.value.filter((item) => item.status === '充电中').length,
      activeOrderTotal: orders.value.filter((item) => item.status === '已完成').length,
      todayIncome: orders.value
        .filter((item) => item.status !== '已取消')
        .reduce((sum, item) => sum + Number(item.amount || 0), 0)
        .toFixed(2)
    }
  }

  const activeOrderTotal = orders.value.filter((item) => item.status === '充电中').length
  const todayIncome = orders.value
    .filter((item) => item.status !== '已取消')
    .reduce((sum, item) => sum + Number(item.amount || 0), 0)
    .toFixed(2)

  return {
    stationTotal: stations.value.length,
    pileTotal: piles.value.length,
    activeOrderTotal,
    todayIncome
  }
})

const recentOrders = computed(() => orders.value.slice(0, 5))
const stationUtilization = computed(() =>
  stations.value.map((station) => ({
    ...station,
    pileCount: piles.value.filter((pile) => String(pile.stationId) === String(station.id)).length,
    freeCount: piles.value.filter(
      (pile) => String(pile.stationId) === String(station.id) && pile.status === '空闲'
    ).length,
    usedCount: piles.value.filter(
      (pile) => String(pile.stationId) === String(station.id) && pile.status !== '空闲'
    ).length
  }))
)

async function loadData() {
  loading.value = true
  error.value = ''

  try {
    if (isCarOwner) {
      orders.value = await fetchOrders()
      stations.value = []
      piles.value = []
    } else {
      const [stationList, pileList, orderList, usageList] = await Promise.all([
        fetchStations(),
        fetchPiles(),
        fetchOrders(),
        fetchPileUsage()
      ])
      stations.value = stationList
      piles.value = pileList
      orders.value = orderList
      pileUsage.value = usageList || []
    }
  } catch (err) {
    error.value = err.message || '首页数据加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page-stack">
    <section v-if="error" class="error-banner">
      {{ error }}
    </section>

    <section class="stats-grid">
      <article class="stat-card">
        <span>{{ isCarOwner ? '我的订单数' : '充电站总数' }}</span>
        <strong>{{ overview.stationTotal }}</strong>
      </article>
      <article class="stat-card">
        <span>{{ isCarOwner ? '进行中订单' : '充电桩总数' }}</span>
        <strong>{{ overview.pileTotal }}</strong>
      </article>
      <article class="stat-card">
        <span>{{ isCarOwner ? '已完成订单' : '进行中订单' }}</span>
        <strong>{{ overview.activeOrderTotal }}</strong>
      </article>
      <article class="stat-card">
        <span>{{ isCarOwner ? '累计消费' : '今日收入' }}</span>
        <strong>{{ overview.todayIncome }} 元</strong>
      </article>
    </section>

    <section v-if="loading" class="panel empty-state">
      正在加载首页数据...
    </section>

    <section v-else class="content-grid">
      <article class="panel">
        <div class="panel-head">
          <h3>{{ isCarOwner ? '最近订单' : '站点使用情况' }}</h3>
          <span>{{ isCarOwner ? '查看个人订单状态' : '按充电站查看空闲与占用状态' }}</span>
        </div>
        <div v-if="!isCarOwner" class="station-progress-list">
          <div v-for="station in stationUtilization" :key="station.id" class="progress-item">
            <div class="progress-meta">
              <div>
                <strong>{{ station.name }}</strong>
                <p>{{ station.address }}</p>
              </div>
              <span>{{ station.usedCount }}/{{ station.pileCount }}</span>
            </div>
            <div class="progress-track">
              <div
                class="progress-bar"
                :style="{ width: `${station.pileCount ? (station.usedCount / station.pileCount) * 100 : 0}%` }"
              />
            </div>
          </div>
        </div>
        <div v-else class="table-shell">
          <table>
            <thead>
              <tr>
                <th>订单号</th>
                <th>充电站</th>
                <th>充电桩</th>
                <th>金额</th>
                <th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in recentOrders" :key="item.id">
                <td>{{ item.orderNo }}</td>
                <td>{{ item.stationName }}</td>
                <td>{{ item.pileCode }}</td>
                <td>{{ item.amount }} 元</td>
                <td><span class="status-tag" :class="item.status">{{ item.status }}</span></td>
              </tr>
            </tbody>
          </table>
        </div>
      </article>

      <article v-if="!isCarOwner" class="panel">
        <div class="panel-head">
          <h3>最近订单</h3>
          <span>用于首页快速查看业务状态</span>
        </div>
        <div class="table-shell">
          <table>
            <thead>
              <tr>
                <th>订单号</th>
                <th>车主</th>
                <th>充电站</th>
                <th>金额</th>
                <th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in recentOrders" :key="item.id">
                <td>{{ item.orderNo }}</td>
                <td>{{ item.owner }}</td>
                <td>{{ item.stationName }}</td>
                <td>{{ item.amount }} 元</td>
                <td><span class="status-tag" :class="item.status">{{ item.status }}</span></td>
              </tr>
            </tbody>
          </table>
        </div>
      </article>
    </section>

    <!-- 运营商专属：充电桩使用排行 -->
    <section v-if="!isCarOwner && pileUsage.length > 0" class="panel">
      <div class="panel-head">
        <h3>充电桩使用排行</h3>
        <span>按累计收益降序，分析各桩使用效率，辅助优化网点布局</span>
      </div>
      <div class="table-shell">
        <table>
          <thead>
            <tr>
              <th>排名</th>
              <th>充电桩编号</th>
              <th>所属充电站</th>
              <th>类型</th>
              <th>完成订单</th>
              <th>累计时长(h)</th>
              <th>累计电量(kWh)</th>
              <th>累计收益(元)</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in pileUsage" :key="item.pileId">
              <td>
                <span v-if="index === 0">🥇</span>
                <span v-else-if="index === 1">🥈</span>
                <span v-else-if="index === 2">🥉</span>
                <span v-else>{{ index + 1 }}</span>
              </td>
              <td><strong>{{ item.pileCode }}</strong></td>
              <td>{{ item.stationName }}</td>
              <td><span class="status-tag" :class="item.type === 1 ? '快充' : '慢充'">{{ item.type === 1 ? '快充' : '慢充' }}</span></td>
              <td>{{ item.orderCount }} 单</td>
              <td>{{ item.totalHours }}</td>
              <td>{{ item.totalPower }}</td>
              <td><strong>{{ item.totalRevenue }}</strong></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>
