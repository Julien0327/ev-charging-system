<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { createPile, deletePile, fetchPiles, fetchStations, updatePile } from '../api/charging'
import { getCurrentUser } from '../utils/auth'

const piles = ref([])
const stations = ref([])
const loading = ref(true)
const submitting = ref(false)
const deletingId = ref(null)
const error = ref('')
const success = ref('')
const stationId = ref('')
const status = ref('')
const currentUser = getCurrentUser()

const form = reactive({
  id: '',
  stationId: '',
  pileCode: '',
  type: '1',
  power: '',
  pricePerKwh: '',
  status: '1'
})

const isEdit = computed(() => Boolean(form.id))

const filteredPiles = computed(() =>
  piles.value.filter((pile) => {
    const stationMatch = !stationId.value || String(pile.stationId) === stationId.value
    const statusMatch = !status.value || pile.status === status.value
    return stationMatch && statusMatch
  })
)

// 中文状态 → 数字码映射
const STATUS_TO_CODE = { '空闲': '1', '充电中': '2', '故障': '3', '维护中': '4' }

// 充电桩编号校验
const fieldError = ref('')

function validatePileCode() {
  const v = form.pileCode.trim()
  if (!v) {
    fieldError.value = '充电桩编号不能为空'
    return false
  }
  if (!/^[A-Za-z0-9]{2}-[A-Za-z0-9]{2}-[A-Za-z0-9]{3}$/.test(v)) {
    fieldError.value = '格式需为 XX-XX-XXX（字母或数字，如 CY-DC-001）'
    return false
  }
  fieldError.value = ''
  return true
}

function resetForm() {
  form.id = ''
  form.stationId = stations.value[0] ? String(stations.value[0].id) : ''
  form.pileCode = ''
  form.type = '1'
  form.power = ''
  form.pricePerKwh = ''
  form.status = '1'
  fieldError.value = ''
}

function fillForm(pile) {
  form.id = String(pile.id)
  form.stationId = String(pile.stationId)
  form.pileCode = pile.code
  form.type = pile.type === '慢充' ? '2' : '1'
  form.power = String(pile.power)
  form.pricePerKwh = String(pile.price)
  form.status = STATUS_TO_CODE[pile.status] || '1'
}

async function loadData() {
  if (currentUser?.role === 'carOwner') {
    error.value = '当前登录为车主账号，无法查看运营商充电桩管理数据'
    loading.value = false
    return
  }

  loading.value = true
  error.value = ''

  try {
    const [stationList, pileList] = await Promise.all([fetchStations(), fetchPiles()])
    stations.value = stationList
    piles.value = pileList

    if (!form.stationId) {
      resetForm()
    }
  } catch (err) {
    error.value = err.message || '充电桩数据加载失败'
  } finally {
    loading.value = false
  }
}

async function submitPileForm() {
  if (!validatePileCode()) return
  if (!form.stationId || !form.power || !form.pricePerKwh) {
    error.value = '请完整填写充电桩信息'
    return
  }

  submitting.value = true
  error.value = ''
  success.value = ''

  const payload = {
    stationId: Number(form.stationId),
    pileCode: form.pileCode,
    type: Number(form.type),
    power: Number(form.power),
    pricePerKwh: Number(form.pricePerKwh),
    status: Number(form.status)
  }

  try {
    if (isEdit.value) {
      await updatePile(Number(form.id), payload)
      success.value = '充电桩修改成功'
    } else {
      await createPile(payload)
      success.value = '充电桩新增成功'
    }

    resetForm()
    await loadData()
  } catch (err) {
    error.value = err.message || '保存充电桩失败'
  } finally {
    submitting.value = false
  }
}

async function removePile(pile) {
  const confirmed = window.confirm(`确认删除充电桩 ${pile.code} 吗？`)
  if (!confirmed) {
    return
  }

  deletingId.value = pile.id
  error.value = ''
  success.value = ''

  try {
    await deletePile(pile.id)
    success.value = '充电桩删除成功'
    if (String(pile.id) === form.id) {
      resetForm()
    }
    await loadData()
  } catch (err) {
    error.value = err.message || '删除充电桩失败'
  } finally {
    deletingId.value = null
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
        <h3>{{ isEdit ? '编辑充电桩' : '新增充电桩' }}</h3>
        <button v-if="isEdit" class="ghost-button" type="button" @click="resetForm">切换为新增</button>
      </div>

      <form class="inline-form" @submit.prevent="submitPileForm">
        <select v-model="form.stationId">
          <option value="">请选择充电站</option>
          <option v-for="station in stations" :key="station.id" :value="String(station.id)">
            {{ station.name }}
          </option>
        </select>

        <input v-model="form.pileCode" type="text" placeholder="充电桩编号(如 CY-DC-001)"
          @blur="validatePileCode" />
        <small v-if="fieldError" style="color:#dc2626;font-weight:500;">{{ fieldError }}</small>
        <small v-else style="color:#64748b;font-size:13px;">格式: 两位字母数字-两位-三位，如 CY-DC-001</small>

        <select v-model="form.type">
          <option value="1">快充</option>
          <option value="2">慢充</option>
        </select>

        <input v-model="form.power" type="number" min="1" step="0.1" placeholder="功率(kW)" />
        <input
          v-model="form.pricePerKwh"
          type="number"
          min="0.1"
          step="0.01"
          placeholder="电价(元/度)"
        />

        <select v-model="form.status">
          <option value="1">空闲</option>
          <option value="3">故障</option>
          <option value="4">维护中</option>
        </select>

        <button class="primary-button" type="submit" :disabled="submitting">
          {{ submitting ? '提交中...' : isEdit ? '保存修改' : '新增充电桩' }}
        </button>
      </form>
    </section>

    <section class="toolbar toolbar-split">
      <select v-model="stationId">
        <option value="">全部充电站</option>
        <option v-for="station in stations" :key="station.id" :value="String(station.id)">
          {{ station.name }}
        </option>
      </select>

      <select v-model="status">
        <option value="">全部状态</option>
        <option value="空闲">空闲</option>
        <option value="充电中">充电中</option>
        <option value="故障">故障</option>
        <option value="维护中">维护中</option>
      </select>
    </section>

    <section v-if="loading" class="panel empty-state">
      正在加载充电桩数据...
    </section>

    <section v-else class="table-shell panel">
      <table>
        <thead>
          <tr>
            <th>桩编号</th>
            <th>所属充电站</th>
            <th>类型</th>
            <th>功率</th>
            <th>电价</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="pile in filteredPiles" :key="pile.id">
            <td>{{ pile.code }}</td>
            <td>{{ pile.stationName }}</td>
            <td>{{ pile.type }}</td>
            <td>{{ pile.power }} kW</td>
            <td>{{ pile.price }} 元/度</td>
            <td><span class="status-tag" :class="pile.status">{{ pile.status }}</span></td>
            <td>
              <div class="order-action">
                <button class="small-button ghost-button" type="button" @click="fillForm(pile)">
                  编辑
                </button>
                <button
                  class="small-button ghost-button danger-button"
                  type="button"
                  :disabled="deletingId === pile.id"
                  @click="removePile(pile)"
                >
                  {{ deletingId === pile.id ? '删除中...' : '删除' }}
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>
