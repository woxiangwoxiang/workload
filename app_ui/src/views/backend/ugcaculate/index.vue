<script setup >
import {computed, reactive, ref} from 'vue'
import {
  Check,
  CircleCloseFilled, Close,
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
//   teachersnameList
const  teachersname=ref('')
//   departmentList
const  department=ref('')
//   courseidList
const  courseid=ref('')
//   statusList
const  status=ref('')
//   statusList
const  classname=ref('')
// 表单数据定义
const form = reactive({
  id: undefined,
  academicyear: undefined,
  semester: undefined,
  teachersname: undefined,
  department: undefined,
  classname: undefined,
  classcomposition: undefined,
  totaltheoryhours: 0,
  studentnumber:0,
  regularstudents:0,
  internationalstudents:0,
  studentcoefficient: 0,
  coursecoefficient: 0,
  correctioncoefficient: 0,
  workload: 0,
  remarks: undefined,
  courseid: undefined,
  status:'待发布',
  statusid: 0,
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

  teachersname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  classname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  classcomposition: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  totaltheoryhours: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

  studentnumber: [{required: true, message: '必选项不能为空', trigger: 'change'}],
  regularstudents: [{required: true, message: '必选项不能为空', trigger: 'change'}],
  internationalstudents: [{required: true, message: '必选项不能为空', trigger: 'change'}],
  courseid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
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
  const res = await request.get(`/ugcaculate/${id}`)
  Object.assign(form, res.data)


















}

/*// 审核处理方法
const handleApprove = async (row, action) => {
  let status = '';
  if (action === '通过') {
    status = '审核通过';
  } else if (action === '确认无误') {
    status = '确认无误';
  }

  try {
    const res = await request.put(`/ugcaculate/${row.id}`, {
      ...row,
      status: status
    });

    if (res.code === 200) {
      ElMessage({
        showClose: true,
        message: '操作成功',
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
}*/

const rolePerms = ref([])

const loadRolePerms = async () => {
  try {
    const res = await request.get('/ugcaculate/authInfo')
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



const handleCalculate = async (row) => {
  // 类型转换
  let regularstudents = Number(row.regularstudents) || 0;
  let internationalstudents = Number(row.internationalstudents) || 0;
  let studentnumber = Number(row.studentnumber) || 0;
  const totaltheoryhours = Number(row.totaltheoryhours) || 0;
  let correctioncoefficient = Number(row.correctioncoefficient) || 1;

  // 检查普通学生数和留学生数是否同时大于零
  if (regularstudents > 0 && internationalstudents > 0) {
    ElMessage({
      showClose: true,
      message: '计算错误：普通学生数和留学生数不可同时大于零,请分开计算!',
      type: 'error'
    });
    return;
  }

  let studentcoefficient = 0;
  let coursecoefficient;

  const composition = row.classcomposition?.toLowerCase() || '';
  const name = row.classname?.toLowerCase() || '';
  const remarks = row.remarks?.toLowerCase() || ''; // 获取备注字段
  const courseid = row.courseid?.toLowerCase() || '';//获取courseid


  // 计算人数系数
  // 如果备注包含“双语”字样
  if (remarks.includes('双语')) {
    // 课程系数由用户自行填写
    coursecoefficient = row.coursecoefficient || 1;
    // 双语人数系数不分学期0.7 + (人数 / 30) * 0.3
    if (internationalstudents > 0) {
      studentcoefficient = 0.7 + (internationalstudents / 30) * 0.3;
    } else if (regularstudents > 0) {
      studentcoefficient = 0.7 + (regularstudents / 30) * 0.3;
    }
  }else{
    // 留学生汉语授课两种计算公式
    if (composition.includes('留学生汉语授课')) {
      if (regularstudents > 0) {
        studentcoefficient = 0.7 + (regularstudents / 30) * 0.3;
      } else if (internationalstudents > 0) {
        studentcoefficient = 0.01 * internationalstudents;
      }
    }
    else if (((composition.includes('留学生') && !composition.includes('汉语授课')))||(remarks.includes('留学生班'))) {
      if (internationalstudents > 0) {
        studentcoefficient = 0.3 + (internationalstudents / 30) * 0.7;
      } else if (regularstudents > 0) {
        studentcoefficient = 0.01 * regularstudents;//留学生班可能会有中国插班生
      }
    }
    else if(remarks.includes('插班留学生'))
    {
      studentcoefficient = 0.01 * internationalstudents;
    }
    else if (name.includes('设计') && courseid.includes('实践环节')) {
      if (studentnumber < 30) {
        studentnumber = 30
      }
      studentcoefficient = studentnumber / 30;
    }
    else if (remarks.includes('理论') && courseid.includes('实践环节')) {
      studentcoefficient = 0.7 + (regularstudents / 30) * 0.3;
    }
    else if ((remarks.includes('实践')||(name.includes('实践'))) && courseid.includes('实践环节')) {
      if (studentnumber < 30) {
        studentnumber = 30
      }
      studentcoefficient = studentnumber / 30;
    }
    else {
      studentcoefficient = 0.7 + (regularstudents / 30) * 0.3;
    }



    /*// 设置课程系数
    if(!isCourseCoefficientEditable) {
      if ((composition.includes('健行')) || (name.includes('健行'))) {
        coursecoefficient = 2;
      } else if (composition.includes('双语')) {
        coursecoefficient = 1.5;
      } else if (composition.includes('留学生汉语授课')) {
        if (regularstudents > 0) {
          coursecoefficient = 1;
        } else if (internationalstudents > 0) {
          coursecoefficient = 1.5;
        }
      } else if (composition.includes('留学生') && !composition.includes('汉语授课')) {
        if (internationalstudents > 0) {
          coursecoefficient = 3;
        } else if (regularstudents > 0) {
          coursecoefficient = 1;
        }
      } else {
        coursecoefficient = 1;
      }
      isCourseCoefficientEditable = 1;
    }
    else if(isCourseCoefficientEditable) {
    // 课程系数由用户自行填写
    coursecoefficient = row.coursecoefficient || 1;
    console.log(coursecoefficient)
      console.log(isCourseCoefficientEditable)
  }*/
    // 课程系数计算逻辑：优先使用用户输入的值，否则按公式计算
    if (row.coursecoefficient !== null && row.coursecoefficient !== undefined && row.coursecoefficient !== '') {
      // 用户已输入课程系数，直接使用
      coursecoefficient = Number(row.coursecoefficient);
    } else {
      // 用户未输入课程系数，按公式计算
      if ((composition.includes('健行')) || (name.includes('健行'))) {
        coursecoefficient = 2;
      } else if (composition.includes('双语')) {
        coursecoefficient = 1.5;
      } else if (composition.includes('留学生汉语授课')) {
        if (regularstudents > 0) {
          coursecoefficient = 1;
        } else if (internationalstudents > 0) {
          coursecoefficient = 1.5;
        }
      } else if (((composition.includes('留学生')) || (composition.includes('留学生英文授课'))) && !composition.includes('汉语授课')) {
        if (internationalstudents > 0) {
          coursecoefficient = 3;
        } else if (regularstudents > 0) {
          coursecoefficient = 1;
        }
      }
      else if (name.includes('设计') || courseid.includes('实践环节')) {
        coursecoefficient = 0.8;
        /*if (studentnumber < 30) {
          studentnumber = 30
        }
        studentcoefficient = studentnumber / 30;*/
      }
      else {
        coursecoefficient = 1;
      }
    }
  }

//设置修正系数
  /*correctioncoefficient = row.correctioncoefficient || 1;*/
  // 设置修正系数，保留三位小数
  correctioncoefficient = Number((row.correctioncoefficient || 1).toFixed(3));
  // 设置工作量
  let workload = 0;
  //特殊处理
  if(courseid.includes('专业课'))
  {
    if(((studentnumber <= 90)) && (coursecoefficient <1.2))
    {
      coursecoefficient = 1.2;
    }
    else if(((studentnumber > 90)) && (coursecoefficient <1.1))
    {
      coursecoefficient = 1.1;
    }

    if(composition.includes('补修') || composition.includes('重修'))
    {
      //studentcoefficient = 1//有待商榷
      if(studentnumber < 30) {
        studentnumber = 30
        studentcoefficient = 0.7 + (studentnumber / 30) * 0.3;
      }
      else{
        studentcoefficient = 0.7 + (studentnumber / 30) * 0.3;
      }
    }
    if(((remarks.includes('新开专业课')) && (courseid.includes('专业课'))) || (remarks.includes('满意度')))
    {
      // 课程系数由用户自行填写
      coursecoefficient = row.coursecoefficient || 1;
    }
    // 处理不足一个班的人数系数
    if(studentnumber < 30)
    {
      studentcoefficient = 1
    }
  }


  if ((name.includes('实践') ||name.includes('设计') || remarks.includes('实践')) && (courseid.includes('实践环节'))) {
    workload = totaltheoryhours * studentcoefficient * coursecoefficient * correctioncoefficient * 16;
  } else {
    workload = totaltheoryhours * studentcoefficient * coursecoefficient * correctioncoefficient;
  }
  //如果表单字段statusid状态值为1的话 工作当量需要乘以0.97 状态值为0的话工作当量手动填写
// 根据 statusid 状态调整工作量
  if (row.statusid === 1) {
    // 如果 statusid 状态值为 1，工作当量需要乘以 0.97
    workload = workload * 0.97;
  }
  //如果 statusid 为 0
  if (row.statusid === 0) {
    if ((name.includes('实践') ||name.includes('设计') || remarks.includes('实践')) && (courseid.includes('实践环节'))) {
      workload = totaltheoryhours * studentcoefficient * coursecoefficient * correctioncoefficient * 16;
    } else {
      workload = totaltheoryhours * studentcoefficient * coursecoefficient * correctioncoefficient;
    }
    if(remarks.includes('先修课程'))
    {
      workload = row.workload;
    }

  }



  // 更新 row
  Object.assign(row, {
    studentcoefficient: studentcoefficient,
    coursecoefficient: coursecoefficient,
    /*correctioncoefficient: correctioncoefficient,*/
    correctioncoefficient: Number(correctioncoefficient.toFixed(3)),
    workload: workload.toFixed(2)
  });
  /*  Object.assign(row, {
      studentcoefficient: studentcoefficient.toFixed(2),
      coursecoefficient: coursecoefficient.toFixed(2),
      correctioncoefficient: correctioncoefficient.toFixed(2),
      workload: workload.toFixed(2)
    });*/

  // 可选：提交更新到后端
  await request.put(`/ugcaculate/${row.id}`, row);

  ElMessage({
    showClose: true,
    message: '计算完成并已更新',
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
    const res = await request.put(`/ugcaculate/${row.id}`, {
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
    const res = await request.put(`/ugcaculate/${row.id}`, {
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
  if (ids.length === 0) {
    ElMessage({
      showClose: true,
      message: '请先选择需要计算的记录',
      type: 'warning'
    });
    return;
  }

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
    await request.put(`/ugcaculate/${row.id}`, {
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
  await request.delete(`/ugcaculate/${id}`)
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
  await request.delete(`/ugcaculate/batch/${ids}`)
  ElMessage({
    showClose: true,
    message: '批量删除成功',
    type: 'success'
  })
  await load()
}

// 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
const load = async () => {
  const res = await request.get('/ugcaculate/page', {
    params: {

      pageNum: pageNum.value,
      pageSize: pageSize.value,
      academicyear:academicyear.value,
      teachersname:teachersname.value,
      department:department.value,
      courseid:courseid.value,
      status:status.value,
      classname:classname.value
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
  teachersname.value=''
  department.value=''
  courseid.value=''
  status.value=''
  classname.value=''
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
        url: form.id ? `/ugcaculate/${form.id}` : '/ugcaculate',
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
// 处理是否划拨绩点状态改变
const handleStatusIdChange = async (row) => {
  try {
    // 发送请求更新数据库中的状态
    await request.put(`/ugcaculate/${row.id}`, {
      ...row,
      statusid: row.statusid
    });

    ElMessage({
      showClose: true,
      message: '状态更新成功',
      type: 'success'
    });

    // 重新加载数据
    await load();
  } catch (error) {
    // 如果更新失败，恢复原状态
    row.statusid = row.statusid === 1 ? 0 : 1;
    ElMessage({
      showClose: true,
      message: '状态更新失败',
      type: 'error'
    });
  }
};

// 批量导入读数据写到后端数据库中
const beforeBatchUpload = async (file) => {
  let fd = new FormData()
  fd.append('file', file)
  await request.post('/ugcaculate/batch/upload', fd, {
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
        url: `/ugcaculate/batch/export/${ids}`,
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
        teachersname: undefined,
        department: undefined,
        classname: undefined,
        classcomposition: undefined,
        totaltheoryhours: undefined,
        studentnumber:0,
        regularstudents:0,
        internationalstudents:0,
        studentcoefficient: undefined,
        coursecoefficient: undefined,
        correctioncoefficient: undefined,
        workload: undefined,
        remarks: undefined,
        courseid: undefined,
        status:'待发布',
        statusid: 0,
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

      <!--                      <el-form-item label="主讲教师姓名" prop="teachersname">
                              <el-select v-model="form.teachersname" clearable filterable placeholder="请选择主讲教师姓名">
                                <el-option
                                    v-for="(item,index) in teacherinfoList"
                                    :label="item.name"
                                    :value="item.name"
                                    :key="index.toString()"
                                ></el-option>
                              </el-select>
                            </el-form-item>-->
      <el-form-item label="主讲教师姓名" prop="teachersname">
        <el-select v-model="form.teachersname" clearable filterable placeholder="请选择主讲教师姓名">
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
        <el-input v-model="form.classname" type="textarea" rows="3" placeholder="请填写教学班名称"/>
      </el-form-item>

      <el-form-item label="所属课程分类" prop="courseid">
        <el-select v-model="form.courseid" placeholder="请选择所属课程分类">
          <el-option label="公共课" value="公共课"></el-option>
          <el-option label="专业课" value="专业课"></el-option>
          <el-option label="实践环节" value="实践环节"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="教学班组成" prop="classcomposition">
        <el-input v-model="form.classcomposition" type="textarea" rows="3" placeholder="请填写教学班组成"/>
      </el-form-item>

      <el-form-item label="理论总学时" prop="totaltheoryhours">
        <el-input-number :min="0" :step="0.01" v-model="form.totaltheoryhours"/>
      </el-form-item>

      <el-form-item label="学生人数" prop="studentnumber">
        <el-input-number :min="0" :step="1" v-model="form.studentnumber"/>
      </el-form-item>
      <el-form-item label="普通人数" prop="regularstudents">
        <el-input-number :min="0" :step="1" v-model="form.regularstudents"/>
      </el-form-item>
      <el-form-item label="留学生数" prop="internationalstudents">
        <el-input-number :min="0"  :step="1" v-model="form.internationalstudents"/>
      </el-form-item>
      <el-form-item label="人数系数" prop="studentcoefficient">
        <el-input v-model="form.studentcoefficient"/>
      </el-form-item>

      <el-form-item label="课程系数" prop="coursecoefficient">
        <el-input v-model="form.coursecoefficient"/>
        <span style="color: red; margin-left: 10px;">
                        课程系数视情况而定，默认由公式计算，如需修改请手动填写。
                        </span>
        <!-- 动态提示信息 -->
        <span v-if="form.remarks && form.remarks.includes('双语')" style="color: red; margin-left: 10px;">
                                        备注含“双语”，课程系数需手动填写！
                        </span>
        <span v-if="form.remarks && form.remarks.includes('新开专业课')" style="color: red; margin-left: 10px;">
                                        学院新开专业课工作量可乘以1.2计算，课程系数需手动填写！
                        </span>
        <span v-if="form.remarks && form.remarks.includes('满意度')" style="color: red; margin-left: 10px;">
                          学生满意度评价进入全校排名后10%，或被校、院教学督导组一次预警，或被督导组两次反馈提醒，则所在学期此课程不再乘该系数。
                        </span>
      </el-form-item>

      <el-form-item label="修正系数" prop="correctioncoefficient">
        <el-input v-model="form.correctioncoefficient"/>
        <span style="color: red; margin-left: 10px;">
                        修正系数视每学期申请情况定，默认为1，如需修改请手动填写。
                        </span>
      </el-form-item>

      <el-form-item label="工作当量" prop="workload">
        <el-input v-model="form.workload"/>
      </el-form-item>


      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" type="textarea" rows="3" placeholder="请输入备注"/>
      </el-form-item>
      <!--      <el-form-item label="监考绩点扣除" prop="statusid">
              <el-input v-model="form.statusid" :disabled/>
            </el-form-item>-->

      <el-form-item label="审核时间" prop="updateTime">
        <el-input v-model="form.updateTime" :disabled/>
      </el-form-item>


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button type="primary" v-if="!isTeacher" @click="handleSubmitForm(ruleFormRef)"> 提交</el-button>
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

            <el-form-item label-width="5px">
              <el-input v-model="classname" placeholder="输入教学班名称"/>
            </el-form-item>



            <!--                          <el-form-item label-width="5px">
                                        <el-select v-model="teachersname"  placeholder="请选择主讲教师姓名" @change="load">
                                          <el-option
                                              v-for="(item,index) in teacherinfoList"
                                              :label="item.name"
                                              :value="item.name"
                                              :key="index.toString()"
                                          ></el-option>
                                        </el-select>
                                      </el-form-item>-->
            <el-form-item label-width="5px">
              <el-select v-model="teachersname" placeholder="请选择主讲教师姓名" clearable filterable @change="load">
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
              <el-select v-model="courseid" placeholder="请选择所属课程分类" @change="load">
                <el-option label="公共课" value="公共课" style="font-weight: bold"></el-option>
                <el-option label="专业课" value="专业课" style="font-weight: bold"></el-option>
                <el-option label="实践环节" value="实践环节" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label-width="5px">
              <el-radio-group v-model="status" size="large" fill="#6cf" @change="load">
                <el-radio-button label="待发布" value="待发布"/>
                <el-radio-button label="审核通过" value="审核通过"/>
                <el-radio-button label="确认无误" value="确认无误"/>
                <el-radio-button label="反馈修改" value="反馈修改"/>
              </el-radio-group>
            </el-form-item>


            <!--                        <el-form-item label-width="5px">
                                      <el-radio-group v-model="status" size="large" fill="#6cf" @change="load">
                                        <el-radio-button label="待发布" value="待发布" />
                                        <el-radio-button label="审核通过" value="审核通过" />
                                        <el-radio-button label="确认无误" value="确认无误" />
                                      </el-radio-group>
                                    </el-form-item>-->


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
      <div v-permission="'sys:ugcaculate:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:ugcaculate:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:ugcaculate:batch:delete'">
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

      <div v-permission="'sys:ugcaculate:batch:export'">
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
      <div v-permission="'sys:ugcaculate:batch:calculate'">
        <el-button
            type="info"
            :icon="Check"
            :disabled="disabled"
            size="small"
            @click="handleBatchCalculate"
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
              style="width: 100%"
              :header-cell-style="{ background: '#cceec8', color: '#666063' }"
              @selection-change="handleSelectionChange"
              stripe
              border
              highlight-current-row
              :default-sort="{prop: 'yearid', order: 'descending'}"
          >
            <el-table-column type="selection" width="55"/>
            <el-table-column type="index" label="序号" align="center" width="70"/>
            <el-table-column prop="yearid" label="核算年份" sortable align="center" width="120"
                             :sort-orders="['descending', 'ascending']"/>
            <el-table-column prop="academicyear" label="学年"  align="center" width="100"/>
            <el-table-column prop="semester" label="学期" align="center" width="70"/>
            <el-table-column prop="teachersname" label="主讲教师姓名" align="center" width="110">
              <!--                  <template #default="scope">
                                  <span v-if="scope.row.teacherinfo">{{scope.row.teacherinfo.name}}</span>
                                </template>-->
            </el-table-column>
            <el-table-column prop="employeeid" label="工号" align="center" width="90"/>
            <el-table-column prop="department" label="归属部门" align="center" width="90"/>
            <el-table-column prop="classname" label="教学班名称" align="center" width="100"/>
            <el-table-column prop="classcomposition" label="教学班组成" align="center" width="120"/>
            <el-table-column prop="totaltheoryhours" label="理论总学时" align="center" width="100" show-overflow-tooltip/>
            <el-table-column prop="studentnumber" label="学生人数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="regularstudents" label="普通人数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="internationalstudents" label="留学生数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="studentcoefficient" label="人数系数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="coursecoefficient" label="课程系数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="correctioncoefficient" label="修正系数" align="center" width="90" show-overflow-tooltip/>
            <el-table-column prop="workload" label="工作当量" align="center" width="100" show-overflow-tooltip/>
            <el-table-column prop="statusid" label="监考绩点扣除" align="center" width="120" v-if="!isTeacher">
              <template #default="scope">
                <el-switch
                    v-model="scope.row.statusid"
                    :active-value="0"
                    :inactive-value="1"
                    inline-prompt
                    active-text="否"
                    inactive-text="是"
                    @click="handleStatusIdChange(scope.row)"
                    style="--el-switch-on-color: #ff4949; --el-switch-off-color: #13ce66"
                />
              </template>
            </el-table-column>

            <el-table-column prop="remarks" label="备注" align="center" width="100"/>
            <el-table-column prop="courseid" label="所属课程分类" align="center" width="110" show-overflow-tooltip/>
            <!--                <el-table-column prop="status" label="审核状态" align="center" width="110">
                              <template #default="scope">
                                <el-tag v-if="scope.row.status==='未审核'" type="danger">{{scope.row.status}}</el-tag>
                                <el-tag v-if="scope.row.status==='审核通过'" type="success">{{scope.row.status}}</el-tag>
                                <el-tag v-if="scope.row.status==='确认无误'" type="success">{{scope.row.status}}</el-tag>
                                <span v-else></span>
                              </template>
                            </el-table-column>-->
            <el-table-column prop="status" label="审核状态" align="center" width="110">
              <template #default="scope">
                <el-tag v-if="scope.row.status==='待发布'" type="info">{{ scope.row.status }}</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && isAdmin" type="success">审核通过</el-tag>
                <el-tag v-else-if="scope.row.status==='审核通过' && (isTeacher || isUser)" type="success">已发布</el-tag>
                <el-tag v-else-if="scope.row.status==='确认无误'" type="success">{{ scope.row.status }}</el-tag>
                <el-tag v-else-if="scope.row.status==='反馈修改'" type="warning">{{ scope.row.status }}</el-tag>
                <span v-else>{{ scope.row.status }}</span>
              </template>
            </el-table-column>

            <el-table-column prop="updateTime" label="审核时间" align="center" width="100"/>
            <el-table-column label="操作" align="center" width="350">
              <template #default="scope">
                <div class="page-table-editout--layout">
                  <div v-permission="'sys:ugcaculate:update'">
                    <el-button
                        type="primary"
                        :icon="Edit"
                        size="small"
                        @click="handleUpdate(scope.row.id)"
                    >{{ isTeacher ? '查看' : '编辑' }}
                    </el-button>
                  </div>
                  <div v-permission="'sys:ugcaculate:calculate'">
                    <el-button
                        type="warning"
                        :icon="Share"
                        size="small"
                        @click="handleCalculate(scope.row)"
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
                  <!--              <div>
                                  <el-button
                                      type="success"
                                      :icon="Check"
                                      size="small"
                                      @click="handleApprove(scope.row,'通过')"
                                      v-if="scope.row.status==='未审核'"
                                      v-permission="'sys:ugcaculate:approve1'"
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
                                      v-permission="'sys:ugcaculate:approve2'"
                                  >确认无误
                                  </el-button>
                                </div>-->
                  <div v-permission="'sys:ugcaculate:delete'">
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
