import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = 'Bearer ' + token
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default api

export const authApi = {
  login(data) { return api.post('/auth/login', data) },
  register(data) { return api.post('/auth/register', data) },
}

export const interviewApi = {
  start(data) { return api.post('/interviews/start', data) },
  answer(sessionId, questionId, data) {
    return api.post('/interviews/' + sessionId + '/questions/' + questionId + '/answer', data)
  },
  next(sessionId) { return api.post('/interviews/' + sessionId + '/next') },
  getHistory() { return api.get('/interviews/history') },
  getReport(sessionId) { return api.get('/interviews/' + sessionId + '/report') },
  getPositions() { return api.get('/positions') }
}
