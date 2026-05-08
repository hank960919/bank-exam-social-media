<template>
  <div class="home">

    <!-- 新增發文 -->
    <div class="post-form card">
      <textarea v-model="newContent" placeholder="分享你的想法..." rows="3"></textarea>
      <div class="form-footer">
        <span class="char-count">{{ newContent.length }} / 500</span>
        <button @click="submitPost" :disabled="!newContent.trim() || posting">
          {{ posting ? '發佈中...' : '發佈' }}
        </button>
      </div>
      <p class="err" v-if="postError">{{ postError }}</p>
    </div>

    <!-- 載入中 -->
    <div v-if="loading" class="loading">載入中...</div>

    <!-- 發文列表 -->
    <div v-for="post in posts" :key="post.postId" class="card post">

      <!-- 發文內容 -->
      <div class="post-header">
        <strong>{{ post.userName }}</strong>
        <span class="time">{{ formatDate(post.createdAt) }}</span>
      </div>
      <p class="post-content">{{ post.content }}</p>

      <!-- 編輯 / 刪除（只有自己的發文才顯示） -->
      <div class="post-actions" v-if="post.userId == currentUserId">
        <template v-if="editingId === post.postId">
          <textarea v-model="editContent" rows="2"></textarea>
          <button class="btn-sm btn-primary" @click="submitEdit(post.postId)">儲存</button>
          <button class="btn-sm" @click="editingId = null">取消</button>
        </template>
        <template v-else>
          <button class="btn-sm" @click="startEdit(post)">編輯</button>
          <button class="btn-sm btn-danger" @click="removePost(post.postId)">刪除</button>
        </template>
      </div>

      <!-- 留言區 -->
      <div class="comment-section">
        <button class="toggle-btn" @click="toggleComments(post.postId)">
          💬 {{ post.commentCount }} 則留言
          {{ openComments[post.postId] ? '▲' : '▼' }}
        </button>

        <div v-if="openComments[post.postId]">
          <div v-if="loadingComments[post.postId]" class="loading-sm">載入留言...</div>
          <div v-for="c in comments[post.postId]" :key="c.commentId" class="comment">
            <strong>{{ c.userName }}</strong>
            <span class="time">{{ formatDate(c.createdAt) }}</span>
            <p>{{ c.content }}</p>
          </div>

          <!-- 新增留言 -->
          <div class="add-comment">
            <input
              v-model="commentDraft[post.postId]"
              placeholder="留下你的留言..."
              @keyup.enter="submitComment(post.postId)"
            />
            <button @click="submitComment(post.postId)">送出</button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!loading && posts.length === 0" class="empty">還沒有任何發文，成為第一個吧！</div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getAllPosts, createPost, updatePost, deletePost, getComments, addComment } from '../api/api'

const posts         = ref([])
const loading       = ref(false)
const posting       = ref(false)
const newContent    = ref('')
const postError     = ref('')
const editingId     = ref(null)
const editContent   = ref('')
const openComments  = reactive({})
const comments      = reactive({})
const commentDraft  = reactive({})
const loadingComments = reactive({})
const currentUserId = sessionStorage.getItem('userId')

onMounted(fetchPosts)

async function fetchPosts() {
  loading.value = true
  try {
    const res = await getAllPosts()
    if (res.data.code === 200) posts.value = res.data.data || []
  } finally {
    loading.value = false
  }
}

async function submitPost() {
  postError.value = ''
  posting.value = true
  try {
    const res = await createPost({ content: newContent.value })
    if (res.data.code === 200) {
      newContent.value = ''
      await fetchPosts()
    } else {
      postError.value = res.data.message
    }
  } catch (e) {
    postError.value = e.response?.data?.message || '發佈失敗'
  } finally {
    posting.value = false
  }
}

function startEdit(post) {
  editingId.value  = post.postId
  editContent.value = post.content
}

async function submitEdit(postId) {
  try {
    const res = await updatePost(postId, { content: editContent.value })
    if (res.data.code === 200) {
      editingId.value = null
      await fetchPosts()
    }
  } catch (e) {
    alert(e.response?.data?.message || '編輯失敗')
  }
}

async function removePost(postId) {
  if (!confirm('確定要刪除這篇發文？留言也會一併刪除。')) return
  try {
    const res = await deletePost(postId)
    if (res.data.code === 200) await fetchPosts()
  } catch (e) {
    alert(e.response?.data?.message || '刪除失敗')
  }
}

async function toggleComments(postId) {
  openComments[postId] = !openComments[postId]
  if (openComments[postId] && !comments[postId]) {
    loadingComments[postId] = true
    try {
      const res = await getComments(postId)
      comments[postId] = res.data.code === 200 ? res.data.data : []
    } finally {
      loadingComments[postId] = false
    }
  }
}

async function submitComment(postId) {
  const content = commentDraft[postId]?.trim()
  if (!content) return
  try {
    const res = await addComment(postId, { content })
    if (res.data.code === 200) {
      commentDraft[postId] = ''
      const res2 = await getComments(postId)
      comments[postId] = res2.data.data || []
      // 更新 commentCount
      const post = posts.value.find(p => p.postId === postId)
      if (post) post.commentCount++
    }
  } catch (e) {
    alert(e.response?.data?.message || '留言失敗')
  }
}

function formatDate(dt) {
  if (!dt) return ''
  return new Date(dt).toLocaleString('zh-TW')
}
</script>

<style scoped>
.home { max-width: 680px; margin: 24px auto; padding: 0 16px; }
.card {
  background: white; border-radius: 8px; padding: 20px;
  margin-bottom: 16px; box-shadow: 0 1px 4px rgba(0,0,0,0.1);
}
.post-form textarea {
  width: 100%; border: 1px solid #ddd; border-radius: 6px;
  padding: 10px; font-size: 0.95rem; resize: vertical;
}
.form-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.char-count { font-size: 0.8rem; color: #888; }
.form-footer button {
  padding: 8px 20px; background: #1877f2; color: white;
  border: none; border-radius: 6px; cursor: pointer;
}
.form-footer button:hover:not(:disabled) { background: #1565c0; }
.form-footer button:disabled { opacity: 0.5; cursor: not-allowed; }
.post-header { display: flex; justify-content: space-between; margin-bottom: 8px; }
.time { font-size: 0.8rem; color: #888; }
.post-content { line-height: 1.6; margin-bottom: 12px; }
.post-actions { display: flex; gap: 8px; margin-bottom: 12px; align-items: flex-start; flex-wrap: wrap; }
.post-actions textarea { width: 100%; border: 1px solid #ddd; border-radius: 4px; padding: 6px; }
.btn-sm {
  padding: 4px 12px; border: 1px solid #ddd; background: white;
  border-radius: 4px; cursor: pointer; font-size: 0.85rem;
}
.btn-sm:hover { background: #f5f5f5; }
.btn-primary { background: #1877f2; color: white; border-color: #1877f2; }
.btn-primary:hover { background: #1565c0; }
.btn-danger  { color: #e53935; border-color: #e53935; }
.btn-danger:hover { background: #fdecea; }
.comment-section { border-top: 1px solid #f0f0f0; padding-top: 12px; }
.toggle-btn {
  background: none; border: none; cursor: pointer;
  color: #555; font-size: 0.9rem; padding: 4px 0;
}
.toggle-btn:hover { color: #1877f2; }
.comment { padding: 8px 0; border-bottom: 1px solid #f5f5f5; }
.comment strong { margin-right: 8px; }
.comment p { margin-top: 4px; color: #444; }
.add-comment { display: flex; gap: 8px; margin-top: 12px; }
.add-comment input {
  flex: 1; border: 1px solid #ddd; border-radius: 6px; padding: 8px;
}
.add-comment button {
  padding: 8px 16px; background: #1877f2; color: white;
  border: none; border-radius: 6px; cursor: pointer;
}
.add-comment button:hover { background: #1565c0; }
.loading, .loading-sm { color: #888; text-align: center; padding: 12px; }
.empty { text-align: center; color: #888; padding: 40px; }
.err { color: #e53935; font-size: 0.85rem; margin-top: 4px; }
</style>
