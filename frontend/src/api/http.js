const BASE_URL = '/api'

async function parseResponse(response) {
  const text = await response.text()
  let data = null

  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = null
  }

  if (!response.ok) {
    throw new Error(data?.message || `请求失败: ${response.status}`)
  }

  return data
}

function unwrapResult(payload) {
  if (payload == null) {
    return payload
  }

  if (typeof payload !== 'object' || Array.isArray(payload)) {
    return payload
  }

  // 只要响应中有 code 字段，就按 Result<T> 格式处理
  if ('code' in payload) {
    const code = payload.code
    const successCodes = [undefined, null, 0, 200, '0', '200']

    if (!successCodes.includes(code)) {
      throw new Error(payload.message || '接口返回失败')
    }

    // data 存在则解包，不存在则返回 payload 本身（兼容 Result<Void>）
    return 'data' in payload ? payload.data : payload
  }

  return payload
}

function buildUrl(url, params) {
  const path = url.startsWith('/api') ? url.slice(4) : url
  const finalUrl = `${BASE_URL}${path}`

  if (!params || Object.keys(params).length === 0) {
    return finalUrl
  }

  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, String(value))
    }
  })

  const query = search.toString()
  return query ? `${finalUrl}?${query}` : finalUrl
}

export async function request(url, options = {}) {
  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), 10000)

  try {
    const response = await fetch(buildUrl(url, options.params), {
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {})
      },
      ...options,
      signal: controller.signal
    })

    const payload = await parseResponse(response)
    return unwrapResult(payload)
  } catch (error) {
    if (error.name === 'AbortError') {
      throw new Error('请求超时，请稍后重试')
    }

    if (error instanceof TypeError) {
      throw new Error('网络连接失败，请确认后端服务已启动')
    }

    throw error
  } finally {
    clearTimeout(timeoutId)
  }
}

export { BASE_URL }
