import axios from 'axios'
import router from '../router'

const http = axios.create({
  baseURL: '/api',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' }
})

http.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.clear()
      router.push('/login')
    }
    return Promise.reject(err)
  }
)

// User
export const register = (data) => http.post('/users/register', data)
export const login    = (data) => http.post('/users/login', data)
export const logout   = ()     => http.post('/users/logout')

// Post
export const getAllPosts  = ()           => http.get('/posts')
export const createPost   = (data)       => http.post('/posts', data)
export const updatePost   = (id, data)   => http.patch(`/posts/${id}`, data)
export const deletePost   = (id)         => http.delete(`/posts/${id}`)

// Comment
export const getComments  = (postId)     => http.get(`/posts/${postId}/comments`)
export const addComment   = (postId, data) => http.post(`/posts/${postId}/comments`, data)
