<script setup >
import {computed, onBeforeMount, onMounted, reactive, ref} from 'vue'
import {
  ArrowLeft,
  Check,
  CircleCloseFilled,
  Delete,
  Download,
  Edit,
  InfoFilled,
  Plus,
  Refresh,
  Search,
  Upload
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import {ElMessage, ElMessageBox} from 'element-plus'

import downloadExcel from '@/utils/downloads'

import 'md-editor-v3/lib/style.css';
import {useRoute} from "vue-router";
import router from '@/router'
import {previewImage} from "ant-design-vue/es/upload/utils";
const $router = router
const $route = useRoute()
// 弹框头部名称
const headerTitle = ref()
// 当前页数
const pageNum = ref(1)
// 每页展示量
const pageSize = ref(10)
// 分页数据总数
const total = ref(0)
// 表格数据
const tableData = ref([])
// 批量选择的数组
const multipleSelection = ref([])
// 是否禁用按钮
const disabled = ref(true)
// 是否展示弹框
const dialogVisible = ref(false)
// 定义关联列表
//定义查询值
//   nameList
const  name=ref('')
//   resultList
const  result=ref('')
// 表单数据定义
const form = reactive({
  id: undefined,
  name: undefined,
  feedbackinfo: undefined,
  content: undefined,
  status:'待处理',
  result: '',
  createTime: undefined,
  updateTime: undefined,
  reason: undefined,
  fileid: undefined,
  fileupload: undefined,
  department: undefined,
  employeeid: undefined,
})
// 遍历多图片上传


/*onBeforeMount((async () => {
  if ($route.query.id) {
    console.log($route.query.id)
  }
}))*/
//响应式数组
const imgListcontent = ref([])
//删除
const handleRemovecontent = (uploadFile, uploadFiles) => {
  console.log(uploadFile, uploadFiles)
}
//预览
const handlePreviewcontent = (file) => {
  console.log(file)

}
//上传成功
const handleSucesscontent= (res) => {
  imgListcontent .value[ imgListcontent .value.length- 1].url = res.data.url
}







// 表单样式
const formSize = ref('default')
// 表单ref标识数据
const ruleFormRef = ref()
// 自定义校验规则

// 表单校验规则
const rules = reactive({

  department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
  /*employeeid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/
  feedbackinfo: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
// 文档上传校验规则
  fileupload: [
    {
      required: false,
      message: '请上传文件或佐证图片',
      trigger: 'blur'
    },
    {
      validator: (rule, value, callback) => {
        if (form.fileupload && form.fileupload !== '未知 URL') {
          const fileName = form.fileupload.toLowerCase();
          const fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1);
          const allowedExtensions = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'txt', 'zip', 'rar', '7z', 'tar'];

          if (!allowedExtensions.includes(fileExtension)) {
            callback(new Error('文档格式不支持！'));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],

  // 图片上传校验规则
  content: [
    {
      required: false,
      message: '请上传文件或佐证图片',
      trigger: 'blur'
    },
    {
      validator: (rule, value, callback) => {
        if (imgListcontent.value && imgListcontent.value.length > 0) {
          const invalidImages = imgListcontent.value.filter(img => {
            const fileName = img.name ? img.name.toLowerCase() : '';
            const fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1);
            const allowedExtensions = ['jpg', 'jpeg', 'png', 'gif'];
            return !allowedExtensions.includes(fileExtension);
          });

          if (invalidImages.length > 0) {
            callback(new Error('图片格式不支持！'));
          } else {
            callback();
          }
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ],
})

//新增方法
const handleAdd = async () => {
  headerTitle.value = reactive('新增数据')
  dialogVisible.value = true
}
// 修改方法
const handleUpdate = async (id) => {
  dialogVisible.value = true
  headerTitle.value = reactive('编辑数据')
  const res = await request.get(`/feedback/${id}`)
  Object.assign(form, res.data)



  /*//响应式数组
  imgListcontent  .value=JSON.parse(form. content)*/
//响应式数组
  imgListcontent.value=JSON.parse(form.content)
  const currentUsername = await fetchAuthInfo(); // 获取当前用户名
  let newReason = `${currentUsername}：`; // 初始化为当前用户名前缀

  // 如果原有备注内容存在，则保留并添加新行
  if (res.data.reason && res.data.reason.trim() !== '') {
    newReason = `${res.data.reason}\n${newReason}`;
  }

  form.reason = newReason;






}
// 定义响应式数据
const nickname = ref('');
const roles = ref([]);

// 获取用户信息和角色列表
const fetchAuthInfo = async () => {
  try {
    const res = await request.get('/feedback/authInfo');
    if (res.code === 200) {
      nickname.value = res.data.nickname;
      roles.value = res.data.roles;
      console.log('用户姓名:', nickname.value);
      console.log('角色列表:', roles.value);
      return res.data.nickname; // 确保返回的是用户名
    } else {
      ElMessage.error('获取权限信息失败');
    }
  } catch (error) {
    ElMessage.error('请求出错，请检查网络或服务状态');
    console.error(error);
  }
};
// 在页面加载时调用
onMounted(() => {
  fetchAuthInfo();
});
// 是否为 admin 角色
const isAdmin = computed(() => roles.value.includes('admin'))

// 是否为 teacher 角色
const isTeacher = computed(() => roles.value.includes('teacher'))
// 是否为 user 角色
const isUser = computed(() => roles.value.includes('user'))

const handleRemarkInput = async (value) => {
  const username = await fetchAuthInfo(); // 等待异步操作完成
  const usernameWithColon = `${username}：`;

  // 如果输入框为空，直接添加用户名
  if (!value.trim()) {
    form.reason = usernameWithColon;
    return;
  }

  // 检查最后一行是否以用户名开头
  const lines = value.split('\n');
  const lastLine = lines[lines.length - 1];

  if (!lastLine.startsWith(usernameWithColon)) {
    // 确保不在第一行添加换行符
    if (lines.length === 1 && lines[0] === '') {
      form.reason = usernameWithColon;
    } else {
      form.reason = `${value}\n${usernameWithColon}`;
    }
  }
};
// 格式化备注
const formatRemark = (reason) => {
  if (!reason) return '';
  return reason.replace(/\n/g, '<br>');
};
// 审核方法
/*const handleApprove = async (row, msg) => {
  const entity = row
  entity.status = '已处理'
  entity.result = msg
  await request.put(`/feedback/${entity.id}`, entity)
  ElMessage({
    showClose: true,
    message: `${msg}成功`,
    type: 'success'
  })
}*/
// 处理弹窗中的审批操作
const handleApproveFromDrawer = async (msg) => {
  ElMessageBox.confirm(`确定要${msg}吗？`, '确认操作', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    const entity = { ...form }
    entity.status = '已处理'
    entity.result = msg

    await request.put(`/feedback/${entity.id}`, entity)
    ElMessage({
      showClose: true,
      message: `${msg}成功`,
      type: 'success'
    })

    // 关闭弹窗并刷新数据
    dialogVisible.value = false
    await load()
  }).catch(() => {
    // 用户取消操作
  })
}

// 单个删除方法
const handleDel = async (id) => {
  await request.delete(`/feedback/${id}`)
  ElMessage({
    showClose: true,
    message: '删除成功',
    type: 'success'
  })
  await load()
}
// 批量删除方法
const handleBatchDel = async () => {
  const ids = []
  multipleSelection.value.forEach((row) => {
    ids.push(row.id)
  })
  await request.delete(`/feedback/batch/${ids}`)
  ElMessage({
    showClose: true,
    message: '批量删除成功',
    type: 'success'
  })
  await load()
}

// 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
const load = async () => {
  const res = await request.get('/feedback/page', {
    params: {

      pageNum: pageNum.value,
      pageSize: pageSize.value,
      name:name.value,
      result:result.value,
    }
  })
  pageNum.value = res.data.current
  pageSize.value = res.data.size
  total.value = res.data.total
  tableData.value = res.data.records
}
// 加载页面初始化调用load方法
load()

// 清空查询数据重置方法
const handleReset = () => {
  name.value=''
  result.value=''
  load()
}
// 修改每页展示的数据量方法
const handleSizeChange = (size) => {
  pageSize.value = size
  load()
}
// 翻页方法
const handleCurrentChange = (current) => {
  pageNum.value = current
  load()
}
// 多选按钮处理方法
const handleSelectionChange = (val) => {
  multipleSelection.value = val
  disabled.value = val.length === 0
}

// 关闭弹框提示方法
const handleClose = (done) => {
  ElMessageBox.confirm('确定关闭窗口?')
      .then(() => {
        handleResetForm(ruleFormRef.value)
      })
      .then(() => {
        done()
      })
      .catch(() => {
        // catch error
      })
}


// 提交表单校验方法
const handleSubmitForm = async (formEl) => {
  if (!formEl) return

  if( imgListcontent.value && imgListcontent.value.length>0){
    form.content=JSON.stringify( imgListcontent.value)
  }else {
    form.content=''
  }
  // 处理图片上传数据
  /*if (imgListpictureid.value && imgListpictureid.value.length > 0) {
    form.pictureid = JSON.stringify(imgListpictureid.value)
  } else {
    form.pictureid = ''
  }*/



  await formEl.validate(async (valid, fields) => {
    if (valid) {
      await request({
        method: form.id ? 'put' : 'post',
        url: form.id ? `/feedback/${form.id}` : '/feedback',
        data: form
      })
      ElMessage({
        showClose: true,
        message: '操作成功',
        type: 'success'
      })
      await handleResetForm(formEl)
    } else {
      console.log('error submit!', fields)
    }
  })
}
// 批量导入读数据写到后端数据库中
const beforeBatchUpload = async (file) => {
  let fd = new FormData()
  fd.append('file', file)
  await request.post('/feedback/batch/upload', fd, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
  ElMessage({
    showClose: true,
    message: '上传成功',
    type: 'success'
  })
  await load()
}
// 批量导出方法
const handleBatchExport = async () => {
  const ids = multipleSelection.value.map((row) => row.id)
  const res = await request(
      {
        url: `/feedback/batch/export/${ids}`,
        method: 'get',
        responseType: 'blob'
      } //在请求中加上这一行，特别重要
  )
  downloadExcel(res, '导出数据表')
}
// 取消弹框方法
const handleResetForm = async (formEl) => {
  if (!formEl) return
  formEl.resetFields()
  imgListcontent.value  = []

  Object.assign(form,
      {
        id: undefined,
        name: undefined,
        feedbackinfo: undefined,
        content: undefined,
        status:'待处理',
        result: undefined,
        createTime: undefined,
        updateTime: undefined,
        reason: undefined,
        fileid: undefined,
        fileupload: undefined,
        department: undefined,
        employeeid: undefined,
      }
  )
  // formEl.clearValidate("img")
  dialogVisible.value = false
  await load()
}

// 文件上传方法
const uploadfileupload= async (file) => {
  let fd = new FormData()
  fd.append('file', file)
  const res = await request.post('/file/upload', fd, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
  ElMessage({
    showClose: true,
    message: '上传成功',
    type: 'success'
  })

  if (res.data && res.data.url && res.data.filename) {
    form.fileupload = res.data.url; // 保存 URL
    form.fileid = res.data.filename; // 更新当前弹框的 form.fileName
  } else {
    form.fileupload = '未知 URL';
    form.fileid = '未知文件名';
  }
  ruleFormRef.value.clearValidate('fileupload')
}

// 文件下载
const dowload = async (url) => {
  window.open(url)
}
// 富文本文件上传
const onUploadImg = async (files, callback) => {
  let i = 0;
  const res = await Promise.all(
      files.map((file) => {

        if (i > 0) {

          return false
        }
        return new Promise((rev, rej) => {
          const formdata = new FormData();
          formdata.append('file', file);

          request
              .post('/file/upload', formdata, {
                headers: {
                  'Content-Type': 'multipart/form-data',
                }
              })
              .then((res) => {
                i++
                rev(res.data)
              })
              .catch((error) => rej(error));
        });

      })
  );
  callback(res);
}

const isMobile = computed(() => {
  return window.innerWidth < 768; // 当屏幕宽度小于768px时视为移动端
});
</script>
<template>
  <!--  编辑弹框-->
  <el-drawer
      :modelValue="dialogVisible"
      :title="headerTitle"
      :before-close="handleClose"
      append-to-body
      :size="isMobile ? '90%' : '40%'"


  >

    <el-form
        ref="ruleFormRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="isTeacher && form.result==='修改通过'"
    >


      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" placeholder="系统自动填充姓名" :disabled/>
      </el-form-item>
      <el-form-item label="工号" prop="employeeid">
        <el-input v-model="form.employeeid" placeholder="系统自动填充工号" :disabled/>
      </el-form-item>
      <el-form-item label="归属部门" prop="department">
        <!--                        <el-input v-model="form.department"/>-->
        <el-select v-model="form.department" clearable filterable placeholder="请选择归属部门">
          <el-option label="数学系" value="数学系"></el-option>
          <el-option label="信息与计算科学系" value="信息与计算科学系"></el-option>
          <el-option label="统计与数据科学系" value="统计与数据科学系"></el-option>
          <el-option label="办公室" value="办公室"></el-option>
          <el-option label="领导" value="领导"></el-option>
          <el-option label="实验室" value="实验室"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="内容描述" prop="feedbackinfo">
        <el-input v-model="form.feedbackinfo" placeholder="如计算有误请详细描述您的问题" type="textarea" rows="5"/>
      </el-form-item>

      <el-form-item label="问题截图" prop="content">
        <el-upload
            v-model:file-list="imgListcontent"
            class="upload-demo"
            drag
            action="http://10.9.106.35:9090/api/file/upload"
            :on-preview="handlePreviewcontent"
            :on-remove="handleRemovecontent"
            :on-success="handleSucesscontent"
            list-type="picture"
        >
          <el-button type="primary">点击上传</el-button>
          <template #tip>
            <div class="el-upload__tip">

            </div>
          </template>
        </el-upload>
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    支持格式：png、jpg、jpeg、gif 等图片格式，支持多图上传，拖拽上传！
  </span>
        <span style="color: #409eff; margin-left: 1px;">
                        图片预览:
                        </span>
        <!-- 添加图片预览区域 -->
        <div v-if="imgListcontent && imgListcontent.length > 0" class="image-preview-area" style="margin-top: 15px;">
          <el-image
              v-for="(image, index) in imgListcontent"
              :key="index"
              :src="image.url"
              :preview-src-list="imgListcontent.map(img => img.url)"
              :initial-index="index"
              :preview-teleported="true"        style="width: 50px; height: 50px; margin-left: 10px; cursor: pointer;"
              fit="cover"
          />
        </div>
        <!-- 添加图片预览区域 -->
<!--        <div v-if="imgListcontent && imgListcontent.length > 0" class="image-preview-area">
          <div
              v-for="(image, index) in imgListcontent"
              :key="index"
              class="image-preview-item"
          >
            <el-image
                :src="image.url"
                :preview-src-list="imgListcontent.map(img => img.url)"
                :initial-index="index"
                :preview-teleported="true"
                fit="cover"          style="width: 100px; height: 100px; cursor: pointer; border-radius: 4px;"
                @click="previewImage(index)"
            />
          </div>
        </div>-->
      </el-form-item>



<!--      <el-table-column prop="content" label="问题截图" align="center" width="110">
        <template #default="scope">
          <el-image
              style="width: 50px; height: 50px"
              :src="JSON.parse(scope.row.content).map(item=>item.url)[0]"
              :preview-src-list="JSON.parse(scope.row.content).map(item=>item.url)"
              :zoom-rate="1.2"
              :max-scale="7"
              :preview-teleported="true"
              :min-scale="0.2"
              :initial-index="0"
              fit="contain"
          />
        </template>
      </el-table-column>-->
      <!--                      <el-form-item label="处理状态" prop="status">
                              <el-input v-model="form.status"/>
                            </el-form-item>

                            <el-form-item label="处理结果" prop="result">
                              <el-input v-model="form.result"/>
                            </el-form-item>-->



      <el-form-item label="文档名称" prop="fileid">
        <el-input v-model="form.fileid" :disabled/>
      </el-form-item>

      <el-form-item prop="fileupload">
        <el-upload drag action="" :before-upload="uploadfileupload" :show-file-list="true" >
          <el-button type="primary">点击上传</el-button>
        </el-upload>
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    支持格式：pdf、doc、docx、xls、xlsx、txt等文档类型,多个文件需压缩上传,如(zip\rar\7z\tar)
        </span>
        <template #label>
                    <span>
                      文档上传
                      <el-tooltip content="文档上传和佐证材料图片至少需上传一项" placement="top">
                        <el-icon><InfoFilled/></el-icon>
                      </el-tooltip>
                    </span>
        </template>
      </el-form-item>
      <el-form-item label="备注" prop="reason">
        <el-input
            v-model="form.reason"
            type="textarea"
            rows="10"
            style="width: 500px;"

        ></el-input>
      </el-form-item>
      <el-form-item label="创建时间" prop="createTime">
        <el-input v-model="form.createTime" :disabled/>
      </el-form-item>

      <el-form-item label="审核时间" prop="updateTime">
        <el-input v-model="form.updateTime" :disabled/>
      </el-form-item>



    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <!-- 添加审批按钮，仅在编辑模式下显示 -->
        <el-button
            v-if="form.id && !isTeacher"
            type="success"
            @click="handleApproveFromDrawer('修改通过')"
        >修改通过</el-button>
        <el-button
            v-if="form.id && !isTeacher"
            type="danger"
            @click="handleApproveFromDrawer('退回修改')"
        >退回修改</el-button>
        <el-button v-if="isTeacher" :disabled="(isTeacher && form.result === '修改通过')" type="primary" @click="handleSubmitForm(ruleFormRef)"> 提交 </el-button>
      </div>
    </template>
  </el-drawer>

  <el-row class="page">
    <!--  分页查询表单按钮-->
<!--    <el-col>
      <el-page-header @back="$router.go(-1)"></el-page-header>
    </el-col>-->
    <el-col>
      <div class="page-header-wrapper">
        <el-button
            @click="$router.go(-1)"
            size="large"
            type="primary"
            plain      style="margin-bottom: 10px;"
        >
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>
    </el-col>
    <el-col>
      <el-form :inline="true">
        <!--        查询输入框-->
        <el-row>
          <el-col>


            <el-form-item label-width="5px">
              <el-input v-model="name" placeholder="输入姓名"/>
            </el-form-item>
            <el-form-item label-width="5px">
              <el-radio-group v-model="result" size="large" fill="#6cf" @change="load">
                <el-radio-button label="修改通过" value="修改通过" />
                <el-radio-button label="退回修改" value="退回修改" />
              </el-radio-group>
            </el-form-item>


            <!--        查询按钮 and 重置按钮-->
            <el-form-item label-width="5px">
              <el-button type="primary" :icon="Search" @click="load">查询</el-button>
              <el-button type="warning" :icon="Refresh" @click="handleReset">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>
    </el-col>
    <!-- 新增和批量按钮 -->
    <el-col class="page-operate--layout">
      <!--   新增   -->
      <div v-permission="'sys:feedback:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:feedback:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:feedback:batch:delete'">
        <el-popconfirm
            confirm-button-text="确定"
            cancel-button-text="取消"
            :icon="InfoFilled"
            icon-color="#626AEF"
            title="确认要批量删除吗？"
            @confirm="handleBatchDel"
            @cancel="load"
        >
          <template #reference>
            <el-button type="danger" :disabled="disabled" :icon="Delete" size="small" plain
            >批量删除
            </el-button>
          </template>
        </el-popconfirm>
      </div>

      <div v-permission="'sys:feedback:batch:export'">
        <el-button
            type="warning"
            :icon="Download"
            :disabled="disabled"
            size="small"
            @click="handleBatchExport"
            plain
        >批量导出
        </el-button>
      </div>
    </el-col>
    <!--  表格页面-->
    <el-col
        class="page-table"
    >
      <el-scrollbar>
        <div class="table-wrapper">
      <el-table
          :data="tableData"

          :header-cell-style="{ background: '#cceec8', color: '#666063' }"
          @selection-change="handleSelectionChange"
          stripe
          border
          highlight-current-row
          :default-sort="{prop: 'createTime', order: 'descending'}"
      >
        <el-table-column type="selection" width="55"/>
        <el-table-column type="index"  label="序号" align="center"  width="70"/>
        <el-table-column prop="name" label="姓名" align="center" width="80"/>
        <el-table-column prop="employeeid" label="工号" align="center" width="80"/>
        <el-table-column prop="department" label="归属部门" align="center"  width="100"/>
        <el-table-column prop="feedbackinfo" label="内容描述" align="center" width="120"/>
<!--        <el-table-column prop="content" label="问题截图" align="center" width="110">
          <template #default="scope">
            <el-image
                style="width: 50px; height: 50px"
                :src="JSON.parse(scope.row.content).map(item=>item.url)[0]"
                :preview-src-list="JSON.parse(scope.row.content).map(item=>item.url)"
                :zoom-rate="1.2"
                :max-scale="7"
                :preview-teleported="true"
                :min-scale="0.2"
                :initial-index="0"
                fit="contain"
            />
          </template>
        </el-table-column>-->
                <el-table-column prop="content" label="问题截图" align="center" width="110">
                  <template #default="scope">
                    <el-image
                        v-if="scope.row.content && scope.row.content !== '[]'"      style="width: 50px; height: 50px"
                        :src="JSON.parse(scope.row.content)[0]?.url"
                        :preview-src-list="JSON.parse(scope.row.content).map(item => item.url)"
                        :zoom-rate="1.2"
                        :max-scale="7"
                        :preview-teleported="true"
                        :min-scale="0.2"
                        :initial-index="0"
                        fit="contain"
                    />
                    <span v-else>暂未上传图片</span>
                  </template>

                </el-table-column>

        <el-table-column prop="status" label="处理状态" align="center" width="90">
          <template #default="scope">
            <el-tag v-if="scope.row.status==='待处理'" type="danger">{{scope.row.status}}</el-tag>
            <el-tag v-if="scope.row.status==='已处理'" type="success">{{scope.row.status}}</el-tag>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="处理结果" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.result==='修改通过'" type="success">{{scope.row.result}}</el-tag>
            <el-tag v-if="scope.row.result==='退回修改'" type="danger">{{scope.row.result}}</el-tag>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" sortable align="center" width="160" :sort-orders="['descending', 'ascending']"/>
        <el-table-column prop="updateTime" label="修改时间" align="center" width="160" />
        <el-table-column label="文档名称" align="center" width="100">
          <template #default="scope">
            <span>{{ scope.row.fileid }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="fileupload" label="文档下载" align="center" width="100">
          <template #default="scope">
            <el-button class="ml-2" type="success" size="small" @click="dowload(scope.row.fileupload)">下载</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="备注" align="center" width="200">
          <template #default="scope">
            <div class="remark-display"  style="text-align: left;" v-html="formatRemark(scope.row.reason)"></div>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="350">
          <template #default="scope">
            <div class="page-table-editout--layout">
              <div v-permission="'sys:feedback:update'">
                <el-button
                    type="primary"
                    :icon="Edit"
                    size="small"
                    @click="handleUpdate(scope.row.id)"
                >{{ (!isTeacher) ? '审核' : (scope.row.result === '修改通过' ? '查看' : '编辑') }}
                </el-button>
              </div>
<!--              <div>
                <el-button
                    type="success"
                    :icon="Check"
                    size="small"
                    @click="handleApprove(scope.row,'同意修改')"
                    v-permission="'sys:feedback:approve'"
                >同意修改
                </el-button>
              </div>
              <div>
                <el-button
                    type="danger"
                    :icon="CircleCloseFilled"
                    size="small"
                    @click="handleApprove(scope.row,'拒绝修改')"
                    v-permission="'sys:feedback:reject'"
                >拒绝修改
                </el-button>
              </div>-->
              <div v-permission="'sys:feedback:delete'">
                <el-popconfirm
                    confirm-button-text="确定"
                    cancel-button-text="取消"
                    :icon="InfoFilled"
                    icon-color="#626AEF"
                    title="确认要删除吗？"
                    @confirm="handleDel(scope.row.id)"
                    @cancel="load"
                >
                  <template #reference>
                    <el-button type="danger" :icon="Delete" size="small">删除</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>
        </div>
      </el-scrollbar>
      <!--      分页按钮-->
      <div class="page-pagination">
        <el-pagination
            :current-page="pageNum"
            :page-size="pageSize"
            :page-sizes="[10, 20, 30, 50, 100, 500, 1000]"

            layout="total, sizes, prev, pager, next, jumper"
            :total="Number(total)"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-col>
  </el-row>
</template>

<style scoped lang="scss">
:deep(.el-table tbody tr:hover > td) {
  background-color: #f2e2e2 !important;
}
.page-header-wrapper {
  /*display: flex;
  align-items: center;
  padding: 20px 0;
  background-color: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;*/

  .el-button {
    padding: 10px 20px;
    font-size: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);

    &:hover {
      background-color: #e6f5ff;
      color: #1890ff;
    }
  }
}
// 添加滚动条样式
.table-wrapper {
  width: max-content;
  min-width: 100%;
}
// 自定义滚动条样式
:deep(.el-scrollbar__bar.is-horizontal) {
  height: 15px;
}
:deep(.el-scrollbar__bar.is-vertical) {
  width: 15px;
}
:deep(.el-scrollbar__thumb) {
  background-color: rgba(9, 9, 9, 0.91);
}
</style>
