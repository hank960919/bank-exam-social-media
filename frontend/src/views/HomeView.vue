<template>
  <div class="home">

    <!-- 新增發文 -->
    <div class="post-form card">
      <div class="form-top">
        <div class="avatar">{{ currentUserName?.charAt(0)?.toUpperCase() || '?' }}</div>
        <textarea v-model="newContent" placeholder="分享你的想法..." rows="3"></textarea>
      </div>
      <div class="form-footer">
        <span :class="['char-count', newContent.length > 450 ? 'warn' : '']">
          {{ newContent.length }} / 500
        </span>
        <button @click="submitPost" :disabled="!newContent.trim() || posting">
          {{ posting ? '發佈中...' : '✦ 發佈' }}
        </button>
      </div>
      <p class="err" v-if="postError">{{ postError }}</p>
    </div>

    <!-- 載入中 -->
    <div v-if="loading" class="loading">載入中...</div>

    <!-- 發文列表 -->
    <div v-for="post in posts" :key="post.postId" class="card post">
      <div class="post-header">
        <div class="avatar avatar-sm">{{ post.userName?.charAt(0)?.toUpperCase() }}</div>
        <div class="post-meta">
          <strong>{{ post.userName }}</strong>
          <span class="time">{{ formatDate(post.createdAt) }}</span>
        </div>
        <div class="post-actions-top" v-if="post.userId == currentUserId">
          <template v-if="editingId === post.postId">
            <button class="btn-sm btn-primary" @click="submitEdit(post.postId)">儲存</button>
            <button class="btn-sm" @click="editingId = null">取消</button>
          </template>
          <template v-else>
            <button class="btn-sm" @click="startEdit(post)">編輯</button>
            <button class="btn-sm btn-danger" @click="removePost(post.postId)">刪除</button>
          </template>
        </div>
      </div>

      <div v-if="editingId === post.postId" class="edit-area">
        <textarea v-model="editContent" rows="3"></textarea>
      </div>
      <p v-else class="post-content">{{ post.content }}</p>

      <!-- 留言區 -->
      <div class="comment-section">
        <button class="toggle-btn" @click="toggleComments(post.postId)">
          💬 {{ post.commentCount }} 則留言
          <span class="arrow">{{ openComments[post.postId] ? '▲' : '▼' }}</span>
        </button>

        <div v-if="openComments[post.postId]" class="comment-body">
          <div v-if="loadingComments[post.postId]" class="loading-sm">載入留言...</div>
          <div v-for="c in comments[post.postId]" :key="c.commentId" class="comment">
            <div class="avatar avatar-xs">{{ c.userName?.charAt(0)?.toUpperCase() }}</div>
            <div class="comment-content">
              <div class="comment-header">
                <strong>{{ c.userName }}</strong>
                <span class="time">{{ formatDate(c.createdAt) }}</span>
              </div>
              <p>{{ c.content }}</p>
            </div>
          </div>

          <div class="add-comment">
            <div class="avatar avatar-xs">{{ currentUserName?.charAt(0)?.toUpperCase() || '?' }}</div>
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

    <div v-if="!loading && posts.length === 0" class="empty">
      <div class="empty-icon">📝</div>
      <p>還沒有任何發文，成為第一個吧！</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getAllPosts, createPost, updatePost, deletePost, getComments, addComment } from '../api/api'

const posts           = ref([])
const loading         = ref(false)
const posting         = ref(false)
const newContent      = ref('')
const postError       = ref('')
const editingId       = ref(null)
const editContent     = ref('')
const openComments    = reactive({})
const comments        = reactive({})
const commentDraft    = reactive({})
const loadingComments = reactive({})
const currentUserId   = localStorage.getItem('userId')
const currentUserName = localStorage.getItem('userName')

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
  editingId.value   = post.postId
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
.home { max-width: 680px; margin: 28px auto; padding: 0 16px; }

/* 頭像 */
.avatar {
  width: 44px; height: 44px; border-radius: 50%;
  background: linear-gradient(135deg, #1877f2, #42a5f5);
  color: white; font-weight: bold; font-size: 1.1rem;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.avatar-sm { width: 38px; height: 38px; font-size: 1rem; }
.avatar-xs { width: 30px; height: 30px; font-size: 0.8rem; }

/* 卡片 */
.card {
  background: white; border-radius: 12px; padding: 20px;
  margin-bottom: 16px; box-shadow: 0 1px 6px rgba(0,0,0,0.08);
  transition: box-shadow 0.2s;
}
.card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.12); }

/* 發文表單 */
.form-top { display: flex; gap: 12px; align-items: flex-start; }
.post-form textarea {
  flex: 1; border: 1px solid #e0e0e0; border-radius: 8px;
  padding: 10px 14px; font-size: 0.95rem; resize: vertical;
  transition: border-color 0.2s;
}
.post-form textarea:focus { outline: none; border-color: #1877f2; }
.form-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 10px; padding-left: 56px; }
.char-count { font-size: 0.8rem; color: #aaa; }
.char-count.warn { color: #e53935; }
.form-footer button {
  padding: 8px 22px; background: #1877f2; color: white;
  border: none; border-radius: 20px; cursor: pointer; font-size: 0.9rem; font-weight: 500;
  transition: background 0.2s;
}
.form-footer button:hover:not(:disabled) { background: #1565c0; }
.form-footer button:disabled { opacity: 0.45; cursor: not-allowed; }

/* 發文卡片 */
.post-header { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.post-meta { flex: 1; }
.post-meta strong { display: block; font-size: 0.95rem; }
.time { font-size: 0.78rem; color: #999; }
.post-content { line-height: 1.7; color: #222; margin-bottom: 14px; white-space: pre-wrap; }
.post-actions-top { display: flex; gap: 6px; }
.edit-area textarea {
  width: 100%; border: 1px solid #ddd; border-radius: 8px;
  padding: 8px 12px; font-size: 0.95rem; margin-bottom: 14px; resize: vertical;
}

/* 按鈕 */
.btn-sm {
  padding: 4px 14px; border: 1px solid #ddd; background: white;
  border-radius: 14px; cursor: pointer; font-size: 0.82rem; transition: all 0.15s;
}
.btn-sm:hover { background: #f5f5f5; }
.btn-primary { background: #1877f2; color: white; border-color: #1877f2; }
.btn-primary:hover { background: #1565c0; }
.btn-danger { color: #e53935; border-color: #e53935; }
.btn-danger:hover { background: #fdecea; }

/* 留言區 */
.comment-section { border-top: 1px solid #f0f0f0; padding-top: 12px; }
.toggle-btn {
  background: none; border: none; cursor: pointer;
  color: #65676b; font-size: 0.88rem; padding: 4px 0; display: flex; align-items: center; gap: 4px;
}
.toggle-btn:hover { color: #1877f2; }
.arrow { font-size: 0.7rem; }
.comment-body { margin-top: 12px; display: flex; flex-direction: column; gap: 10px; }
.comment { display: flex; gap: 10px; align-items: flex-start; }
.comment-content { flex: 1; background: #f7f8fa; border-radius: 10px; padding: 8px 12px; }
.comment-header { display: flex; align-items: baseline; gap: 8px; margin-bottom: 2px; }
.comment-header strong { font-size: 0.88rem; }
.comment-content p { font-size: 0.9rem; color: #333; line-height: 1.5; }

/* 新增留言 */
.add-comment { display: flex; gap: 8px; align-items: center; margin-top: 4px; }
.add-comment input {
  flex: 1; border: 1px solid #e0e0e0; border-radius: 20px;
  padding: 8px 14px; font-size: 0.9rem; transition: border-color 0.2s;
}
.add-comment input:focus { outline: none; border-color: #1877f2; }
.add-comment button {
  padding: 8px 16px; background: #1877f2; color: white;
  border: none; border-radius: 20px; cursor: pointer; font-size: 0.85rem; white-space: nowrap;
  transition: background 0.2s;
}
.add-comment button:hover { background: #1565c0; }

/* 狀態 */
.loading { color: #aaa; text-align: center; padding: 20px; }
.loading-sm { color: #aaa; font-size: 0.85rem; padding: 4px 0; }
.empty { text-align: center; padding: 60px 0; color: #bbb; }
.empty-icon { font-size: 2.5rem; margin-bottom: 12px; }
.empty p { font-size: 0.95rem; }
.err { color: #e53935; font-size: 0.85rem; margin-top: 6px; }
</style>
