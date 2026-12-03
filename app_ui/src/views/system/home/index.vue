<!--
<script setup>
import request from '@/utils/request'

import Cache from '@/views/monitor/cache/index.vue'
import * as echarts from 'echarts';
import {onBeforeMount, onBeforeUnmount, onMounted, reactive, ref, watch} from 'vue'
import pinia from "@/stores/store";
import useSystemStore from "@/stores/system";
import {Refresh, Search} from "@element-plus/icons-vue";


// 当前时间
const currentTime = ref('')
const systemStore = useSystemStore(pinia)
const currentDay = ref('7')
//公告数组
const notices = ref([])
const app_name = import.meta.env.VITE_LOGIN_NAME

onMounted(async () => {
  await monitorload()
  await load()
  await viewload()
  const now = new Date()
  currentTime.value = formatTime(now)

})
// 获取公告数据
const load = async () => {
  const res = await request.get('/notice')
  notices.value = res.data
}
let monitorChart = null
let viewChart = null

// 获取系统监控数据
const monitorload = async () => {
  const res = await request.get('/system/resource')

  var chartDom = document.getElementById('monitor');
  monitorChart = echarts.init(chartDom);
  var option;

  const gaugeData = [
    {
      value: res.data.diskUsage,
      name: '磁盘',
      title: {
        offsetCenter: ['-40%', '80%']
      },
      detail: {
        offsetCenter: ['-40%', '95%']
      }
    },
    {
      value: res.data.memUsage,
      name: '内存',
      title: {
        offsetCenter: ['0%', '80%']
      },
      detail: {
        offsetCenter: ['0%', '95%']
      }
    },
    {
      value: res.data.cpuUsage,
      name: 'CPU',
      title: {
        offsetCenter: ['40%', '80%']
      },
      detail: {
        offsetCenter: ['40%', '95%']
      }
    }
  ];
  option = {
    series: [
      {
        type: 'gauge',
        anchor: {
          show: true,
          showAbove: true,
          size: 18,
          itemStyle: {
            color: '#FAC858'
          }
        },
        pointer: {
          icon: 'path://M2.9,0.7L2.9,0.7c1.4,0,2.6,1.2,2.6,2.6v115c0,1.4-1.2,2.6-2.6,2.6l0,0c-1.4,0-2.6-1.2-2.6-2.6V3.3C0.3,1.9,1.4,0.7,2.9,0.7z',
          width: 5,
          length: '80%',
          offsetCenter: [0, '8%']
        },
        progress: {
          show: true,
          overlap: true,
          roundCap: true
        },
        axisLine: {
          roundCap: true
        },
        data: gaugeData,
        title: {
          fontSize: 10
        },
        detail: {
          width: 10,
          height: 10,
          fontSize: 10,
          color: '#fff',
          backgroundColor: 'inherit',
          borderRadius: 3,
          formatter: '{value}%'
        }
      }
    ]
  };


  option && monitorChart.setOption(option);
}
// 获取访问数据请去
const viewload = async () => {

  const res = await request.get(`/log/echarts/${currentDay.value}`)

  var chartDom = document.getElementById('view');
  viewChart = echarts.init(chartDom);
  var option;


  option = {
    xAxis: {
      type: 'category',
      data: res.data.dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: res.data.counts,
        type: 'line',
        smooth: true
      }
    ]
  };

  option && viewChart.setOption(option);
}
watch(() => systemStore.windowWidth,
    (newValue, oldValue)=>{
      monitorChart.resize()
      viewChart.resize()
    }

)

// 格式化日期函数
const formatTime = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekDay = weekDays[date.getDay()]

  return `${year}年${month}月${day}日, ${weekDay} `
}
//重置方法
const handleReset = async () => {
  currentDay.value = 7
  await viewload()
}

</script>

<template>
  <el-row class="home" :gutter="5">
    &lt;!&ndash;    欢迎格栅&ndash;&gt;
    <el-col>
      <el-card
          class="home-card-welcome"
      >
        <el-row>
          <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12">
            <div class="home-card-welcome__left">
              <el-image :src="systemStore.userInfo.avatar"></el-image>
              <div>
                <div>
                  <el-text size="large" class="home-card-welcome__left-hello">Hello~{{
                      systemStore.userInfo.nickname
                    }},
                  </el-text>
                  <el-text size="large" class="home-card-welcome__left-system">欢迎使用 {{
                      app_name
                    }}
                  </el-text>
                </div>
                <div>
                  <el-text size="small" class="home-card-welcome__left-hello-now">现在是 {{ currentTime }}</el-text>
                </div>
              </div>
            </div>

          </el-col>
          <el-col :xs="0" :sm="0" :md="0" :lg="12" :xl="12"

          >
            <div
                class="home-card-welcome__right"
            >
              <el-form :inline="true"

              >
                <el-form-item>
                  <el-radio-group
                      v-model="currentDay"
                  >
                    <el-radio-button value="7" label="7">近7天</el-radio-button>
                    <el-radio-button value="15" label="15">近15天</el-radio-button>
                    <el-radio-button value="30" label="30">近30天</el-radio-button>
                  </el-radio-group>
                </el-form-item>
                <el-form-item>

                  <el-button type="primary" :icon="Search" @click="viewload">查询</el-button>
                  <el-button type="warning" :icon="Refresh" @click="handleReset">重置</el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </el-col>
    &lt;!&ndash;    性能监控格栅&ndash;&gt;
    <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12">
      <el-card class="home-card-info">
        <template #header>
          <div class="card-header">
            <el-text>性能监控</el-text>
          </div>
        </template>
        <div id="monitor"
             style="width: 100%;height: calc(60vh - 90px );"
        >
        </div>
      </el-card>
    </el-col>
    &lt;!&ndash;    访问记录格栅&ndash;&gt;
    <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12">
      <el-card class="home-card-analysis">
        <template #header>
          <div class="card-header">
            <el-text>访问数据</el-text>
          </div>
        </template>
        <div id="view"
             style="width: 100%;height: calc(60vh - 90px );"
        >
        </div>
      </el-card>
    </el-col>
    &lt;!&ndash;    系统公告格栅&ndash;&gt;
    <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12"
    >
      <el-card>
        <template #header>
          <div class="card-header">
            <el-text>系统公告</el-text>
          </div>
        </template>
        <el-timeline>
          <el-timeline-item
              v-for="(item,index) in notices"
              :key="index.toString()"
              :timestamp="item.createTime" placement="top">
            <el-card>
              <h4>{{ item.name }}</h4>
              <p>{{ item.content }}</p>
            </el-card>
          </el-timeline-item>

        </el-timeline>
      </el-card>
    </el-col>
    &lt;!&ndash;    系统参数格栅&ndash;&gt;
    <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12">
      <el-card>
        <template #header>
          <div class="card-header">
            <el-text>系统参数</el-text>
          </div>

        </template>
        <Cache></Cache>
      </el-card>
    </el-col>
  </el-row>


</template>

<style scoped lang="scss">
.home {
  .home-card-welcome {

    margin-bottom: 10px;
    border-radius: 8px;

    .home-card-welcome__left {
      display: flex;
      align-items: center;
      gap: 16px;
      height: 50px;

      .el-image {
        width: 30px;
        height: 30px;
        border-radius: 50%;
      }


      .home-card-welcome__left-hello {
        font-weight: bold;
        cursor: pointer;
      }

      .home-card-welcome__left-system {
        color: #409EFF;
        cursor: pointer;
        margin-left: 8px;

      }

      .home-card-welcome__left-hello-now {
        color: #666
      }
    }

    .home-card-welcome__right {
      height: 50px;
      display: flex;
      justify-content: end;
      align-items: center;

      .el-form&#45;&#45;inline .el-form-item {
        margin-right: 10px;
      }
    }
  }

  .home-card-info,
  .home-card-analysis {
    height: 60vh;
    margin-bottom: 10px;
  }
}
</style>
-->
<script setup>
import request from '@/utils/request'
import { onMounted, onActivated, ref, watch, computed } from 'vue'
import pinia from '@/stores/store'
import useSystemStore from '@/stores/system'
import { useRoute, useRouter } from 'vue-router'
import {Clock, Message, Grid, Memo, Collection, Tickets, Filter, Reading, DataLine} from '@element-plus/icons-vue'

// 当前时间
const currentTime = ref('')
const systemStore = useSystemStore(pinia)

// 公告相关数据
const notices = ref([])
const app_name = import.meta.env.VITE_LOGIN_NAME

// 分页相关数据
const pageSize = ref(10) // 每页显示条数，默认10条
const currentPage = ref(1) // 当前页码
const totalNotices = ref(0) // 公告总数

// 分页选项
const pageSizeOptions = [
  { label: '10条/页', value: 10 },
  { label: '20条/页', value: 20 },
  { label: '50条/页', value: 50 }
]

// 路由对象
const route = useRoute()
const router = useRouter()

/** ---------------------------
 *   页面初始化
 * ----------------------------*/
onMounted(async () => {
  await load()
  updateCurrentTime()
  // 每分钟更新时间
  setInterval(updateCurrentTime, 60000)
})

/** 更新当前时间 */
const updateCurrentTime = () => {
  const now = new Date()
  currentTime.value = formatTime(now)
}

/** 如果有 keep-alive，切回页面时刷新 */
onActivated(() => {
  load()
})

/** 无论是否 keep-alive，只要路径切回首页就刷新 */
watch(
    () => route.fullPath,
    () => {
      if (route.path === '/home') {
        load()
      }
    }
)

/** ---------------------------
 *   获取公告
 * ----------------------------*/
const load = async () => {
  try {
    // 这里假设后端支持分页参数，您需要根据实际API调整
    const res = await request.get('/notice', {
      params: {
        page: currentPage.value,
        pageSize: pageSize.value
      }
    })

    // 假设返回的数据结构：{ data: [], total: 100 }
    notices.value = res.data || []
    totalNotices.value = res.total || notices.value.length

    // 如果后端不支持分页，前端手动分页
    if (!res.total) {
      totalNotices.value = notices.value.length
      // 前端手动分页（如果后端不支持）
      const startIndex = (currentPage.value - 1) * pageSize.value
      const endIndex = startIndex + pageSize.value
      notices.value = res.data.slice(startIndex, endIndex)
    }
  } catch (error) {
    console.error('加载公告失败:', error)
    notices.value = []
    totalNotices.value = 0
  }
}

/** ---------------------------
 *   分页相关方法
 * ----------------------------*/
// 处理页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
  load()
}

// 处理每页条数变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1 // 切换每页条数时回到第一页
  load()
}

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(totalNotices.value / pageSize.value)
})

// 计算当前显示的公告（前端分页时使用）
const displayedNotices = computed(() => {
  // 如果后端已经做了分页，直接返回
  if (notices.value.length <= pageSize.value) {
    return notices.value
  }

  // 前端分页逻辑
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return notices.value.slice(startIndex, endIndex)
})

/** ---------------------------
 *   工具函数
 * ----------------------------*/
// 格式化日期时间（仅日期）
const formatTime = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekDay = weekDays[date.getDay()]
  return `${year}年${month}月${day}日 ${weekDay}`
}

// 格式化时间（用于公告时间显示）
const formatNoticeTime = (dateString) => {
  if (!dateString) return ''

  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')  // 月份需要+1
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/** ---------------------------
 *   查看公告详情（跳转到公告详情页）
 * ----------------------------*/
const viewNoticeDetail = (notice) => {
  // 跳转到公告详情页
  router.push({
    path: '/notice/detail',
    query: {
      id: notice.id
    }
  })
}
</script>

<template>
  <el-row class="home" :gutter="16">
    <!-- 欢迎卡片 -->
    <el-col :span="24">
      <el-card class="home-card-welcome" shadow="hover">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="24" :lg="12" :xl="12">
            <div class="home-card-welcome__left">
              <el-avatar :size="60" :src="systemStore.userInfo.avatar" />
              <div class="welcome-info">
                <div class="welcome-header">
                  <h2 class="welcome-title">您好，{{ systemStore.userInfo.nickname }}</h2>
<!--                  <el-tag size="large">欢迎使用 {{ app_name }}</el-tag>-->
                  <el-text size="large" class="home-card-welcome__left-system">欢迎使用 {{
                      app_name
                    }}
                  </el-text>
                </div>
                <div class="welcome-time">
                  <el-icon><Clock /></el-icon>
                  <span class="time-text">现在是{{ currentTime }}</span>
                </div>
              </div>
            </div>
          </el-col>
          <!-- 移除了快捷统计 -->

        </el-row>
      </el-card>
    </el-col>


    <!-- 系统公告 -->
    <el-col :xs="24" :sm="24" :md="24" :lg="16" :xl="16">
      <el-card class="notice-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <div class="header-left">
              <el-icon class="header-icon"><Message /></el-icon>
              <span class="header-title">系统公告</span>
            </div>
          </div>
        </template>

        <div class="notice-list">
          <div v-if="notices.length === 0" class="empty-notice">
            <el-empty description="暂无公告" />
          </div>

          <div v-else>
            <!-- 普通公告 -->
            <div class="normal-section">
              <div class="notice-items">
                <div
                    v-for="notice in displayedNotices"
                    :key="notice.id"
                    class="notice-item"
                    @click="viewNoticeDetail(notice)"
                >
                  <div class="notice-item-header">
                    <div class="notice-title-wrapper">
                      <span class="notice-title">{{ notice.name }}</span>
                    </div>
                    <div class="notice-time-small">{{ formatNoticeTime(notice.createTime) }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页组件和总条数 -->
        <div v-if="totalNotices > 0" class="pagination-container">
          <div class="pagination-controls">
            <div class="total-count">
              共 {{ totalNotices }} 条公告
            </div>
            <div class="pagination-wrapper">
              <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :page-sizes="[10, 20, 50]"
                  :small="false"
                  :background="true"
                  :pager-count="5"
                  :layout="totalPages > 10 ? 'sizes, prev, pager, next' : 'sizes, prev, pager, next'"
                  :total="totalNotices"
                  :hide-on-single-page="true"
                  @current-change="handleCurrentChange"
                  @size-change="handleSizeChange"
              />
            </div>
          </div>
        </div>
      </el-card>
    </el-col>

    <!-- 快捷功能 -->
    <!-- 快捷功能 -->
    <el-col :xs="24" :sm="24" :md="24" :lg="8" :xl="8">
      <el-card class="quick-actions-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Grid /></el-icon>
            <span>快捷功能</span>
          </div>
        </template>

        <div class="quick-actions-grid">
          <div class="action-item teaching" @click="router.push('/feedback')">
            <el-icon class="action-icon"><Memo /></el-icon>
            <span class="action-text">教学系统反馈记录</span>
          </div>
          <div class="action-item teaching" @click="router.push('/jxsummary')">
            <el-icon class="action-icon"><Collection /></el-icon>
            <span class="action-text">教学工作量汇总</span>
          </div>
          <div class="action-item research" @click="router.push('/detailjy')">
            <el-icon class="action-icon"><Tickets /></el-icon>
            <span class="action-text">科研绩点划拨记录</span>
          </div>
          <div class="action-item research" @click="router.push('/jysummary')">
            <el-icon class="action-icon"><Filter /></el-icon>
            <span class="action-text">科研工作量汇总</span>
          </div>
          <div class="action-item edu-research" @click="router.push('/detailjy')">
            <el-icon class="action-icon"><Reading /></el-icon>
            <span class="action-text">教研绩点划拨记录</span>
          </div>
          <div class="action-item edu-research" @click="router.push('/jysummary')">
            <el-icon class="action-icon"><DataLine /></el-icon>
            <span class="action-text">教研工作量汇总</span>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped lang="scss">
/* 整体布局 */
.home {
  padding: 18px;
  background: linear-gradient(135deg, #f3f7ff 0%, #ffffff 80%);

  /* 全局卡片效果 */
  :deep(.el-card) {
    border-radius: 14px !important;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.06);
    transition: all 0.25s ease;
  }

  :deep(.el-card:hover) {
    transform: translateY(-2px);
    box-shadow: 0 10px 26px rgba(0, 0, 0, 0.1);
  }

  /* -------------------------
      欢迎卡片
  --------------------------*/
  .home-card-welcome {
    background: linear-gradient(125deg, #ffffff 0%, #f4f8ff 100%);
    border-left: 6px solid #409eff;
    margin-bottom: 36px;

    .home-card-welcome__left {
      display: flex;
      align-items: center;
      gap: 20px;

      .welcome-info {
        flex: 1;

        .welcome-header {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 8px;

          .welcome-title {
            margin: 0;
            font-size: 26px;
            font-weight: 700;
            color: #2b2f38;
            animation: fadeIn 0.6s ease both;
          }
          .home-card-welcome__left-system {
            color: #409EFF;
            cursor: pointer;
            margin-left: 8px;

          }
        }

        .welcome-time {
          display: flex;
          align-items: center;
          gap: 8px;
          color: #5b6470;

          .time-text {
            font-size: 15px;
          }
        }
      }
    }
  }

  /* -------------------------
      公告卡片
  --------------------------*/
  .notice-card {
    margin-bottom: 20px;
    position: relative;
    min-height: 400px;
    display: flex;
    flex-direction: column;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-left {
        display: flex;
        align-items: center;
        gap: 10px;

        .header-icon {
          font-size: 22px;
          color: #409eff;
        }

        .header-title {
          font-size: 20px;
          font-weight: 700;
          letter-spacing: 0.5px;
        }
      }
    }

    /* 公告列表 */
    .notice-list {
      flex: 1;
      min-height: 200px;

      .normal-section {
        .notice-items {
          .notice-item {
            padding: 14px 18px;
            margin-bottom: 10px;
            border-radius: 10px;
            background: #ffffff;
            cursor: pointer;
            transition: all 0.28s ease;
            border: 1px solid #f0f0f0;

            &:hover {
              background: #f6f9ff;
              transform: translateX(4px);
              border-color: #409eff;
              box-shadow: 0 4px 12px rgba(64, 158, 255, 0.12);
            }

            .notice-item-header {
              display: flex;
              justify-content: space-between;
              align-items: center;

              .notice-title-wrapper {
                display: flex;
                align-items: center;
                flex: 1;
                overflow: hidden;

                .notice-title {
                  font-weight: 600;
                  font-size: 15px;
                  color: #2c3e50;
                  overflow: hidden;
                  text-overflow: ellipsis;
                  white-space: nowrap;
                  cursor: pointer;

                  &:hover {
                    color: #409eff;
                  }
                }
              }

              .notice-time-small {
                font-size: 12px;
                color: #909399;
                white-space: nowrap;
                margin-left: 15px;
                flex-shrink: 0;
              }
            }
          }
        }
      }
    }

    /* 分页组件和总条数 */
    .pagination-container {
      margin-top: auto;
      padding-top: 20px;
      border-top: 1px solid #f0f0f0;

      .pagination-controls {
        display: flex;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
        gap: 10px;

        .total-count {
          font-size: 13px;
          color: #606266;
          padding: 6px 12px;
          background: #f5f7fa;
          border-radius: 8px;
          border: 1px solid #ebeef5;
          flex-shrink: 0;
        }

        .pagination-wrapper {
          flex: 1;
          min-width: 0; /* 关键：防止分页组件被挤压 */
          display: flex;
          justify-content: flex-end;
          overflow: visible; /* 确保分页数字可见 */

          /* 修复分页显示问题 */
          :deep(.el-pagination) {
            font-size: 13px;
            flex-wrap: nowrap;
            overflow: visible;

            .el-pagination__sizes {
              flex-shrink: 0;
              margin-right: 10px;

              .el-input {
                width: 110px;

                .el-input__inner {
                  border-radius: 6px;
                  height: 32px;
                  line-height: 32px;
                }
              }
            }

            .btn-prev,
            .btn-next {
              flex-shrink: 0;
              border-radius: 6px;
              border: 1px solid #dcdfe6;
              background: white;
              width: 32px;
              height: 32px;

              &:hover {
                color: #409eff;
                border-color: #409eff;
              }

              &.is-disabled {
                opacity: 0.5;
                cursor: not-allowed;
              }
            }

            .el-pager {
              display: flex;
              flex-wrap: nowrap;
              overflow: visible;

              .number {
                flex-shrink: 0;
                border-radius: 6px;
                border: 1px solid #dcdfe6;
                background: white;
                width: 32px;
                height: 32px;
                margin: 0 2px;
                font-weight: normal;

                &:hover {
                  color: #409eff;
                  border-color: #409eff;
                }

                &.active {
                  background: #409eff;
                  border-color: #409eff;
                  color: white;
                  font-weight: 600;

                  &:hover {
                    color: white;
                  }
                }

                /* 确保所有数字都显示 */
                &.more {
                  &:hover {
                    color: #409eff;
                  }

                  &::before {
                    line-height: 30px;
                  }
                }
              }
            }

            /* 确保当前页数字一定显示 */
            .el-pager .number.active {
              display: inline-flex !important;
              align-items: center;
              justify-content: center;
            }
          }
        }
      }
    }
  }

  /* -------------------------
      快捷功能卡片
  --------------------------*/
  .quick-actions-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 18px;
      font-weight: 700;
    }
  }
}

/* 空状态 */
.empty-notice {
  padding: 40px 0;
}

/* 动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 手机端优化 */
@media (max-width: 768px) {
  .home {
    padding: 12px;

    .notice-card {
      min-height: 300px;

      .notice-item {
        padding: 12px 16px !important;

        .notice-item-header {
          flex-direction: column;
          align-items: flex-start !important;
          gap: 8px;

          .notice-title-wrapper {
            width: 100%;

            .notice-title {
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }
          }

          .notice-time-small {
            margin-left: 0 !important;
            align-self: flex-end;
            font-size: 11px !important;
          }
        }
      }

      .pagination-container {
        .pagination-controls {
          flex-direction: column;
          align-items: stretch;

          .total-count {
            width: 100%;
            text-align: center;
            margin-bottom: 10px;
            order: 2;
            margin-top: 10px;
          }

          .pagination-wrapper {
            justify-content: center;
            order: 1;
            min-width: 100%;
            overflow-x: auto;

            :deep(.el-pagination) {
              flex-wrap: wrap;
              justify-content: center;

              .el-pager {
                .number {
                  min-width: 28px;
                  height: 28px;
                  line-height: 26px;
                  font-size: 12px;
                  margin: 0 1px;
                }
              }

              .btn-prev,
              .btn-next {
                width: 28px;
                height: 28px;
              }

              .el-pagination__sizes {
                margin-right: 0;
                margin-bottom: 10px;
                width: 100%;
                text-align: center;

                .el-input {
                  width: 100%;
                  max-width: 120px;
                  margin: 0 auto;

                  .el-input__inner {
                    height: 28px;
                    line-height: 26px;
                    font-size: 12px;
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

/* 针对小屏幕的额外优化 */
@media (max-width: 480px) {
  .home {
    .notice-card {
      .pagination-container {
        .pagination-wrapper {
          :deep(.el-pagination) {
            .el-pager {
              .number {
                min-width: 26px;
                height: 26px;
                line-height: 24px;
                font-size: 11px;
                margin: 0 1px;
              }
            }

            .btn-prev,
            .btn-next {
              width: 26px;
              height: 26px;
              min-width: 26px;
            }
          }
        }
      }
    }
  }
}
:deep(.el-pagination .el-pager .number) {
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  opacity: 1 !important;
  visibility: visible !important;
  flex-shrink: 0 !important;
  min-width: 32px !important;
  height: 32px !important;
  margin: 0 2px !important;
  font-weight: normal !important;
  background: white !important;
  border: 1px solid #dcdfe6 !important;
  color: #606266 !important;
  cursor: pointer !important;

  &:hover {
    color: #409eff !important;
    border-color: #409eff !important;
  }

  &.active {
    background: #409eff !important;
    color: white !important;
    border-color: #409eff !important;
    font-weight: 600 !important;
  }
}
.quick-actions-grid {
  display: grid;
  grid-template-columns: 1fr 1fr; /* 两列布局 */
  gap: 14px; /* 图标间距 */
  padding: 10px 0;

  .action-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 14px 12px;
    border-radius: 10px;
    background: #ffffff;
    border: 1px solid #f0f0f0;
    cursor: pointer;
    transition: all 0.25s ease;

    &:hover {
      background: #f6f9ff;
      transform: translateY(-2px);
      border-color: #409eff;
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.12);
    }

    .action-icon {
      font-size: 22px;
      color: #409eff;
    }

    .action-text {
      font-size: 15px;
      font-weight: 600;
      color: #2c3e50;
    }
  }
  .action-item.teaching .action-icon {
    color: #67c23a; /* 绿色 */
  }
  .action-item.research .action-icon {
    color: #f56c6c; /* 红色 */
  }
  .action-item.edu-research .action-icon {
    color: #e6a23c; /* 橙色 */
  }

}
</style>