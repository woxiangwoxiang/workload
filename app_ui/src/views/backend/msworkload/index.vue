<script setup >
import {computed, onMounted, reactive, ref} from 'vue'
import {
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
//   teacherinfoList
const teacherinfoList = ref([])
//定义查询值
//   nameList
const name = ref('')
//   departmentList
const department = ref('')
//   yearidList
const yearid = ref('')
// 表单数据定义
const form = reactive({
  id: undefined,
  name: undefined,
  department: undefined,
  point1: 0,
  point2: 0,
  point3: 0,
  point4: 0,
  point5: 0,
  yearid: undefined,
  workload: 0,
  point6: 0,
  point7: 0,
  point8: 0,
  remarks: undefined,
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

  name: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  point1: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  point2: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  point3: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  point4: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  point5: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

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
  const res = await request.get(`/msworkload/${id}`)
  Object.assign(form, res.data)


}

// 计算教师应该看到的列
const teacherVisibleColumns = computed(() => {
  if (!isTeacher.value) {
    // 如果不是教师角色，返回所有列
    return [
      'name', 'department', 'yearid', 'point1', 'point2', 'point3',
      'point4', 'point5', 'point6', 'point7', 'point8', 'workload',
      'remarks', 'employeeid'
    ];
  }

// 如果是教师角色，根据当前表格数据计算应该显示的列
  const columnsToShow = new Set();

  // 遍历所有表格数据
  tableData.value.forEach(row => {
    // 检查各列是否有有效数值
    if (row.point1 !== null && row.point1 !== undefined && row.point1 !== 0) {
      columnsToShow.add('point1');
    }
    if (row.point2 !== null && row.point2 !== undefined && row.point2 !== 0) {
      columnsToShow.add('point2');
    }
    if (row.point3 !== null && row.point3 !== undefined && row.point3 !== 0) {
      columnsToShow.add('point3');
    }
    if (row.point4 !== null && row.point4 !== undefined && row.point4 !== 0) {
      columnsToShow.add('point4');
    }
    if (row.point5 !== null && row.point5 !== undefined && row.point5 !== 0) {
      columnsToShow.add('point5');
    }
    if (row.point6 !== null && row.point6 !== undefined && row.point6 !== 0) {
      columnsToShow.add('point6');
    }
    if (row.point7 !== null && row.point7 !== undefined && row.point7 !== 0) {
      columnsToShow.add('point7');
    }
    if (row.point8 !== null && row.point8 !== undefined && row.point8 !== 0) {
      columnsToShow.add('point8');
    }
  });

  return Array.from(columnsToShow);
});


// 定义响应式数据
const nickname = ref('');
const roles = ref([]);

// 获取用户信息和角色列表
const fetchAuthInfo = async () => {
  try {
    const res = await request.get('/msworkload/authInfo');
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
// 单个删除方法
const handleDel = async (id) => {
  await request.delete(`/msworkload/${id}`)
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
  await request.delete(`/msworkload/batch/${ids}`)
  ElMessage({
    showClose: true,
    message: '批量删除成功',
    type: 'success'
  })
  await load()
}

// 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
const load = async () => {
  const res = await request.get('/msworkload/page', {
    params: {

      pageNum: pageNum.value,
      pageSize: pageSize.value,
      name: name.value,
      department: department.value,
      yearid: yearid.value,
    }
  })
  pageNum.value = res.data.current
  pageSize.value = res.data.size
  total.value = res.data.total
  tableData.value = res.data.records
  //   teacherinfoList
  const resteacherinfo = await request.get(`/teacherinfo`)
  teacherinfoList.value = resteacherinfo.data
}
// 加载页面初始化调用load方法
load()

// 清空查询数据重置方法
const handleReset = () => {
  name.value = ''
  department.value = ''
  yearid.value = ''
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
        url: form.id ? `/msworkload/${form.id}` : '/msworkload',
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
  await request.post('/msworkload/batch/upload', fd, {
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
        url: `/msworkload/batch/export/${ids}`,
        method: 'get',
        responseType: 'blob'
      } //在请求中加上这一行，特别重要
  )
  downloadExcel(res, '导出数据表')
}
// 批量更新绩点方法
const handleBatchUpdatePoints = async () => {
  const ids = multipleSelection.value.map((row) => row.id)

  ElMessageBox.confirm('确定要批量更新选中的绩点记录吗？这将重新计算并更新所选记录的绩点数据。', '批量更新确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 发送批量更新请求
      for (let id of ids) {
        // 先获取当前记录的完整数据
        const res = await request.get(`/msworkload/${id}`)
        // 将获取到的数据作为请求体发送，触发后端重新计算绩点
        await request.put(`/msworkload/${id}`, res.data)
      }

      ElMessage({
        showClose: true,
        message: '批量更新绩点成功',
        type: 'success'
      })
      await load()
    } catch (error) {
      ElMessage({
        showClose: true,
        message: '批量更新绩点失败: ' + (error.message || '未知错误'),
        type: 'error'
      })
    }
  }).catch(() => {
    // 用户取消操作
  })
}
// 取消弹框方法
const handleResetForm = async (formEl) => {
  if (!formEl) return
  formEl.resetFields()

  Object.assign(form,
      {
        id: undefined,
        name: undefined,
        department: undefined,
        point1: 0,
        point2: 0,
        point3: 0,
        point4: 0,
        point5: 0,
        yearid: undefined,
        workload: 0,
        point6: 0,
        point7: 0,
        point8: 0,
        remarks: undefined,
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

// 在 script setup 中添加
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
        label-width="140px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="!(isUser || isAdmin)"
    >

      <!--                      <el-form-item label="姓名" prop="name">
                              <el-input v-model="form.name"/>
                            </el-form-item>-->
      <el-form-item label="姓名" prop="name">
        <el-select v-model="form.name" clearable filterable placeholder="请选择教师姓名">
          <el-option-group
              v-for="(item,index) in teacherinfoList"
              :label="item.label"
              :value="item.label"
              :key="item.value || index"
          >
            <el-option
                v-for="(teacherinfo,innerIndex) in item.children"
                :label="teacherinfo.label"
                :value="teacherinfo.label"
                :key="teacherinfo.value || innerIndex"
            ></el-option>
          </el-option-group>
        </el-select>
      </el-form-item>
      <el-form-item label="工号" prop="employeeid">
        <el-input v-model="form.employeeid" placeholder="请输入工号"/>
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
      <el-form-item label="统计年份" prop="yearid">
        <el-date-picker
            v-model="form.yearid"
            type="year"
            value-format="YYYY"
            placeholder="请选择统计年份"
            size="default" style="width: 160px;"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="新教师助教绩点(汇总到教学)" prop="point1">
        <el-input-number min="0" :step="0.01" v-model="form.point1"/>
      </el-form-item>

      <el-form-item label="班主任绩点" prop="point2">
        <el-input-number min="0" :step="0.01" v-model="form.point2"/>
      </el-form-item>

      <el-form-item label="竞赛指导绩点" prop="point3">
        <el-input-number min="0" :step="0.01" v-model="form.point3"/>
      </el-form-item>

      <el-form-item label="院级中层绩点" prop="point4">
        <el-input-number min="0" :step="0.01" v-model="form.point4"/>
      </el-form-item>

      <el-form-item label="其他管理服务绩点" prop="point5">
        <el-input-number min="0" :step="0.01" v-model="form.point5"/>
      </el-form-item>


      <el-form-item label="年度管理服务绩点" prop="workload">
        <el-input-number min="0" :step="0.01" v-model="form.workload"/>
      </el-form-item>

      <el-form-item label="新增管理服务绩点1" prop="point6">
        <el-input-number min="0" :step="0.01" v-model="form.point6"/>
      </el-form-item>

      <el-form-item label="新增管理服务绩点2" prop="point7">
        <el-input-number min="0" :step="0.01" v-model="form.point7"/>
      </el-form-item>

      <el-form-item label="新增管理服务绩点3" prop="point8">
        <el-input-number min="0" :step="0.01" v-model="form.point8"/>
      </el-form-item>
      <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    新增管理服务绩点1、新增管理服务绩点2、新增管理服务绩点3为可能新增的管理服务绩点，默认纳入年度管理服务绩点，请根据实际情况填写。
        </span>
      <br>
      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" type="textarea" rows="3"/>
      </el-form-item>


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button v-if="isUser || isAdmin" type="primary" @click="handleSubmitForm(ruleFormRef)"> 提交</el-button>
      </div>
    </template>
  </el-drawer>

  <el-row class="page">
    <!--  分页查询表单按钮-->
    <el-col>
      <el-form :inline="true" v-if="isUser || isAdmin">
        <!--        查询输入框-->
        <el-row>
          <el-col>


            <!--                        <el-form-item label-width="5px">
                                      <el-input v-model="name" placeholder="输入姓名"/>
                                    </el-form-item>-->
            <el-form-item label-width="5px">
              <el-select v-model="name" clearable filterable placeholder="请输入教师姓名" @change="load">
                <el-option-group
                    v-for="(item,index) in teacherinfoList"
                    :label="item.label"
                    :value="item.label"
                    :key="item.value || index"
                    style="font-weight: bold; padding: 8px 0; border-bottom: 5px solid #eee;"
                >
                  <el-option
                      v-for="(teacherinfo,innerIndex) in item.children"
                      :label="teacherinfo.label"
                      :value="teacherinfo.label"
                      :key="teacherinfo.value || innerIndex"
                  ></el-option>
                </el-option-group>
              </el-select>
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
              <el-input v-model="yearid" placeholder="输入统计年份"/>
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
      <div v-permission="'sys:msworkload:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:msworkload:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:msworkload:batch:delete'">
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

      <div v-permission="'sys:msworkload:batch:export'">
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
      <div v-permission="'sys:msworkload:batch:update'">
        <el-button
            type="primary"
            :icon="Refresh"
            :disabled="disabled"
            size="small"
            @click="handleBatchUpdatePoints"
            plain
        >批量更新绩点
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
            <el-table-column type="index" label="序号" sortable align="center" width="90"/>
            <!--        <el-table-column prop="yearid" label="统计年份"  sortable align="center"  width="120"/>-->
            <el-table-column prop="yearid" label="统计年份" sortable :sort-orders="['descending', 'ascending']"
                             align="center" width="120"/>
            <el-table-column prop="name" label="姓名" align="center" width="70"/>
            <el-table-column prop="employeeid" label="工号" align="center" width="100"/>
            <el-table-column prop="department" label="归属部门" align="center" width="100"/>
            <!--        <el-table-column prop="point1" label="新教师助教绩点"  align="center"  width="125"/>
                    <el-table-column prop="point2" label="班主任绩点"  align="center"  width="120"/>
                    <el-table-column prop="point3" label="竞赛指导绩点"  align="center"  width="120"/>
                    <el-table-column prop="point4" label="院级中层绩点"  align="center"  width="120"/>
                    <el-table-column prop="point5" label="其他管理服务绩点"  align="center"  width="120"/>-->
            <el-table-column
                prop="point1"
                label="新教师助教绩点(汇总到教学)"
                align="center"
                width="125"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point1')"
            />
            <el-table-column
                prop="point2"
                label="班主任绩点"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point2')"
            />
            <el-table-column
                prop="point3"
                label="竞赛指导绩点"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point3')"
            />
            <el-table-column
                prop="point4"
                label="院级中层绩点"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point4')"
            />
            <el-table-column
                prop="point5"
                label="其他管理服务绩点"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point5')"
            />
            <el-table-column
                prop="point6"
                label="新增管理服务绩点1"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point6')"
            />
            <el-table-column
                prop="point7"
                label="新增管理服务绩点2"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point7')"
            />

            <el-table-column
                prop="point8"
                label="新增管理服务绩点3"
                align="center"
                width="120"
                show-overflow-tooltip
                v-if="!isTeacher || teacherVisibleColumns.includes('point8')"
            />


            <el-table-column prop="workload" label="年度管理服务绩点" align="center" width="120"/>
            <!--                        <el-table-column prop="point6" label="备注1"  align="center"  width="70"/>
                                    <el-table-column prop="point7" label="备注2"  align="center"  width="70"/>
                                    <el-table-column prop="point8" label="备注3"  align="center"  width="70"/>-->
            <el-table-column prop="remarks" label="备注" align="center" width="100"/>
            <el-table-column label="操作" align="center" width="240">
              <template #default="scope">
                <div class="page-table-editout--layout">
                  <div v-permission="'sys:msworkload:update'">
                    <el-button
                        type="primary"
                        :icon="Edit"
                        size="small"
                        @click="handleUpdate(scope.row.id)"
                    >{{ (isUser || isAdmin) ? '编辑' : '查看' }}
                    </el-button>
                  </div>
                  <div v-permission="'sys:msworkload:delete'">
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
