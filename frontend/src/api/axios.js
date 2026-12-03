import axios from 'axios'

// Dev: VITE_API_URL is empty and the Vite proxy forwards /api to Spring Boot.
// Production: set VITE_API_URL to the deployed backend, e.g. https://my-api.example.com
const api = axios.create({
  baseURL: `${import.meta.env.VITE_API_URL || ''}/api`,
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// If a stored token is rejected (expired, user deleted or disabled), log out.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const hadToken = !!localStorage.getItem('token')
    if (error.response?.status === 401 && hadToken) {
      localStorage.removeItem('token')
      if (window.location.pathname !== '/login') {
        window.location.assign('/login')
      }
    }
    return Promise.reject(error)
  },
)

export function getErrorMessage(error) {
  return (
    error.response?.data?.message ||
    (error.response ? 'Something went wrong' : 'Cannot reach the server. Is the backend running?')
  )
}

export default api
