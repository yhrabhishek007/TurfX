import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:9988',
  headers: {
    'Content-Type': 'application/json'
  },
  timeout: 10000
})

api.interceptors.request.use((config) => {
  const savedUser = sessionStorage.getItem('turfxUser')

  if (savedUser) {
    const user = JSON.parse(savedUser)

    if (user?.token) {
      config.headers.Authorization =
        `${user.tokenType || 'Bearer'} ${user.token}`
    }
  }

  return config
})

export default api