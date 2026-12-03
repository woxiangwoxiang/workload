<template>
  <div class="notice-detail-container">
    <!-- 返回按钮 -->
    <div class="back-btn" @click="goBack">
      <el-icon><ArrowLeft /></el-icon>
      <span>返回</span>
    </div>

    <el-card v-loading="loading" class="detail-card" shadow="hover">
      <!-- 公告标题 - 居中显示 -->
      <div class="notice-header">
        <h1 class="notice-title">{{ noticeDetail.name }}</h1>
        <!-- 时间放在左侧 -->
        <div class="notice-time">
          <el-icon><Clock /></el-icon>
          <span>发布时间：{{ formatFullTime(noticeDetail.createTime) }}</span>
          <span>发布人：{{ noticeDetail.reportname }}</span>
        </div>
      </div>

      <!-- 公告内容 -->
      <div class="notice-content">
        <div class="content-text">{{ noticeDetail.content }}</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request.js'
import { ArrowLeft, Clock } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

// 公告详情数据
const noticeDetail = ref({
  id: '',
  name: '',
  content: '',
  createTime: '',
  reportname: '',
})

// 加载状态
const loading = ref(false)

// 从路由参数获取公告ID
const noticeId = computed(() => route.query.id)

// 页面初始化
onMounted(async () => {
  if (noticeId.value) {
    await loadNoticeDetail()
  } else {
    ElMessage.warning('未找到公告信息')
    router.push('/home')
  }
})

// 加载公告详情
const loadNoticeDetail = async () => {
  loading.value = true
  try {
    const res = await request.get(`/notice/${noticeId.value}`)
    if (res.data) {
      noticeDetail.value = res.data
    } else {
      ElMessage.error('获取公告详情失败')
      goBack()
    }
  } catch (error) {
    console.error('加载公告详情失败:', error)
    ElMessage.error('加载公告详情失败')
    goBack()
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.back()
}

// 格式化完整时间
const formatFullTime = (dateString) => {
  if (!dateString) return ''

  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  return `${year}年${month}月${day}日 ${hours}:${minutes}`
}
</script>

<style scoped lang="scss">
.notice-detail-container {
  padding: 20px;
  min-height: calc(100vh - 50px); // 减去顶部标签栏高度

  // 返回按钮样式
  .back-btn {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 20px;
    padding: 8px 16px;
    background: white;
    border-radius: 8px;
    border: 1px solid #e4e7ed;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background: #f6f9ff;
      border-color: #409eff;
      color: #409eff;

      .el-icon {
        color: #409eff;
      }
    }

    .el-icon {
      font-size: 18px;
      color: #606266;
    }

    span {
      font-size: 14px;
      font-weight: 500;
      color: #606266;
    }
  }

  .detail-card {
    border-radius: 12px;
    border: 1px solid #e4e7ed;
    min-height: 400px;

    .notice-header {
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 1px solid #f0f0f0;

      .notice-title {
        margin: 0 0 15px 0;
        font-size: 26px;
        font-weight: 700;
        color: #1f2d3d;
        line-height: 1.4;
        text-align: center; // 标题居中
      }

      .notice-time {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        color: #909399; /* 浅色小字 */

        .el-icon {
          font-size: 16px;
        }

        span {
          opacity: 0.8;
        }
      }
    }

    .notice-content {
      margin-bottom: 30px;

      .content-text {
        line-height: 1.8;
        font-size: 16px;
        color: #303133;
        white-space: pre-wrap;
        word-wrap: break-word;

        // 保留换行格式
        white-space: pre-line;

        // 段落间距
        p {
          margin-bottom: 1.2em;

          &:last-child {
            margin-bottom: 0;
          }
        }

        // 列表样式
        ul, ol {
          padding-left: 2em;
          margin-bottom: 1.2em;
        }

        li {
          margin-bottom: 0.5em;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .notice-detail-container {
    padding: 12px;

    .back-btn {
      padding: 6px 12px;
      margin-bottom: 15px;

      .el-icon {
        font-size: 16px;
      }

      span {
        font-size: 13px;
      }
    }

    .detail-card {
      .notice-header {
        .notice-title {
          font-size: 22px;
        }

        .notice-time {
          font-size: 13px;

          .el-icon {
            font-size: 14px;
          }
        }
      }

      .notice-content {
        .content-text {
          font-size: 15px;
        }
      }
    }
  }
}

// 暗色模式适配
@media (prefers-color-scheme: dark) {
  .notice-detail-container {
    .back-btn {
      background: #2c2c2c;
      border-color: #404040;
      color: #e0e0e0;

      &:hover {
        background: #3c3c3c;
        border-color: #409eff;
        color: #409eff;
      }
    }

    .detail-card {
      background: #2c2c2c;
      border-color: #404040;

      .notice-header {
        border-bottom-color: #404040;

        .notice-title {
          color: #e0e0e0;
        }

        .notice-time {
          color: #a0a0a0;
        }
      }

      .notice-content {
        .content-text {
          color: #d0d0d0;
        }
      }
    }
  }
}
</style>