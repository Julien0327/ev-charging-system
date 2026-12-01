<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { endOrder, fetchOrders, fetchPiles, submitOrder } from '../api/charging'
import { getCurrentUser } from '../utils/auth'

const currentUser = getCurrentUser()
const piles = ref([])
const orders = ref([])
const loading = ref(true)
const submitting = ref(false)
const endingOrderId = ref(null)
const error = ref('')
const success = ref('')

const form = reactive({
  owner: currentUser?.name || currentUser?.username || '',
  stationId: '',
  pileId: ''
})

const endForm = reactive({
  orderId: '',
  powerConsumed: ''
})

const stationOptions = computed(() => {
  const map = new Map()
  piles.value.forEach((item) => {
    const key = String(item.stationId || '')
    if (!map.has(key)) {
      map.set(key, {
        id: key,
        name: item.stationName || '未命名充电站'
      })
    }
  })
  return Array.from(map.values()).filter((item) => item.id)
})

const pileOptions = computed(() =>
  piles.value.filter((item) => {
    const stationMatch = !form.stationId || String(item.stationId) === form.stationId
    const statusMatch = item.status === '空闲' || item.status === '可用' || item.status === '未知'
    return stationMatch && statusMatch
  })
)

async function loadData() {
  if (currentUser?.role !== 'carOwner') {
    error.value = '当前登录不是车主账号，无法查看或创建车主订单'
    loading.value = false
    return
  }

  loading.value = true
  error.value = ''
  success.value = ''

  try {
    const [pileList, orderList] = await Promise.all([fetchPiles(), fetchOrders()])
    piles.value = pileList
    orders.value = orderList

    if (!form.stationId && stationOptions.value.length > 0) {
      form.stationId = stationOptions.value[0].id
    }
  } catch (err) {
    error.value = err.message || '订单数据加载失败'
  } finally {
    loading.value = false
  }
}

async function submitOrderForm() {
  const selectedPile = pileOptions.value.find((item) => String(item.id) === form.pileId)
  if (!selectedPile) {
    error.value = '请选择可用充电桩'
    return
  }

  submitting.value = true
  error.value = ''
  success.value = ''

  try {
    await submitOrder({
      pileId: Number(selectedPile.id)
    })
    await loadData()
    success.value = '开始充电成功'
  } catch (err) {
    error.value = err.message || '创建订单失败'
  } finally {
    submitting.value = false
  }
}

function openEndForm(order) {
  endForm.orderId = String(order.id)
  endForm.powerConsumed = order.power && Number(order.power) > 0 ? String(order.power) : ''
}

function cancelEndForm() {
  endForm.orderId = ''
  endForm.powerConsumed = ''
}

async function submitEndOrder(order) {
  if (!endForm.powerConsumed || Number(endForm.powerConsumed) <= 0) {
    error.value = '请输入大于 0 的充电电量'
    return
  }

  endingOrderId.value = order.id
  error.value = ''
  success.value = ''

  try {
    await endOrder(order.id, {
      powerConsumed: Number(endForm.powerConsumed)
    })
    cancelEndForm()
    await loadData()
    success.value = '结束充电成功'
  } catch (err) {
    error.value = err.message || '结束充电失败'
  } finally {
    endingOrderId.value = null
  }
}

watch(
  stationOptions,
  (options) => {
    if (!form.stationId && options.length > 0) {
      form.stationId = options[0].id
    }
  },
  { immediate: true }
)

watch(
  pileOptions,
  (options) => {
    const current = options.find((item) => String(item.id) === form.pileId)
    if (!current) {
      form.pileId = options[0] ? String(options[0].id) : ''
    }
  },
  { immediate: true }
)

onMounted(loadData)
</script>

<template>
  <div class="page-stack">
    <section v-if="error" class="error-banner">
      {{ error }}
    </section>

    <section v-if="success" class="success-banner">
      {{ success }}
    </section>

    <section v-if="currentUser?.role === 'carOwner'" class="panel">
      <div class="panel-head">
        <h3>开始充电</h3>
        <span>根据车主端接口提交开始充电请求</span>
      </div>

      <form class="inline-form" @submit.prevent="submitOrderForm">
        <input v-model="form.owner" type="text" placeholder="车主姓名" disabled />

        <select v-model="form.stationId">
          <option value="">请选择充电站</option>
          <option v-for="station in stationOptions" :key="station.id" :value="station.id">
            {{ station.name }}
          </option>
        </select>

        <select v-model="form.pileId">
          <option value="">请选择充电桩</option>
          <option v-for="pile in pileOptions" :key="pile.id" :value="String(pile.id)">
            {{ pile.code }} · {{ pile.type }} · {{ pile.power }}kW
          </option>
        </select>

        <button class="primary-button" type="submit" :disabled="submitting || !form.pileId">
          {{ submitting ? '提交中...' : '开始充电' }}
        </button>
      </form>
    </section>

    <section v-if="loading" class="panel empty-state">
      正在加载订单数据...
    </section>

    <section v-else-if="currentUser?.role === 'carOwner'" class="table-shell panel">
      <table>
        <thead>
          <tr>
            <th>订单号</th>
            <th>车主</th>
            <th>充电站</th>
            <th>充电桩</th>
            <th>电量</th>
            <th>金额</th>
            <th>状态</th>
            <th>开始时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in orders" :key="item.orderNo">
            <td>{{ item.orderNo }}</td>
            <td>{{ item.owner }}</td>
            <td>{{ item.stationName }}</td>
            <td>{{ item.pileCode }}</td>
            <td>{{ item.power }} kWh</td>
            <td>{{ item.amount }} 元</td>
            <td><span class="status-tag" :class="item.status">{{ item.status }}</span></td>
            <td>{{ item.startTime }}</td>
            <td>
              <div v-if="item.status === '充电中'" class="order-action">
                <template v-if="endForm.orderId === String(item.id)">
                  <input
                    v-model="endForm.powerConsumed"
                    class="table-input"
                    type="number"
                    min="0.1"
                    step="0.1"
                    placeholder="输入电量(kWh)"
                  />
                  <button
                    class="small-button primary-button"
                    type="button"
                    :disabled="endingOrderId === item.id"
                    @click="submitEndOrder(item)"
                  >
                    {{ endingOrderId === item.id ? '提交中...' : '确认结束' }}
                  </button>
                  <button class="small-button ghost-button" type="button" @click="cancelEndForm">
                    取消
                  </button>
                </template>
                <button class="small-button ghost-button" type="button" @click="openEndForm(item)" v-else>
                  结束充电
                </button>
              </div>
              <span v-else class="muted-text">-</span>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
