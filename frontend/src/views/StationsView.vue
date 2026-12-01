<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { createStation, fetchPiles, fetchStations } from '../api/charging'
import { getCurrentUser } from '../utils/auth'

const keyword = ref('')
const loading = ref(true)
const submitting = ref(false)
const error = ref('')
const success = ref('')
const stations = ref([])
const piles = ref([])
const currentUser = getCurrentUser()

const form = reactive({
  stationName: '',
  address: '',
  longitude: '',
  latitude: ''
})

const filteredStations = computed(() =>
  stations.value
    .map((station) => {
      const stationPiles = piles.value.filter((pile) => String(pile.stationId) === String(station.id))
      const freeCount = stationPiles.filter((pile) => pile.status === '空闲').length

      return {
        ...station,
        pileCount: stationPiles.length,
        freeCount
      }
    })
    .filter((station) => {
      const text = `${station.name}${station.address}${station.operator}`.toLowerCase()
      return text.includes(keyword.value.trim().toLowerCase())
    })
)

async function loadData() {
  if (currentUser?.role === 'carOwner') {
    error.value = '当前登录为车主账号，无法查看运营商站点管理数据'
    loading.value = false
    return
  }

  loading.value = true
  error.value = ''

  try {
    const [stationList, pileList] = await Promise.all([fetchStations(), fetchPiles()])
    stations.value = stationList
    piles.value = pileList
  } catch (err) {
    error.value = err.message || '充电站数据加载失败'
  } finally {
    loading.value = false
  }
}

async function submitStationForm() {
  if (!form.stationName.trim()) {
    error.value = '请输入充电站名称'
    return
  }

  submitting.value = true
  error.value = ''
  success.value = ''

  try {
    await createStation({
      stationName: form.stationName,
      address: form.address,
      longitude: form.longitude ? Number(form.longitude) : null,
      latitude: form.latitude ? Number(form.latitude) : null
    })

    form.stationName = ''
    form.address = ''
    form.longitude = ''
    form.latitude = ''
    success.value = '充电站新增成功'
    await loadData()
  } catch (err) {
    error.value = err.message || '充电站新增失败'
  } finally {
    submitting.value = false
  }
}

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

    <section class="panel">
      <div class="panel-head">
        <h3>新增充电站</h3>
        <span>用于运营商录入新的充电站点信息</span>
      </div>

      <form class="inline-form" @submit.prevent="submitStationForm">
        <input v-model="form.stationName" type="text" placeholder="充电站名称" />
        <input v-model="form.address" type="text" placeholder="详细地址" />
        <input v-model="form.longitude" type="number" step="0.000001" placeholder="经度" />
        <input v-model="form.latitude" type="number" step="0.000001" placeholder="纬度" />
        <button class="primary-button" type="submit" :disabled="submitting">
          {{ submitting ? '提交中...' : '新增充电站' }}
        </button>
      </form>
    </section>

    <section class="toolbar">
      <input v-model="keyword" type="text" placeholder="搜索充电站名称、地址或运营商" />
    </section>

    <section v-if="loading" class="panel empty-state">
      正在加载充电站数据...
    </section>

    <section v-else class="card-grid">
      <article v-for="station in filteredStations" :key="station.id" class="info-card">
        <div class="card-head">
          <div>
            <h3>{{ station.name }}</h3>
            <p>{{ station.address }}</p>
          </div>
          <span class="status-tag" :class="station.status">{{ station.status }}</span>
        </div>

        <div class="card-metrics">
          <div>
            <span>运营商</span>
            <strong>{{ station.operator }}</strong>
          </div>
          <div>
            <span>充电桩总数</span>
            <strong>{{ station.pileCount }}</strong>
          </div>
          <div>
            <span>当前空闲</span>
            <strong>{{ station.freeCount }}</strong>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>
