<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { login, register } from '../api/charging'
import { setCurrentUser } from '../utils/auth'

const router = useRouter()
const mode = ref('login')

const loginForm = reactive({
  role: 'operator',
  username: '',
  password: ''
})

const registerForm = reactive({
  role: 'operator',
  username: '',
  password: '',
  name: '',
  phone: '',
  email: '',
  plateNumber: ''
})

const fieldErrors = reactive({
  username: '',
  password: '',
  name: '',
  phone: '',
  email: '',
  plateNumber: ''
})

const state = reactive({
  loading: false,
  error: '',
  success: ''
})

// ========== 自动 trim ==========
function trimForm() {
  registerForm.username = registerForm.username.trim()
  registerForm.password = registerForm.password.trim()
  registerForm.name = registerForm.name.trim()
  registerForm.phone = registerForm.phone.trim()
  registerForm.email = registerForm.email.trim()
  registerForm.plateNumber = registerForm.plateNumber.trim()
}

// ========== 客户端校验规则 ==========
const RULES = {
  username: {
    test: (v) => {
      if (!v) return '用户名不能为空'
      if (v.length < 3 || v.length > 20) return '用户名长度需在 3-20 个字符之间'
      if (!/^[a-zA-Z0-9_]+$/.test(v)) return '用户名只能包含字母、数字和下划线'
      return ''
    },
    placeholder: '3-20位字母、数字或下划线，如: zhang_san'
  },
  password: {
    test: (v) => {
      if (!v) return '密码不能为空'
      if (v.length < 6 || v.length > 20) return '密码长度需在 6-20 个字符之间'
      return ''
    },
    placeholder: '6-20位密码，区分大小写'
  },
  name: {
    test: (v) => {
      if (!v) return '名称不能为空'
      if (v.length > 50) return '名称不能超过 50 个字符'
      return ''
    },
    placeholderOperator: '公司名称，如: 星星充电运营商',
    placeholderCarOwner: '真实姓名，如: 张三'
  },
  phone: {
    test: (v) => {
      if (!v) return '' // 选填
      if (!/^1[3-9]\d{9}$/.test(v)) return '手机号需为 11 位中国大陆手机号，如: 13812345678'
      return ''
    },
    placeholder: '选填，11位手机号，如: 13812345678'
  },
  email: {
    test: (v) => {
      if (!v) return '' // 选填
      if (!/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/.test(v)) return '邮箱格式不正确，如: abc@example.com'
      return ''
    },
    placeholder: '选填，如: abc@example.com'
  },
  plateNumber: {
    test: (v) => {
      if (!v) return '' // 选填
      if (!/^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤川青藏琼宁][A-HJ-NP-Z][A-HJ-NP-Z0-9]{4,5}[A-HJ-NP-Z0-9挂学警港澳]$/.test(v)) return '车牌号格式不正确，如: 京A12345'
      return ''
    },
    placeholder: '选填，如: 京A12345 或 沪B67890'
  }
}

// ========== 单字段失焦校验 ==========
function validateField(field) {
  const rule = RULES[field]
  if (rule) {
    fieldErrors[field] = rule.test(registerForm[field])
  }
}

// ========== 提交前全量校验 ==========
function validateAll() {
  trimForm()

  let hasError = false

  // 必填字段
  ;['username', 'password', 'name'].forEach((field) => {
    fieldErrors[field] = RULES[field].test(registerForm[field])
    if (fieldErrors[field]) hasError = true
  })

  // 选填字段
  ;['phone', 'email', 'plateNumber'].forEach((field) => {
    fieldErrors[field] = RULES[field].test(registerForm[field])
    if (fieldErrors[field]) hasError = true
  })

  return !hasError
}

const errorHint = computed(() => {
  if (!state.error) return ''

  if (state.error.includes('用户名已存在')) {
    return '当前用户名已被注册，换一个试试吧。'
  }

  if (state.error.includes('用户名或密码错误')) {
    return '请确认登录身份、用户名和密码是否输入正确。'
  }

  if (state.error.includes('不能为空')) {
    return '请把表单必填项填写完整后再提交。'
  }

  if (state.error.includes('网络连接失败') || state.error.includes('NetworkError')) {
    return '请确认后端已启动（localhost:8080），然后重试。'
  }

  return '请根据上方提示修改后再重试。'
})

watch(mode, () => {
  state.error = ''
  state.success = ''
  Object.keys(fieldErrors).forEach((k) => (fieldErrors[k] = ''))
})

async function submitLogin() {
  state.loading = true
  state.error = ''
  state.success = ''

  try {
    const user = await login(loginForm)
    setCurrentUser(user)
    router.push('/dashboard')
  } catch (error) {
    state.error = error.message || '登录失败'
  } finally {
    state.loading = false
  }
}

async function submitRegister() {
  state.error = ''
  state.success = ''

  if (!validateAll()) return

  state.loading = true

  try {
    await register(registerForm)
    state.success = '注册成功！请使用刚才的账号登录。'
    loginForm.role = registerForm.role
    loginForm.username = registerForm.username
    loginForm.password = registerForm.password
    mode.value = 'login'
  } catch (error) {
    state.error = error.message || '注册失败'
  } finally {
    state.loading = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-panel intro-panel">
      <span class="eyebrow">新能源 · 充电运营</span>
      <h1>EV Charging System</h1>
      <p>
        面向新能源汽车充电运营场景，提供登录注册、运营商管理、车主充电与订单查询等完整业务流程。
      </p>

      <div class="feature-list">
        <div class="feature-card">
          <strong>运营商端</strong>
          <span>支持充电站、充电桩、订单与收益相关管理。</span>
        </div>
        <div class="feature-card">
          <strong>车主端</strong>
          <span>支持查询充电桩、开始充电、查看充电历史。</span>
        </div>
      </div>
    </section>

    <section class="login-panel form-panel">
      <div class="auth-switch">
        <button
          class="switch-button"
          :class="{ active: mode === 'login' }"
          type="button"
          @click="mode = 'login'"
        >
          登录
        </button>
        <button
          class="switch-button"
          :class="{ active: mode === 'register' }"
          type="button"
          @click="mode = 'register'"
        >
          注册
        </button>
      </div>

      <h2>{{ mode === 'login' ? '登录系统' : '注册账号' }}</h2>
      <p class="panel-tip">
        {{ mode === 'login' ? '使用已有账号进入系统' : '填写以下信息创建新账号（标注"选填"的字段可不填）' }}
      </p>

      <!-- 后端/网络错误 -->
      <p v-if="state.error" class="form-error">{{ state.error }}</p>
      <p v-if="errorHint && state.error" class="form-hint">{{ errorHint }}</p>
      <p v-if="state.success" class="form-success">{{ state.success }}</p>

      <!-- ========== 登录表单 ========== -->
      <form v-if="mode === 'login'" class="form-grid" @submit.prevent="submitLogin">
        <label>
          <span>登录身份</span>
          <select v-model="loginForm.role">
            <option value="operator">运营商</option>
            <option value="carOwner">车主</option>
          </select>
        </label>
        <label>
          <span>用户名</span>
          <input v-model="loginForm.username" type="text" placeholder="请输入用户名" />
        </label>
        <label>
          <span>密码</span>
          <input v-model="loginForm.password" type="password" placeholder="请输入密码" />
        </label>
        <button class="primary-button" type="submit" :disabled="state.loading">
          {{ state.loading ? '登录中...' : '进入系统' }}
        </button>
      </form>

      <!-- ========== 注册表单 ========== -->
      <form v-else class="form-grid" @submit.prevent="submitRegister" novalidate>
        <!-- 注册身份 -->
        <label>
          <span>注册身份</span>
          <select v-model="registerForm.role">
            <option value="operator">运营商</option>
            <option value="carOwner">车主</option>
          </select>
          <small>选择"运营商"可管理充电站和充电桩；选择"车主"可查找充电桩并下单充电。</small>
        </label>

        <!-- 用户名 -->
        <label :class="{ 'has-error': fieldErrors.username }">
          <span>用户名 <em>*</em></span>
          <input
            v-model="registerForm.username"
            type="text"
            :placeholder="RULES.username.placeholder"
            @blur="validateField('username')"
          />
          <small v-if="fieldErrors.username" class="field-error">{{ fieldErrors.username }}</small>
          <small v-else>3-20位，只能使用字母、数字和下划线，注册后不可修改。</small>
        </label>

        <!-- 密码 -->
        <label :class="{ 'has-error': fieldErrors.password }">
          <span>密码 <em>*</em></span>
          <input
            v-model="registerForm.password"
            type="password"
            :placeholder="RULES.password.placeholder"
            @blur="validateField('password')"
          />
          <small v-if="fieldErrors.password" class="field-error">{{ fieldErrors.password }}</small>
          <small v-else>6-20位，建议使用字母+数字组合，区分大小写。</small>
        </label>

        <!-- 名称 -->
        <label :class="{ 'has-error': fieldErrors.name }">
          <span>{{ registerForm.role === 'operator' ? '运营商名称' : '真实姓名' }} <em>*</em></span>
          <input
            v-model="registerForm.name"
            type="text"
            :placeholder="registerForm.role === 'operator' ? RULES.name.placeholderOperator : RULES.name.placeholderCarOwner"
            @blur="validateField('name')"
          />
          <small v-if="fieldErrors.name" class="field-error">{{ fieldErrors.name }}</small>
          <small v-else>{{ registerForm.role === 'operator' ? '您的公司或品牌名称。' : '请输入您的真实姓名。' }}</small>
        </label>

        <!-- 手机号 -->
        <label :class="{ 'has-error': fieldErrors.phone }">
          <span>手机号</span>
          <input
            v-model="registerForm.phone"
            type="text"
            maxlength="11"
            :placeholder="RULES.phone.placeholder"
            @blur="validateField('phone')"
          />
          <small v-if="fieldErrors.phone" class="field-error">{{ fieldErrors.phone }}</small>
          <small v-else>选填。11位中国大陆手机号，用于联系方式。</small>
        </label>

        <!-- 运营商 → 邮箱 / 车主 → 车牌号 -->
        <template v-if="registerForm.role === 'operator'">
          <label :class="{ 'has-error': fieldErrors.email }">
            <span>邮箱</span>
            <input
              v-model="registerForm.email"
              type="email"
              :placeholder="RULES.email.placeholder"
              @blur="validateField('email')"
            />
            <small v-if="fieldErrors.email" class="field-error">{{ fieldErrors.email }}</small>
            <small v-else>选填。用于接收系统通知。</small>
          </label>
        </template>

        <template v-else>
          <label :class="{ 'has-error': fieldErrors.plateNumber }">
            <span>车牌号</span>
            <input
              v-model="registerForm.plateNumber"
              type="text"
              :placeholder="RULES.plateNumber.placeholder"
              @blur="validateField('plateNumber')"
            />
            <small v-if="fieldErrors.plateNumber" class="field-error">{{ fieldErrors.plateNumber }}</small>
            <small v-else>选填。标准中国大陆车牌格式，如: 京A12345。</small>
          </label>
        </template>

        <button class="primary-button" type="submit" :disabled="state.loading">
          {{ state.loading ? '提交中...' : '完成注册' }}
        </button>
      </form>
    </section>
  </div>
</template>
