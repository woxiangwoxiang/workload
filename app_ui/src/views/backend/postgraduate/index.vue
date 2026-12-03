<script setup >
import {computed, reactive, ref} from 'vue'
import {
  Check,
  CircleCloseFilled,
  Delete,
  Download,
  Edit,
  InfoFilled,
  Plus,
  Refresh,
  Search, Share,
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
const  teacherinfoList=ref([])
//定义查询值
//   academicyearList
const  academicyear=ref('')
//   nameList
const  name=ref('')
//   statusList
const  status=ref('')
//   departmentList
const  department=ref('')
//   categoryList
const  category=ref('')
// 表单数据定义
const form = reactive({
  id: undefined,
  academicyear: undefined,
  semester: undefined,
  name: undefined,
  department: undefined,
  classname: undefined,
  coursename: undefined,
  unit: undefined,
  category: undefined,
  plannedhours: undefined,
  studentcount: undefined,
  studentfactor: undefined,
  weightfactor: undefined,
  workload: undefined,
  remarks: undefined,
  status:'待发布',
  createTime: undefined,
  updateTime: undefined,
  employeeid: undefined,
  yearid: undefined,
})
// 遍历多图片上传
















// 表单样式
const formSize = ref('default')
// 表单ref标识数据
const ruleFormRef = ref()
// 自定义校验规则

// 表单校验规则
const rules = reactive({

  academicyear: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  semester: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  name: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  classname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  coursename: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  unit: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  category: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  plannedhours: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  studentcount: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  /*studentfactor: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  weightfactor: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  workload: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/
  employeeid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
  yearid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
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
  const res = await request.get(`/postgraduate/${id}`)
  Object.assign(form, res.data)
















}
const rolePerms = ref([])

const loadRolePerms = async () => {
  try {
    const res = await request.get('/postgraduate/authInfo')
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



// 计算处理方法
const handleCalculate = async (row) => {
  let workload = 0;
  let studentfactor = 0;
  let weightfactor = 0;
  // 根据课程分类判断计算方式
  if (row.category === '专业课') {
    // 专业课计算
    const studentCount = row.studentcount;
    weightfactor =1;
    if (studentCount <= 5) {
      studentfactor = 1.2;
    } else {
      studentfactor = 1.2 + 0.02 * (studentCount - 5);
    }
    workload = studentfactor * row.plannedhours * weightfactor;
  } else if (row.category === '硕士公共课' || row.category === '博士公共课') {
    // 公共课计算
    const studentCount = row.studentcount;
    studentfactor = 0.7 + (studentCount / 30) * 0.3;
    weightfactor = row.category === '硕士公共课' ? 2 : 3;
    workload = row.plannedhours * studentfactor * weightfactor;
  }


  // 更新绩点字段
  row.workload = workload.toFixed(2);
//更新人数系数、权重系数
  row.studentfactor = studentfactor.toFixed(2);
  row.weightfactor = weightfactor;
// 可选：提交更新到后端
  await request.put(`/postgraduate/${row.id}`, row);
  console.log('人数系数:', studentfactor);
  console.log('权重系数:', weightfactor);
  console.log('计算结果:', workload);
  // 提示计算结果
  ElMessage({
    showClose: true,
    message: `计算完成，绩点为：${workload.toFixed(2)}`,
    type: 'success'
  });
};
// 查看反馈详情
const handleViewFeedback = async (row) => {
  // 跳转到反馈详情页面或打开对话框显示反馈内容
  await router.push({ path: '/feedback' })
  await load();
}
// 教师反馈修改
const handleFeedback = async (row) => {
  // 更新状态为"反馈修改"
  try {
    const res = await request.put(`/postgraduate/${row.id}`, {
      ...row,
      status: '反馈修改'
    });

    if (res.code === 200) {
      ElMessage.success('已提交反馈修改请求');
      // 跳转到反馈页面
      /* $route.push(`/feedback/${row.id}`)*/
      await router.push({ path: '/feedback' })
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
    const res = await request.put(`/postgraduate/${row.id}`, {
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

// 批量计算工作量方法
const handleBatchCalculate = async () => {
  const ids = multipleSelection.value.map((row) => row.id);
  // 获取选中的行数据
  const selectedRows = tableData.value.filter(row => ids.includes(row.id));

  // 对每行数据进行计算
  for (const row of selectedRows) {
    await handleCalculate(row);
  }

  ElMessage({
    showClose: true,
    message: '批量计算完成',
    type: 'success'
  });
};
// 批量审核通过方法
const handleBatchApprove = async () => {
  /*const ids = multipleSelection.value.map((row) => row.id);*/
  //遍历所有行将状态赋值"审核通过"
  for (const row of multipleSelection.value) {
    await request.put(`/postgraduate/${row.id}`, {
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
  await request.delete(`/postgraduate/${id}`)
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
  await request.delete(`/postgraduate/batch/${ids}`)
  ElMessage({
    showClose: true,
    message: '批量删除成功',
    type: 'success'
  })
  await load()
}

// 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
const load = async () => {
  const res = await request.get('/postgraduate/page', {
    params: {

      pageNum: pageNum.value,
      pageSize: pageSize.value,
      academicyear:academicyear.value,
      name:name.value,
      status:status.value,
      department:department.value,
      category:category.value,
    }
  })
  pageNum.value = res.data.current
  pageSize.value = res.data.size
  total.value = res.data.total
  tableData.value = res.data.records
  //   teacherinfoList
  const resteacherinfo = await request.get(`/teacherinfo`)
  teacherinfoList.value =resteacherinfo.data
}
// 加载页面初始化调用load方法
load()

// 清空查询数据重置方法
const handleReset = () => {
  academicyear.value=''
  name.value=''
  department.value=''
  category.value=''
  status.value=''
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
        url: form.id ? `/postgraduate/${form.id}` : '/postgraduate',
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
  await request.post('/postgraduate/batch/upload', fd, {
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
        url: `/postgraduate/batch/export/${ids}`,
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
        academicyear: undefined,
        semester: undefined,
        name: undefined,
        department: undefined,
        classname: undefined,
        coursename: undefined,
        unit: undefined,
        category: undefined,
        plannedhours: undefined,
        studentcount: undefined,
        studentfactor: undefined,
        weightfactor: undefined,
        workload: undefined,
        remarks: undefined,
        status:'待发布',
        createTime: undefined,
        updateTime: undefined,
        employeeid: undefined,
        yearid: undefined,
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
            size="default"      style="width: 160px;"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="学年" prop="academicyear">
        <el-input v-model="form.academicyear" placeholder="请填写学年"/>
      </el-form-item>

      <el-form-item label="学期" prop="semester">
        <el-input v-model="form.semester" placeholder="请填写学期"/>
      </el-form-item>

      <el-form-item label="任课教师" prop="name">
        <el-select v-model="form.name" clearable filterable placeholder="请选择任课教师">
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

      <el-form-item label="教学班名称" prop="classname">
        <el-input v-model="form.classname" type = "textarea" rows="3" placeholder="请填写教学班名称"/>
      </el-form-item>

      <el-form-item label="课程名称" prop="coursename">
        <el-input v-model="form.coursename" type = "textarea" rows="3" placeholder="请填写课程名称"/>
      </el-form-item>

      <el-form-item label="开课单位" prop="unit">
        <el-input v-model="form.unit" type = "textarea" rows="3" placeholder="请填写开课单位"/>
      </el-form-item>

      <el-form-item label="所属课程分类" prop="category">
        <el-select v-model="form.category" placeholder="请选择所属课程分类">
          <el-option label="硕士公共课" value="硕士公共课"></el-option>
          <el-option label="博士公共课" value="博士公共课"></el-option>
          <el-option label="专业课" value="专业课"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="计划学时数" prop="plannedhours">
        <!--                        <el-input v-model="form.plannedhours"/>-->
        <el-input-number :min="0" :step="0.01" v-model="form.plannedhours"/>
      </el-form-item>

      <el-form-item label="学生人数" prop="studentcount">
        <!--                        <el-input v-model="form.studentcount"/>-->
        <el-input-number :min="0" :step="1" v-model="form.studentcount"/>
      </el-form-item>

      <el-form-item label="人数系数" prop="studentfactor">
        <el-input v-model="form.studentfactor" :disabled/>
      </el-form-item>

      <el-form-item label="权重系数" prop="weightfactor">
        <el-input v-model="form.weightfactor" :disabled/>
      </el-form-item>

      <el-form-item label="绩点" prop="workload">
        <el-input v-model="form.workload" :disabled/>
      </el-form-item>


      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" placeholder="请输入备注" type = "textarea" rows="3"/>
      </el-form-item>

      <el-form-item label="创建时间" prop="createTime">
        <el-input v-model="form.createTime" :disabled/>
      </el-form-item>

      <el-form-item label="审核时间" prop="updateTime">
        <el-input v-model="form.updateTime" :disabled/>
      </el-form-item>

      <!--                      <el-form-item label="审核状态" prop="status">
                              <el-input v-model="form.status"/>
                            </el-form-item>-->


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button type="primary" v-if="!isTeacher" @click="handleSubmitForm(ruleFormRef)"> 提交 </el-button>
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
              <el-input v-model="academicyear" placeholder="输入学年"/>
            </el-form-item>




            <!--                        <el-form-item label-width="5px">
                                      <el-input v-model="name" placeholder="输入任课教师"/>
                                    </el-form-item>-->
            <el-form-item label-width="5px">
              <el-select v-model="name"  placeholder="请选择任课教师" clearable filterable @change="load">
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
            <!--            <el-form-item label-width="5px">
                          <el-select v-model="name" placeholder="请选择任课教师" @change="load">
                            <el-option-group
                                v-for="(item, index) in teacherinfoList"
                                :label="item.label"
                                :value="item.id"
                                :key="item.value || index"
                                style="font-weight: bold; color: rgb(204, 238, 208); font-size: 14px; padding: 8px 0; border-bottom: 1px solid #eee;"
                            >
                              <el-option
                                  v-for="(teacherinfo, innerIndex) in item.children"
                                  :label="teacherinfo.label"
                                  :value="teacherinfo.value"
                                  :key="teacherinfo.value || innerIndex"
                                  style="font-weight: normal; color: #666; font-size: 14px;"
                              ></el-option>
                            </el-option-group>
                          </el-select>
                        </el-form-item>-->





            <!--                        <el-form-item label-width="5px">
                                      <el-input v-model="department" placeholder="输入归属部门"/>
                                    </el-form-item>-->
            <el-form-item label-width="5px">
              <el-select v-model="department"  placeholder="请选择归属部门" @change="load">
                <el-option label="数学系" value="数学系" style="font-weight: bold"></el-option>
                <el-option label="信息与计算科学系" value="信息与计算科学系" style="font-weight: bold"></el-option>
                <el-option label="统计与数据科学系" value="统计与数据科学系" style="font-weight: bold"></el-option>
                <el-option label="办公室" value="办公室" style="font-weight: bold"></el-option>
                <el-option label="领导" value="领导" style="font-weight: bold"></el-option>
                <el-option label="实验室" value="实验室" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>




            <el-form-item label-width="5px">
              <el-select v-model="category"  placeholder="请选择所属课程分类" @change="load">
                <el-option label="硕士公共课" value="硕士公共课" style="font-weight: bold"></el-option>
                <el-option label="博士公共课" value="博士公共课" style="font-weight: bold"></el-option>
                <el-option label="专业课" value="专业课" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label-width="5px">
              <el-radio-group v-model="status" size="large" fill="#6cf" @change="load">
                <el-radio-button label="待发布" value="待发布" />
                <el-radio-button label="审核通过" value="审核通过" />
                <el-radio-button label="确认无误" value="确认无误" />
                <el-radio-button label="反馈修改" value="反馈修改" />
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
      <div v-permission="'sys:postgraduate:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:postgraduate:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:postgraduate:batch:delete'">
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

      <div v-permission="'sys:postgraduate:batch:export'">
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
      <div v-permission="'sys:postgraduate:batch:calculate'">
        <el-button
            type="info"
            :icon="Download"
            :disabled="disabled"
            size="small"
            @click="handleBatchCalculate"
            plain
        >批量计算
        </el-button>
      </div>
      <!-- 在批量导出按钮后添加v-permission="'sys:postgraduate:batch:approve'" -->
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
            <el-table-column type="index"  label="序号" align="center"  width="70"  />
            <el-table-column prop="yearid" label="核算年份" sortable align="center" width="120"
                             :sort-orders="['descending', 'ascending']"/>
            <el-table-column prop="academicyear" label="学年"  align="center"  width="100"/>
            <el-table-column prop="semester" label="学期"  align="center"  width="70"/>
            <!--                <el-table-column prop="name" label="任课教师"  align="center"  width="100"/>-->
            <el-table-column prop="name" label="任课教师" align="center" width="100">
              <!--                  <template #default="scope">
                                  <span v-if="scope.row.teacherinfo">{{scope.row.teacherinfo.name}}</span>
                                </template>-->
            </el-table-column>
            <el-table-column prop="employeeid" label="工号"  align="center"  width="100"/>
            <el-table-column prop="department" label="归属部门"  align="center"  width="100"/>
            <el-table-column prop="classname" label="教学班名称"  align="center"  width="100"/>
            <el-table-column prop="coursename" label="课程名称"  align="center"  width="100"/>
            <el-table-column prop="unit" label="开课单位"  align="center"  width="110"/>
            <el-table-column prop="category" label="所属课程分类"  align="center"  width="120"/>
            <el-table-column prop="plannedhours" label="计划学时数"  align="center"  width="100"/>
            <el-table-column prop="studentcount" label="学生人数"  align="center"  width="100"/>
            <el-table-column prop="studentfactor" label="人数系数"  align="center"  width="100"/>
            <el-table-column prop="weightfactor" label="权重系数"  align="center"  width="100"/>
            <el-table-column prop="workload" label="工作当量"  align="center"  width="100"/>
            <el-table-column prop="remarks" label="备注"  align="center"  width="100"/>
            <!--                <el-table-column prop="status" label="审核状态"  align="center"  width="100"/>-->
            <el-table-column prop="status" label="审核状态" align="center" width="110">
              <template #default="scope">
                <el-tag v-if="scope.row.status==='待发布'" type="info">{{scope.row.status}}</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && isAdmin" type="success">审核通过</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && (isTeacher || isUser)" type="success">已发布</el-tag>
                <el-tag v-else-if="scope.row.status==='确认无误'" type="success">{{scope.row.status}}</el-tag>
                <el-tag v-else-if="scope.row.status==='反馈修改'" type="warning">{{scope.row.status}}</el-tag>
                <span v-else>{{ scope.row.status }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间"  align="center"  width="100"/>
            <el-table-column prop="updateTime" label="审核时间"  align="center"  width="100"/>
            <el-table-column label="操作" align="center" width="350">
              <template #default="scope">
                <div class="page-table-editout--layout">
                  <div v-permission="'sys:postgraduate:update'">
                    <el-button
                        type="primary"
                        :icon="Edit"
                        size="small"
                        @click="handleUpdate(scope.row.id)"
                    >{{ isTeacher ? '查看' : '编辑' }}
                    </el-button>
                  </div>
                  <div v-permission="'sys:postgraduate:calculate'">
                    <el-button
                        type="warning"
                        :icon="Share"
                        size="small"
                        @click="handleCalculate(scope.row)"
                        v-if="!isTeacher"
                    >计算
                    </el-button>
                  </div>
                  <!-- 管理员操作 -->
                  <div v-if="!isTeacher">
                    <el-button
                        v-if="scope.row.status === '待发布'"
                        type="success"
                        size="small"
                        @click="handleApprove(scope.row, '通过')"
                    >审核通过</el-button>

                    <el-button
                        v-else-if="scope.row.status === '反馈修改'"
                        type="primary"
                        size="small"
                        @click="handleViewFeedback(scope.row)"
                    >查看反馈</el-button>
                  </div>
                  <!-- 教师操作 -->
                  <div v-else-if="isTeacher">
                    <el-button
                        v-if="scope.row.status === '审核通过' || scope.row.status === '已发布' || scope.row.status === '反馈修改'"
                        type="success"
                        size="small"
                        @click="handleApprove(scope.row, '确认无误')"
                    >确认无误</el-button>

                    <el-button
                        v-if="scope.row.status === '审核通过' || scope.row.status === '已发布' || scope.row.status === '反馈修改'"
                        type="warning"
                        size="small"
                        @click="handleFeedback(scope.row)"
                    >反馈修改</el-button>
                  </div>
                  <!--              <div>
                                  <el-button
                                      type="success"
                                      :icon="Check"
                                      size="small"
                                      @click="handleApprove(scope.row,'通过')"
                                      v-if="scope.row.status==='未审核'"
                                      v-permission="'sys:postgraduate:approve1'"
                                  >审核通过
                                  </el-button>
                                </div>
                                <div>
                                  <el-button
                                      type="success"
                                      :icon="Check"
                                      size="small"
                                      @click="handleApprove(scope.row,'确认无误')"
                                      v-if="scope.row.status==='审核通过' && isTeacher"
                                      v-permission="'sys:postgraduate:approve2'"
                                  >确认无误
                                  </el-button>
                                </div>-->
                  <div v-permission="'sys:postgraduate:delete'">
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
