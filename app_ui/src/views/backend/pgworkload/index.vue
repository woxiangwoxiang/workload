<script setup >
import {computed, reactive, ref, watch} from 'vue'
import {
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
//   advisornameList
const advisorname = ref('')
//   departmentList
const department = ref('')
//   studentgradeList
const studentgrade = ref('')
// 表单数据定义
const form = reactive({
  id: undefined,
  advisorname: undefined,
  department: undefined,
  studentname: undefined,
  studentgrade: undefined,
  studentid: undefined,
  workload: 0,
  yearid: undefined,
  remarks: undefined,
  status: '待发布',
  semester: undefined,
  updateTime: undefined,
  employeeid: undefined,
})
// 遍历多图片上传


// 表单样式
const formSize = ref('default')
// 表单ref标识数据
const ruleFormRef = ref()
// 自定义校验规则

// 表单校验规则
const rules = reactive({
  semester: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  advisorname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  studentname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  studentgrade: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  studentid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  yearid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
  employeeid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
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
  const res = await request.get(`/pgworkload/${id}`)
  Object.assign(form, res.data)


}
const rolePerms = ref([])

const loadRolePerms = async () => {
  try {
    const res = await request.get('/pgworkload/authInfo')
    if (res.code === 200) {
      rolePerms.value = res.data.rolePerms
      console.log('角色列表:', rolePerms.value);
      ElMessage({
        showClose: true,
        message: '加载成功',
        type: 'success'
      })
      return res.data.rolePerms
    } else {
      ElMessage.error('加载权限失败')
      return null
    }
  } catch (error) {
    console.error('请求角色权限失败:', error)
    ElMessage.error('网络请求失败，请重试')
    return null
  }
}
loadRolePerms();
// 是否为 admin 角色
const isAdmin = computed(() => rolePerms.value.includes('admin'))

// 是否为 teacher 角色
const isTeacher = computed(() => rolePerms.value.includes('teacher'))
// 是否为 user 角色
const isUser = computed(() => rolePerms.value.includes('user'))

// 查看反馈详情
const handleViewFeedback = async (row) => {
  // 跳转到反馈详情页面或打开对话框显示反馈内容
  await router.push({path: '/feedback'})
  await load();
}
// 教师反馈修改
const handleFeedback = async (row) => {
  // 更新状态为"反馈修改"
  try {
    const res = await request.put(`/pgworkload/${row.id}`, {
      ...row,
      status: '反馈修改'
    });

    if (res.code === 200) {
      ElMessage.success('已提交反馈修改请求');
      // 跳转到反馈页面
      /* $route.push(`/feedback/${row.id}`)*/
      await router.push({path: '/feedback'})
      await load();
    } else {
      ElMessage.error('操作失败');
    }
  } catch (error) {
    console.error('反馈修改操作失败:', error);
    ElMessage.error('操作异常');
  }
}

// 改进原有的审核处理方法
const handleApprove = async (row, action) => {
  let status = '';
  let successMessage = '';

  if (action === '通过') {
    status = '审核通过';
    successMessage = '审核通过，教师端将显示为"已发布"';
  } else if (action === '确认无误') {
    status = '确认无误';
    successMessage = '确认无误';
  }

  try {
    const res = await request.put(`/pgworkload/${row.id}`, {
      ...row,
      status: status
    });

    if (res.code === 200) {
      ElMessage({
        showClose: true,
        message: successMessage,
        type: 'success'
      });

      // 更新表格中的状态显示
      row.status = status;

      // 重新加载数据以确保状态同步
      await load();
    } else {
      ElMessage({
        showClose: true,
        message: '操作失败',
        type: 'error'
      });
    }
  } catch (error) {
    console.error('审核操作失败:', error);
    ElMessage({
      showClose: true,
      message: '操作异常',
      type: 'error'
    });
  }
}
// 根据学号计算年级和工作量
const calculateWorkload = (studentgrade) => {
  if (!studentgrade) return 0;

  // 根据年级文本返回工作量：研一=5，研二=10，研三=15
  const workloadMap = {
    '研一': 5,
    '研二': 10,
    '研三': 15
  };

  return workloadMap[studentgrade] || 0;
};

// 监听 studentid 变化，自动更新 workload
watch(() => form.studentgrade, (newVal) => {
  if (newVal) {
    const workload = calculateWorkload(newVal);
    if (workload !== null) {
      form.workload = workload;
    }
  }
});

// 批量更新工作当量
const handleBatchUpdateWorkload = async () => {
  if (multipleSelection.value.length === 0) {
    ElMessage.warning('请先选择要更新的数据');
    return;
  }

  // 询问确认
  try {
    await ElMessageBox.confirm(
        `确定要为选中的 ${multipleSelection.value.length} 条记录重新计算工作当量吗？`,
        '确认批量更新',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    );

    // 批量更新工作当量
    const updatePromises = multipleSelection.value.map(row => {
      const workload = calculateWorkload(row.studentgrade);
      return request.put(`/pgworkload/${row.id}`, {
        ...row,
        workload: workload || row.workload // 如果计算失败则保留原值
      });
    });

    const results = await Promise.allSettled(updatePromises);

    const successCount = results.filter(result => result.status === 'fulfilled').length;
    const failCount = results.filter(result => result.status === 'rejected').length;

    if (failCount > 0) {
      ElMessage.warning(`批量更新完成：成功 ${successCount} 条，失败 ${failCount} 条`);
    } else {
      ElMessage.success(`批量更新完成：成功 ${successCount} 条`);
    }

    await load(); // 重新加载数据
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量更新工作当量失败:', error);
      ElMessage.error('批量更新失败');
    }
  }
};
// 批量审核通过方法
const handleBatchApprove = async () => {
  /*const ids = multipleSelection.value.map((row) => row.id);*/
  //遍历所有行将状态赋值"审核通过"
  for (const row of multipleSelection.value) {
    await request.put(`/pgworkload/${row.id}`, {
      ...row,
      status: '审核通过'
    });
  }
  ElMessage({
    showClose: true,
    message: '批量审核通过完成',
    type: 'success'
  });
  await load();

}

// 单个删除方法
const handleDel = async (id) => {
  await request.delete(`/pgworkload/${id}`)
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
  await request.delete(`/pgworkload/batch/${ids}`)
  ElMessage({
    showClose: true,
    message: '批量删除成功',
    type: 'success'
  })
  await load()
}

// 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
const load = async () => {
  const res = await request.get('/pgworkload/page', {
    params: {

      pageNum: pageNum.value,
      pageSize: pageSize.value,
      advisorname: advisorname.value,
      department: department.value,
      studentgrade: studentgrade.value,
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
  advisorname.value = ''
  department.value = ''
  studentgrade.value = ''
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


  await formEl.validate(async (valid, fields) => {
    if (valid) {
      await request({
        method: form.id ? 'put' : 'post',
        url: form.id ? `/pgworkload/${form.id}` : '/pgworkload',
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
  await request.post('/pgworkload/batch/upload', fd, {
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
        url: `/pgworkload/batch/export/${ids}`,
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

  Object.assign(form,
      {
        id: undefined,
        advisorname: undefined,
        department: undefined,
        studentname: undefined,
        studentgrade: undefined,
        studentid: undefined,
        workload: undefined,
        yearid: undefined,
        remarks: undefined,
        status: '待发布',
        semester: undefined,
        updateTime: undefined,
        employeeid: undefined,
      }
  )
  // formEl.clearValidate("img")
  dialogVisible.value = false
  await load()
}

// 文件上传方法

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
        :disabled="isTeacher"
    >

      <el-form-item label="核算年份" prop="yearid">
        <el-date-picker
            v-model="form.yearid"
            type="year"
            value-format="YYYY"
            placeholder="请选择核算年份"
            size="default" style="width: 160px;"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="学期" prop="semester">
        <el-input v-model="form.semester" placeholder="请填写学期"/>
      </el-form-item>

      <el-form-item label="导师姓名" prop="advisorname">
        <el-input v-model="form.advisorname" placeholder="请填写导师姓名"/>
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
      <el-form-item label="工号" prop="employeeid">
        <el-input v-model="form.employeeid" placeholder="请输入工号"/>
      </el-form-item>

      <el-form-item label="学生姓名" prop="studentname">
        <el-input v-model="form.studentname" placeholder="请填写学生姓名"/>
      </el-form-item>

      <el-form-item label="学生年级" prop="studentgrade">
        <el-input v-model="form.studentgrade" placeholder="请填写学生年级"/>
      </el-form-item>

      <el-form-item label="学生学号" prop="studentid">
        <el-input v-model="form.studentid" placeholder="请填写学生学号"/>
      </el-form-item>

      <el-form-item label="工作当量" prop="workload">
        <el-input-number min="0" step="0.01" v-model="form.workload"/>
      </el-form-item>

      <!--                      <el-form-item label="核算年份" prop="yearid">
                              <el-input v-model="form.yearid"/>
                            </el-form-item>-->

      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" placeholder="请输入备注" type="textarea"/>
      </el-form-item>

      <el-form-item label="审核状态" prop="status">
        <el-input v-model="form.status" :disabled/>
      </el-form-item>


      <el-form-item label="审核时间" prop="updateTime">
        <el-input v-model="form.updateTime" :disabled/>
      </el-form-item>


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button v-if="!isTeacher" type="primary" @click="handleSubmitForm(ruleFormRef)"> 提交</el-button>
      </div>
    </template>
  </el-drawer>

  <el-row class="page">
    <!--  分页查询表单按钮-->
    <el-col>
      <el-form :inline="true" v-if="!isTeacher">
        <!--        查询输入框-->
        <el-row>
          <el-col>

            <el-form-item label-width="5px">
              <el-input v-model="semester" placeholder="输入学期"/>
            </el-form-item>


            <el-form-item label-width="5px">
              <el-input v-model="advisorname" placeholder="输入导师姓名"/>
            </el-form-item>


            <el-form-item label-width="5px">
              <el-select v-model="department" placeholder="请选择归属部门" @change="load">
                <el-option label="数学系" value="数学系" style="font-weight: bold"></el-option>
                <el-option label="信息与计算科学系" value="信息与计算科学系" style="font-weight: bold"></el-option>
                <el-option label="统计与数据科学系" value="统计与数据科学系" style="font-weight: bold"></el-option>
                <el-option label="办公室" value="办公室" style="font-weight: bold"></el-option>
                <el-option label="领导" value="领导" style="font-weight: bold"></el-option>
                <el-option label="实验室" value="实验室" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>


            <el-form-item label-width="5px">
              <el-input v-model="studentgrade" placeholder="输入学生年级"/>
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
      <div v-permission="'sys:pgworkload:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:pgworkload:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:pgworkload:batch:delete'">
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

      <div v-permission="'sys:pgworkload:batch:export'">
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
      <!-- 批量计算 -->
      <div v-permission="'sys:pgworkload:batch:calculate'">
        <el-button
            type="info"
            :icon="Check"
            :disabled="disabled"
            size="small"
            @click="handleBatchUpdateWorkload"
            plain
        >批量计算
        </el-button>
      </div>
      <div v-if="!isTeacher">
        <el-button
            type="success"
            :icon="Check"
            :disabled="disabled"
            size="small"
            @click="handleBatchApprove"
            plain
        >批量审核通过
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
              :default-sort="{prop: 'yearid', order: 'descending'}"
          >
            <el-table-column type="selection" width="55"/>
            <el-table-column type="index" label="序号" align="center" width="70"/>
            <el-table-column prop="yearid" label="核算年份" align="center" sortable width="120"
                             :sort-orders="['descending', 'ascending']"/>
            <el-table-column prop="semester" label="学期" align="center" width="100"/>
            <el-table-column prop="advisorname" label="导师姓名" align="center" width="100"/>
            <el-table-column prop="employeeid" label="工号" align="center" width="100"/>
            <el-table-column prop="department" label="归属部门" align="center" width="100"/>
            <el-table-column prop="studentname" label="学生姓名" align="center" width="100"/>
            <el-table-column prop="studentgrade" label="学生年级" align="center" width="100"/>
            <el-table-column prop="studentid" label="学生学号" align="center" width="120"/>
            <el-table-column prop="workload" label="工作当量" align="center" width="100"/>
            <el-table-column prop="remarks" label="备注" align="center" width="100"/>
            <el-table-column prop="status" label="审核状态" align="center" width="110">
              <template #default="scope">
                <el-tag v-if="scope.row.status==='待发布'" type="info">{{ scope.row.status }}</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && !isTeacher" type="success">审核通过</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && isTeacher" type="success">已发布</el-tag>
                <el-tag v-else-if="scope.row.status==='确认无误'" type="success">{{ scope.row.status }}</el-tag>
                <el-tag v-else-if="scope.row.status==='反馈修改'" type="warning">{{ scope.row.status }}</el-tag>
                <span v-else>{{ scope.row.status }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="审核时间" align="center" width="100"/>
            <el-table-column label="操作" align="center" width="350">
              <template #default="scope">
                <div class="page-table-editout--layout">
                  <div v-permission="'sys:pgworkload:update'">
                    <el-button
                        type="primary"
                        :icon="Edit"
                        size="small"
                        @click="handleUpdate(scope.row.id)"
                    >{{ isTeacher ? '查看' : '编辑' }}
                    </el-button>
                  </div>
                  <!-- 管理员操作 -->
                  <div v-if="!isTeacher">
                    <el-button
                        v-if="scope.row.status === '待发布'"
                        type="success"
                        size="small"
                        @click="handleApprove(scope.row, '通过')"
                    >审核通过
                    </el-button>

                    <el-button
                        v-else-if="scope.row.status === '反馈修改'"
                        type="primary"
                        size="small"
                        @click="handleViewFeedback(scope.row)"
                    >查看反馈
                    </el-button>
                  </div>
                  <!-- 教师操作 -->
                  <div v-else-if="isTeacher">
                    <el-button
                        v-if="scope.row.status === '审核通过' || scope.row.status === '已发布' || scope.row.status === '反馈修改'"
                        type="success"
                        size="small"
                        @click="handleApprove(scope.row, '确认无误')"
                    >确认无误
                    </el-button>

                    <el-button
                        v-if="scope.row.status === '审核通过' || scope.row.status === '已发布' || scope.row.status === '反馈修改'"
                        type="warning"
                        size="small"
                        @click="handleFeedback(scope.row)"
                    >反馈修改
                    </el-button>
                  </div>
                  <div v-permission="'sys:pgworkload:delete'">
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
