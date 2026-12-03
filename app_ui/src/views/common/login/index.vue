<!--
<script setup>
import {onBeforeMount, reactive, ref} from 'vue'
import request from '@/utils/request'
import {ElMessage, ElMessageBox, ElNotification} from 'element-plus'
import useSystemStore from '@/stores/system'
import router from '@/router'


import {rsaEncrypt} from '@/utils/rsa'
import LoginCover from "../../../components/SystembackgroundCover.vue";
import SystembackgroundCover from "../../../components/SystembackgroundCover.vue";
import SystemBackGroundInfo from "@/components/SystemBackGroundInfo.vue";

const copyright = import.meta.env.VITE_COPYRIGHT_NAME
const $router = router
const systemStore = useSystemStore()
const formSize = ref('default')
const ruleFormRef = ref()
const captchaImg = ref()

const ruleForm = reactive({
  username: '',
  password: '',
  code: '',
  token: ''
})

// 校验规则
/*const rules = reactive({
  username: [
    {required: true, message: '请输入工号', trigger: 'blur'},
    {
      pattern: /^(?!\d+$)[A-Za-z\d]{5,10}$/,
      message: '工号必须是5到10位字母或字母数字组合',
      trigger: 'blur'
    }
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 5, max: 10, message: '密码在5到10位', trigger: 'blur'},
    {
      pattern: /^[A-Za-z0-9!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]{5,10}$/,
      message: '密码格式不正确',
      trigger: 'blur'
    }
  ],
  code: [
    {required: true, message: '请输入验证码', trigger: 'blur'},
    {
      pattern: /^\d{5}$/,
      message: '验证码必须是5位数字',
      trigger: 'blur'
    }
  ]
})*/
// 校验规则
const rules = reactive({
  username: [
    {required: true, message: '请输入工号', trigger: 'blur'},
    {min: 3, max: 10, message: '工号在3到10位', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 3, max: 10, message: '密码在3到10位', trigger: 'blur'}
  ],
  code: [
    {required: true, message: '请输入验证码', trigger: 'blur'},
    {min: 5, max: 5, message: '验证码为长度为5', trigger: 'blur'}
  ]
})
//登录方法
const submitForm = async (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid, fields) => {
    if (valid) {
      try {
        const encrypted = rsaEncrypt.encrypt(ruleForm.password)
        const submitData = {
          username: '',
          password: '',
          code: '',
          token: ''
        }
        Object.assign(submitData, ruleForm)
        submitData.password = encrypted
        const res = await request.post('/auth/login', submitData)
        systemStore.setToken(res.data.tokenValue)
        ElNotification({
          title: '登录成功',
          message: `${ruleForm.username} 欢迎您!`,
          type: 'success'
        })
        $router.replace('/')
      } catch (error) {
        await initRsa()
        await getCaptcha()
      }
    }
  })
}
//重置方法
const resetForm = (formEl) => {
  if (!formEl) return
  formEl.resetFields()
  getCaptcha()
}
//获取验证码
const getCaptcha = async () => {
  const res = await request.get('/auth/captcha')
  captchaImg.value = res.data.captchaImg
  ruleForm.token = res.data.token
  ruleForm.code = ''
}
// 初始化获取公钥
const initRsa = async () => {
  try {
    const res = await request.get('/auth/public-key')
    rsaEncrypt.init(res.data)
  } catch (error) {
    console.error('获取公钥失败:', error)
    throw error
  }
}
// 判断是否登录
const checkLogin = async () => {
  try {
    const res = await request.get(`/auth/islogin`)
    if (res.data) {
      ElMessageBox.confirm(
          '系统检测到当前您已经登录了，确认重新登录？',
          '重要提示',
          {
            confirmButtonText: '确认',
            cancelButtonText: '取消',
            type: 'warning',
          }
      )
          .then(async () => {
            await request.post(`/auth/logout`)
            await initRsa()
            await getCaptcha()
          })
          .catch(async () => {
            // ElMessage({
            //   type: 'info',
            //   message: '取消成功',
            // })
            $router.replace(`/`)
          })
    } else {
      await initRsa()
      await getCaptcha()
    }

  } catch (e) {
    console.log(e)

  }
}

onBeforeMount(() => {
  checkLogin()

})


</script>

&lt;!&ndash;<template>
  <el-row
      class="login"
      justify="center"
  >
    <el-col :xs="0" :sm="0" :md="12" :lg="16" :xl="16"
    >
      <SystemBackGroundInfo></SystemBackGroundInfo>
    </el-col>
    <el-col :xs="24" :sm="18" :md="12" :lg="8" :xl="8"
    >
      <div
          class="login-form-container"
      >
        <div
            class="login-form-container__header"
        >
          <h1 class="login-form-container__header-title text-3xl">登录</h1>
          <el-text>没有账户?</el-text>

          <el-text type="warning"
                   class="login-form-container__header-link"
                   @click="$router.push(`/register`)">
            立即注册
          </el-text>
        </div>

        <el-form
            class="login-form-container__content"
            ref="ruleFormRef"
            :model="ruleForm"
            :rules="rules"
            :size="formSize"
            status-icon
        >
          <el-form-item  prop="username">
            <el-input v-model="ruleForm.username"

                      placeholder="请输入工号"
                      prefix-icon="User"/>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                v-model="ruleForm.password"
                prefix-icon="Lock"
                placeholder="请输入密码"
                type="password"
                show-password
            />
          </el-form-item>
          <el-form-item  prop="code">
            <div class="login-form-container__content-captcha">
              <el-input
                  v-model="ruleForm.code"
                  placeholder="请输入验证码"
                  prefix-icon="Crop"

              />
              <el-image
                  :src="captchaImg"
                  @click="getCaptcha"
                  class="login-form-container__content-captcha-img"
              >
                <template #error>
                  <div class="image-slot">

                      <el-icon><Loading /></el-icon>

                  </div>
                </template>
              </el-image>
            </div>
          </el-form-item>
          <el-button type="primary" class="login-form-container__content-submitbutton&#45;&#45;full"
                     @click="submitForm(ruleFormRef)">
            立即登录
          </el-button>
          <div class="login-form-container__content-forgetbutton&#45;&#45;text">
            <el-button type="success" text @click="$router.push(`/forget`)">忘记密码？</el-button>
          </div>
        </el-form>
        <footer class="login-form-container__footer">
          <el-text>{{ copyright }}</el-text>
        </footer>

      </div>
    </el-col>
  </el-row>

</template>&ndash;&gt;
<template>
  <el-row
      class="login"
      justify="center"
  >
    <el-col :xs="0" :sm="0" :md="12" :lg="16" :xl="16"
    >
      <SystemBackGroundInfo></SystemBackGroundInfo>
    </el-col>
    <el-col :xs="24" :sm="18" :md="12" :lg="8" :xl="8"
    >
      <div
          class="login-form-container"
      >
        <div
            class="login-form-container__header"
        >
          <h1 class="login-form-container__header-title text-3xl">登录</h1>
          <el-text>没有账户?</el-text>

          <el-text type="warning"
                   class="login-form-container__header-link"
                   @click="$router.push(`/register`)">
            立即注册
          </el-text>
        </div>

        <el-form
            class="login-form-container__content"
            ref="ruleFormRef"
            :model="ruleForm"
            :rules="rules"
            :size="formSize"
            status-icon
        >
          <el-form-item  prop="username">
            <el-input v-model="ruleForm.username"
                      class="login-input"
                      placeholder="请输入工号"
                      prefix-icon="User"/>
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                v-model="ruleForm.password"
                class="login-input"
                prefix-icon="Lock"
                placeholder="请输入密码"
                type="password"
                show-password
            />
          </el-form-item>
          <el-form-item  prop="code">
            <div class="login-form-container__content-captcha">
              <el-input
                  v-model="ruleForm.code"
                  class="login-input captcha-input"
                  placeholder="请输入验证码"
                  prefix-icon="Crop"
              />
              <el-image
                  :src="captchaImg"
                  @click="getCaptcha"
                  class="login-form-container__content-captcha-img"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Loading /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
          </el-form-item>
          <el-button type="primary" class="login-form-container__content-submitbutton&#45;&#45;full"
                     @click="submitForm(ruleFormRef)">
            立即登录
          </el-button>
          <div class="login-form-container__content-forgetbutton&#45;&#45;text">
            <el-button type="success" text @click="$router.push(`/forget`)">忘记密码？</el-button>
          </div>
        </el-form>
        <footer class="login-form-container__footer">
          <el-text>{{ copyright }}</el-text>
        </footer>

      </div>
    </el-col>
  </el-row>

</template>

&lt;!&ndash;<style scoped lang="scss">
.login {
  width: 100%;
  height: 100vh;


  .login-form-container {
    padding: 0px 30px;
    display: flex;
    flex-direction: column;
    justify-content: end;
    height: 100dvh;

    .login-form-container__header {
      height: 20vh;

      .login-form-container__header-title {
      }

      .login-form-container__header-link {
        cursor: pointer;
      }
    }

    .login-form-container__content {
      //border: 1px solid red;
      height: 50vh;

      .login-form-container__content-captcha {
        width: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 10px;

        .login-form-container__content-captcha-img {
          cursor: pointer;
          border-radius: 3px;
        }
      }

      .login-form-container__content-submitbutton&#45;&#45;full {
        width: 100%;
        border-radius: 0
      }

      .login-form-container__content-forgetbutton&#45;&#45;text {
        display: flex;
        justify-content: end;
      }

    }

    .login-form-container__footer {
      height: 10vh;
      display: flex;
      justify-content: center;

    }
  }

}


</style>&ndash;&gt;
<style scoped lang="scss">
.login {
  width: 100%;
  height: 100vh;

  .login-form-container {
    padding: 0px 20px; // 减小移动端padding
    display: flex;
    flex-direction: column;
    justify-content: end;
    height: 100dvh;

    .login-form-container__header {
      height: 20vh;
      text-align: center; // 居中对齐

      .login-form-container__header-title {
        font-size: 1.5rem; // 移动端字体大小调整
      }

      .login-form-container__header-link {
        cursor: pointer;
      }
    }

    .login-form-container__content {
      height: 50vh;

      .login-input {
        // 移动端输入框样式优化
        font-size: 16px; // 防止iOS缩放
        padding: 12px;
      }

      .captcha-input {
        flex: 1; // 验证码输入框自适应
      }

      .login-form-container__content-captcha {
        width: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 10px;

        .login-form-container__content-captcha-img {
          cursor: pointer;
          border-radius: 3px;
          width: 100px; // 固定宽度
          height: 38px; // 固定高度，与输入框对齐
        }
      }

      .login-form-container__content-submitbutton&#45;&#45;full {
        width: 100%;
        border-radius: 0;
        padding: 12px; // 增大按钮便于点击
        font-size: 16px; // 字体大小适配移动端
      }

      .login-form-container__content-forgetbutton&#45;&#45;text {
        display: flex;
        justify-content: center; // 居中对齐
        margin-top: 10px;
      }
    }

    .login-form-container__footer {
      height: 10vh;
      display: flex;
      justify-content: center;
      font-size: 12px; // 移动端字体大小调整
    }
  }
}

// 移动端媒体查询
@media (max-width: 768px) {
  .login {
    .login-form-container {
      padding: 0 15px;

      .login-form-container__header {
        height: 15vh;

        .login-form-container__header-title {
          font-size: 1.3rem;
        }
      }

      .login-form-container__content {
        height: auto;
        min-height: 55vh;
        padding: 20px 0;

        .login-form-container__content-captcha-img {
          width: 80px;
          height: 36px;
        }
      }
    }
  }
}

// 小屏幕设备适配
@media (max-width: 480px) {
  .login {
    .login-form-container {
      .login-form-container__header {
        .login-form-container__header-title {
          font-size: 1.2rem;
        }
      }

      .login-form-container__content {
        .login-form-container__content-captcha {
          flex-direction: column;
          align-items: stretch;

          .login-form-container__content-captcha-img {
            width: 100%;
            height: 40px;
            margin-top: 10px;
          }
        }
      }
    }
  }
}
</style>
-->
<script setup>
import { onBeforeMount, reactive, ref, computed } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import useSystemStore from '@/stores/system'
import router from '@/router'

import { rsaEncrypt } from '@/utils/rsa'
import LoginCover from '../../../components/SystembackgroundCover.vue'
import SystembackgroundCover from '../../../components/SystembackgroundCover.vue'
import SystemBackGroundInfo from '@/components/SystemBackGroundInfo.vue'

const copyright = import.meta.env.VITE_COPYRIGHT_NAME
const $router = router
const systemStore = useSystemStore()
const formSize = ref('default')
const ruleFormRef = ref()
const captchaImg = ref()

const ruleForm = reactive({
  username: '',
  password: '',
  code: '',
  token: ''
})

// 校验规则
const rules = reactive({
  username: [
    { required: true, message: '请输入工号', trigger: 'blur' },
    { min: 3, max: 10, message: '账户名在3到10位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, max: 10, message: '密码在3到10位', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 5, max: 5, message: '验证码为长度为5', trigger: 'blur' }
  ]
})
//登录方法
const submitForm = async (formEl) => {
  if (!formEl) return
  formEl.validate(async (valid, fields) => {
    if (valid) {
      try {
        const encrypted = rsaEncrypt.encrypt(ruleForm.password)
        const submitData = {
          username: '',
          password: '',
          code: '',
          token: ''
        }
        Object.assign(submitData, ruleForm)
        submitData.password = encrypted
        const res = await request.post('/auth/login', submitData)
        systemStore.setToken(res.data.tokenValue)
        ElNotification({
          title: '登录成功',
          message: `${ruleForm.username} 欢迎您!`,
          type: 'success'
        })
        $router.replace('/')
      } catch (error) {
        await initRsa()
        await getCaptcha()
      }
    }
  })
}
//重置方法
const resetForm = (formEl) => {
  if (!formEl) return
  formEl.resetFields()
  getCaptcha()
}
//获取验证码
const getCaptcha = async () => {
  const res = await request.get('/auth/captcha')
  captchaImg.value = res.data.captchaImg
  ruleForm.token = res.data.token
  ruleForm.code = ''
}
// 初始化获取公钥
const initRsa = async () => {
  try {
    const res = await request.get('/auth/public-key')
    rsaEncrypt.init(res.data)
  } catch (error) {
    console.error('获取公钥失败:', error)
    throw error
  }
}
// 判断是否登录
const checkLogin = async () => {
  try {
    const res = await request.get(`/auth/islogin`)
    if (res.data) {
      ElMessageBox.confirm('系统检测到当前您已经登录了，确认重新登录？', '重要提示', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      })
          .then(async () => {
            await request.post(`/auth/logout`)
            await initRsa()
            await getCaptcha()
          })
          .catch(async () => {
            // ElMessage({
            //   type: 'info',
            //   message: '取消成功',
            // })
            $router.replace(`/`)
          })
    } else {
      await initRsa()
      await getCaptcha()
    }
  } catch (e) {
    console.log(e)
  }
}

const canSubmit = computed(() => {
  return (
      ruleForm.username &&
      ruleForm.password &&
      ruleForm.code &&
      ruleForm.code.length === 5
  )
})
onBeforeMount(() => {
  checkLogin()
})
</script>

<template>
  <el-row class="login" justify="center">
    <el-col :xs="0" :sm="0" :md="12" :lg="16" :xl="16">
      <SystemBackGroundInfo></SystemBackGroundInfo>
    </el-col>
    <el-col :xs="24" :sm="18" :md="12" :lg="8" :xl="8">
      <div class="login-form-container">
        <!-- 手机端左上角 Header -->
        <div v-if="systemStore.fold" class="mobile-header">
          <img src="/3.jpg" alt="学院 Logo" class="mobile-logo" />
          <span class="mobile-header-text"> 浙江工业大学数学科学学院 </span>
        </div>

        <!-- 手机端标题 -->
        <!--        <div v-if="systemStore.fold" class="mobile-system-title">
          <div class="title-main">教师工作量</div>
          <div class="title-sub">信息化管理系统</div>
        </div>-->

        <div v-if="systemStore.fold" class="mobile-system-title--v2">
          <div class="title-wrapper">
            <div class="title-main">教师工作量</div>
            <br />
            <div class="title-sub">信息化管理系统</div>
          </div>
        </div>
        <!--        <div v-if="systemStore.fold" class="mobile-system-title&#45;&#45;simple">
          教师工作量<br />
          信息化管理系统
        </div>-->

        <!-- PC 端标题 -->
        <div v-else class="login-form-container__header">
          <h1 class="login-form-container__header-title text-3xl">登录</h1>
        </div>

        <el-form
            class="login-form-container__content"
            ref="ruleFormRef"
            :model="ruleForm"
            :rules="rules"
            :size="formSize"
            status-icon
        >
          <el-form-item prop="username">
            <el-input
                v-model="ruleForm.username"
                class="login-input"
                placeholder="请输入工号"
                prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
                v-model="ruleForm.password"
                class="login-input"
                prefix-icon="Lock"
                placeholder="请输入密码"
                type="password"
                show-password
            />
          </el-form-item>
          <el-form-item prop="code">
            <div class="login-form-container__content-captcha">
              <el-input
                  v-model="ruleForm.code"
                  class="login-input captcha-input"
                  placeholder="请输入验证码"
                  prefix-icon="Crop"
              />
              <el-image
                  :src="captchaImg"
                  @click="getCaptcha"
                  class="login-form-container__content-captcha-img"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><Loading /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
          </el-form-item>
          <el-button
              type="primary"
              class="login-submit-btn"
              :disabled="!canSubmit"
              @click="canSubmit && submitForm(ruleFormRef)"
          >
            登 录
          </el-button>






          <div class="login-secondary-actions">
            <span class="login-secondary-text">
              没有账户？
              <em class="login-secondary-link" @click="$router.push('/register')"> 立即注册 </em>
            </span>
            <span class="divider"></span>
            <span class="forgot-password" @click="$router.push('/forget')"> 忘记密码 </span>
          </div>
        </el-form>
        <footer class="login-form-container__footer">
          <el-text>{{ copyright }}</el-text>
        </footer>
      </div>
    </el-col>
  </el-row>
</template>

<style scoped lang="scss">
.forgot-password {
  color: #f56c6c; /* Element Plus 默认的红色 */
  cursor: pointer;
  font-weight: 500;

  &:hover {
    text-decoration: underline;
  }
}
.login {
  font-family:
      'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', 'Helvetica Neue', Arial, sans-serif;
  width: 100%;
  height: 100vh;

  .login-form-container {
    height: 100%;
    position: relative;
    padding: 0px 20px; // 减小移动端padding
    display: flex;
    flex-direction: column;
    justify-content: end;
    height: 100dvh;

    .login-form-container__header {
      height: 20vh;
      text-align: center; // 居中对齐

      .login-form-container__header-title {
        font-size: 2rem; // 移动端字体大小调整
      }

      .login-form-container__header-link {
        cursor: pointer;
      }
    }

    .login-form-container__content {
      height: 60vh;

      .login-input {
        // 移动端输入框样式优化
        font-size: 16px; // 防止iOS缩放
        padding: 12px;
      }

      .captcha-input {
        flex: 1; // 验证码输入框自适应
      }

      .login-form-container__content-captcha {
        width: 100%;
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 10px;
        flex-wrap: nowrap;

        .el-input {
          flex: 1; // 输入框自适应
          min-width: 0; // 允许缩小（关键）
        }

        .login-form-container__content-captcha-img {
          cursor: pointer;
          border-radius: 3px;
          width: 90px; // 固定宽度
          height: 38px; // 固定高度，与输入框对齐
          //flex-shrink: 0;
        }
      }

      /*      .login-form-container__content-submitbutton--full {
        width: 100%;
        border-radius: 0;
        padding: 12px; // 增大按钮便于点击
        font-size: 16px; // 字体大小适配移动端
      }*/

      .login-form-container__content-forgetbutton--text {
        display: flex;
        justify-content: center; // 居中对齐
        margin-top: 10px;
      }
    }

    .login-form-container__footer {
      position: absolute;
      left: 0;
      right: 0;
      bottom: 16px;

      display: flex;
      justify-content: center;
      align-items: center;

      font-size: 12px;
    }
  }
}

// 移动端媒体查询
@media (max-width: 768px) {
  .login {
    .login-form-container {
      padding: 0 15px;

      .login-form-container__header {
        height: 15vh;

        .login-form-container__header-title {
          font-size: 1.3rem;
        }
      }

      .login-form-container__content {
        min-height: 55vh;
        padding: 20px 0;

        .login-form-container__content-captcha-img {
          width: 80px;
          height: 36px;
        }
      }
    }
  }
}

// 小屏幕设备适配
/*@media (max-width: 480px) {
  .login {
    .login-form-container {
      .login-form-container__header {
        .login-form-container__header-title {
          font-size: 1.2rem;
        }
      }

      .login-form-container__content {
        .login-form-container__content-captcha {
          flex-direction: column;
          align-items: stretch;

          .login-form-container__content-captcha-img {
            width: 100%;
            height: 40px;
            margin-top: 10px;
          }
        }
      }
    }
  }
}*/

/*.mobile-system-title {
  position: fixed;
  top: 120px;          // 在 header 下方
  left: 0;
  right: 0;
  z-index: 9;

  text-align: center;
  pointer-events: none;
}
.mobile-system-title .title-main {
  font-size: 1.9rem;
  font-weight: 600;
  color: #222;
  line-height: 1.2;
}

.mobile-system-title .title-sub {
  margin-top: 4px;
  font-size: 1.2rem;
  font-weight: 400;
  color: #666;
}*/

.mobile-system-title--v2 {
  position: absolute;
  top: 140px; // 你可微调：130~160 都行
  left: 0;
  right: 0;

  display: flex;
  justify-content: center;

  pointer-events: none; // 不干扰点击
}

.title-wrapper {
  text-align: center;
  padding: 8px 24px;

  display: flex;
  flex-direction: column;
  align-items: center;
}

.title-main {
  font-size: 1.9rem;
  font-weight: 600;
  color: #222;
  line-height: 1.2;
  letter-spacing: 1px;
}

.title-divider {
  width: 48px;
  height: 2px;
  margin: 10px 0 8px;

  background: linear-gradient(90deg, transparent, #409eff, transparent);
  opacity: 0.7;
}

.title-sub {
  font-size: 1.15rem;
  font-weight: 400;
  color: #666;
  line-height: 1.4;
  letter-spacing: 2px;
}

/*.mobile-system-title--simple {
  position: absolute;
  top: 145px;   // 和输入框视觉平衡
  left: 0;
  right: 0;

  text-align: center;

  font-size: 1.8rem;
  font-weight: 600;
  color: #333;

  line-height: 1.35;   // 关键：像一句话自然断行
  letter-spacing: 1px;

  pointer-events: none; // 不影响交互
}*/

.mobile-header {
  position: absolute;
  top: 16px;
  left: 16px;

  display: flex;
  align-items: center;
  gap: 10px; // Logo 和文字间距

  height: auto; // 不占高度
  pointer-events: auto;
}

.mobile-logo {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.mobile-header-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  white-space: nowrap; // 不换行
}

.login-submit-btn {
  width: 100%;
  height: 44px;
  margin-top: 8px;

  border-radius: 22px;
  font-size: 16px;
  font-weight: 600;

  background: #409eff;
  border: none;

  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.35);
  transition: all 0.2s ease;
}

/* 禁用态（浅蓝，但不改颜色） */
.login-submit-btn:disabled {
  cursor: default !important;   // 鼠标不变成小手
  box-shadow: none !important;   // 去掉任何阴影
  opacity: 0.75 !important;      // 保留浅色，表示不可用
  pointer-events: none !important; // 阻止任何 hover/active/点击事件
}



.login-submit-btn:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.45);
}

.login-submit-btn:not(:disabled):active {
  transform: translateY(0);
  box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
}


.login-secondary-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 16px;
  margin-top: 12px;
  text-align: center;
  font-size: 13px;
  color: #999;

  .login-secondary-text {
    cursor: default;
    color: #999;

    em {
      font-style: normal;
      color: #409eff;
      margin-left: 4px;
      cursor: pointer;

      &:hover {
        text-decoration: underline;
      }
    }
  }

  .login-secondary-link {
    cursor: pointer;
    color: #409eff;
    font-weight: 500;

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
