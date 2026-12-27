function readCookie(name) {
  const row = document.cookie.split('; ').find((c) => c.startsWith(`${name}=`))
  return row ? decodeURIComponent(row.slice(name.length + 1)) : ''
}

export async function api(path, options = {}) {
  const headers = { ...options.headers }
  if (options.method && options.method !== 'GET') {
    headers['X-XSRF-TOKEN'] = readCookie('XSRF-TOKEN')
  }
  const response = await fetch(`/api${path}`, { ...options, headers })
  if (!response.ok) {
    const error = new Error(`Request failed: ${response.status}`)
    error.status = response.status
    throw error
  }
  const text = await response.text()
  return text ? JSON.parse(text) : null
}

export function postJson(path, data) {
  return api(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
}
