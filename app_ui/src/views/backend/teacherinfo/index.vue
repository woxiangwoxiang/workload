<script setup >
import {computed, onMounted, reactive, ref, watch} from 'vue'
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
  //定义查询值
          //   nameList
          const  name=ref('')
          //   departmentList
          const  department=ref('')
          //   evaluationtypeList
          const  evaluationtype=ref('')
          //   positionlevelList
          const  positionlevel=ref('')
          //   evaluationmonthList
          const  evaluationmonth=ref('')
          //   yearidList
          const  yearid=ref('')
  // 表单数据定义
  const form = reactive({
                  id: undefined,
                  name: undefined,
                  employeeid: undefined,
                  department: undefined,
                  evaluationtype: undefined,
                  positionlevel: undefined,
                  teachingstandard: 0,
                  researchstandard: 0,
                  msstandard: 0,
                  evaluationmonth: 0,
                  teachingpoints: 0,
                  researchpoints: 0,
                  mspoints: 0,
                  excesspoints: 0,
                  compensation: 0,
                  yearid: undefined,
                  employid: undefined,
                  remarks: undefined,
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

                          employeeid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          evaluationtype: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          positionlevel: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          teachingstandard: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          researchstandard: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          msstandard: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          evaluationmonth: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          yearid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          /*employid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/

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
    const res = await request.get(`/teacherinfo/${id}`)
    Object.assign(form, res.data)

















  }
// 定义工作量基准配置
const workLoadBenchmarks = {
  '教学为主型': {
    teachingstandard: { '1-4': 420, '5-7': 380, '8-10': 350, '11-13': 330 },
    researchstandard: { '1-4': 0, '5-7': 0, '8-10': 0, '11-13': 0 },
    msstandard: { '1-4': 20, '5-7': 15, '8-10': 10, '11-13': 5 }
  },
  '教学科研型': {
    teachingstandard: { '1-4': 200, '5-7': 200, '8-10': 200, '11-13': 200 },
    researchstandard: { '1-4': 130, '5-7': 110, '8-10': 90, '11-13': 80 },
    msstandard: { '1-4': 20, '5-7': 15, '8-10': 10, '11-13': 5 }
  },
  '科研为主型': {
    teachingstandard: { '1-4': 90, '5-7': 90, '8-10': 90, '11-13': 90 },
    researchstandard: { '1-4': 200, '5-7': 175, '8-10': 155, '11-13': 145 },
    msstandard: { '1-4': 20, '5-7': 15, '8-10': 10, '11-13': 5 }
  },
  '社会服务与推广型': {
    teachingstandard: { '1-4': 90, '5-7': 90, '8-10': 90, '11-13': 90 },
    researchstandard: { '1-4': 200, '5-7': 175, '8-10': 155, '11-13': 145 },
    msstandard: { '1-4': 20, '5-7': 15, '8-10': 10, '11-13': 5 }
  },
  '研究型': {
    teachingstandard: { '1-4': 0, '5-7': 0, '8-10': 0, '11-13': 0 },
    researchstandard: { '1-4': 250, '5-7': 230, '8-10': 210, '11-13': 200 },
    msstandard: { '1-4': 20, '5-7': 15, '8-10': 10, '11-13': 5 }
  }
};

// 判断是否允许手动填写基准信息
/*const isManualInputAllowed = computed(() => {
  return form.evaluationtype === '其他' || form.positionlevel === '其他' || (form.remarks && form.remarks.trim() !== '');
});*/
// 修改判断是否允许手动填写基准信息的计算属性
const isManualInputAllowed = computed(() => {
  // 增加对新岗位类型的判断
  const specialEvaluationTypes = [
    '管理岗',
    '思政教育岗位',
    '专职党务岗位',
    '中层干部',
    '其他专业技术岗位'
  ];

  return (
      form.evaluationtype === '其他' ||
      form.positionlevel === '其他' ||
      (form.remarks && form.remarks.trim() !== '') ||
      specialEvaluationTypes.includes(form.evaluationtype)
  );
});


// 根据考核类型和X岗等级自动填充工作量基准
const autoFillWorkload = () => {

  // 如果允许手动填写，则不清空基准值，允许用户手动输入
  if (isManualInputAllowed.value) {
    return;
  }
  if (!form.evaluationtype || !form.positionlevel || !form.evaluationmonth) return;

  const evaluationType = form.evaluationtype;
  const positionLevel = form.positionlevel;
  const evaluationMonth = form.evaluationmonth;

  // 获取对应的岗位类别
  const positionRange = getPositionRange(positionLevel);

  // 计算月度系数
  const monthRatio = evaluationMonth / 12;

  // 填充教学工作量基准
  /*if (workLoadBenchmarks[evaluationType]?.teachingstandard?.[positionRange]) {
    form.teachingstandard = workLoadBenchmarks[evaluationType].teachingstandard[positionRange] * monthRatio;
  }*/
  // 添加修改后的判断条件
  if (workLoadBenchmarks[evaluationType]?.teachingstandard?.[positionRange] !== undefined &&
      workLoadBenchmarks[evaluationType]?.teachingstandard?.[positionRange] >= 0) {
    form.teachingstandard = (workLoadBenchmarks[evaluationType].teachingstandard[positionRange] * monthRatio).toFixed(2);
  }

  // 填充研究工作量基准
 /* if (workLoadBenchmarks[evaluationType]?.researchstandard?.[positionRange]) {
    form.researchstandard = workLoadBenchmarks[evaluationType].researchstandard[positionRange] * monthRatio;
  }*/
  // 修改后的判断条件
  if (workLoadBenchmarks[evaluationType]?.researchstandard?.[positionRange] !== undefined &&
      workLoadBenchmarks[evaluationType]?.researchstandard?.[positionRange] >= 0) {
    form.researchstandard = (workLoadBenchmarks[evaluationType].researchstandard[positionRange] * monthRatio).toFixed(2);
  }

  // 填充管理服务工作量基准
  /*if (workLoadBenchmarks[evaluationType]?.msstandard?.[positionRange]) {
    form.msstandard = workLoadBenchmarks[evaluationType].msstandard[positionRange] * monthRatio;
  }*/
  // 添加修改后的判断条件
  if (workLoadBenchmarks[evaluationType]?.msstandard?.[positionRange] !== undefined &&
      workLoadBenchmarks[evaluationType]?.msstandard?.[positionRange] >= 0) {
    form.msstandard = (workLoadBenchmarks[evaluationType].msstandard[positionRange] * monthRatio).toFixed(2);
  }
};
// 监听备注字段变化
watch(() => form.remarks, () => {
  autoFillWorkload();
});

// 根据X岗等级获取对应范围
const getPositionRange = (positionLevel) => {
  if (positionLevel.startsWith('X') && positionLevel.length <= 3) {
    const levelNum = parseInt(positionLevel.substring(1));
    if (levelNum >= 1 && levelNum <= 4) return '1-4';
    if (levelNum >= 5 && levelNum <= 7) return '5-7';
    if (levelNum >= 8 && levelNum <= 10) return '8-10';
    if (levelNum >= 11 && levelNum <= 13) return '11-13';
  }
  return '其他';
};

// 监听考核类型、X岗等级和考核月份的变化
watch([() => form.evaluationtype, () => form.positionlevel, () => form.evaluationmonth], () => {
  autoFillWorkload();
});
  // 定义响应式数据
  const nickname = ref('');
  const roles = ref([]);

  // 获取用户信息和角色列表
  const fetchAuthInfo = async () => {
    try {
      const res = await request.get('/teacherinfo/authInfo');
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
// 是否为 user1 角色
const isUser1 = computed(() => roles.value.includes('user1'))
// 是否为 user1 角色
const isUser2 = computed(() => roles.value.includes('user2'))
// 是否为 user1 角色
const isUser3 = computed(() => roles.value.includes('user3'))

  // 单个删除方法
  const handleDel = async (id) => {
    await request.delete(`/teacherinfo/${id}`)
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
    await request.delete(`/teacherinfo/batch/${ids}`)
    ElMessage({
      showClose: true,
      message: '批量删除成功',
      type: 'success'
    })
    await load()
  }

  // 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
  const load = async () => {
    const res = await request.get('/teacherinfo/page', {
      params: {

        pageNum: pageNum.value,
        pageSize: pageSize.value,
    name:name.value,
    department:department.value,
    evaluationtype:evaluationtype.value,
    positionlevel:positionlevel.value,
    evaluationmonth:evaluationmonth.value,
    yearid:yearid.value,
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
        department.value=''
        evaluationtype.value=''
        positionlevel.value=''
        evaluationmonth.value=''
        yearid.value=''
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
          url: form.id ? `/teacherinfo/${form.id}` : '/teacherinfo',
          data: form
        })
        // 如果保存成功，则同步到科研工作量汇总数据库
          // 同步数据到科研工作量汇总表
         /* await syncToResearchSummary(form);*/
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
// 同步教师信息到科研工作量汇总数据库
// 同步教师信息到科研工作量汇总数据库
/*const syncToResearchSummary = async (teacherInfo) => {
  try {
    const summaryData = {
      name: teacherInfo.name,
      employeeid: teacherInfo.employeeid,
      department: teacherInfo.department,
      nowyear: teacherInfo.yearid
    };

    // 如果是更新操作，需要传递ID；如果是新增操作则不需要
   /!* if (teacherInfo.id) {
      // 先查找对应的科研工作量汇总记录
      const res = await request.get('/kysummary/list', {
        params: {
          employeeid: teacherInfo.employeeid,
          nowyear: teacherInfo.yearid
        }
      });

      if (res.data && res.data.length > 0) {
        // 更新现有的科研工作量汇总记录
        await request({
          method: 'put',
          url: `/kysummary/${res.data[0].id}`,
          data: {...summaryData, id: res.data[0].id}
        });
      } else {
        // 如果没有找到对应记录，则创建新记录
        await request({
          method: 'post',
          url: '/kysummary',
          data: summaryData
        });
      }
    } else {
      // 新增操作
      await request({
        method: 'post',
        url: '/kysummary',
        data: summaryData
      });
    }*!/
    // 新增操作
    await request({
      method: 'post',
      url: '/kysummary',
      data: summaryData
    });
  } catch (error) {
    console.error('同步到科研工作量汇总数据库失败:', error);
    ElMessage.error('同步到科研工作量汇总数据库失败: ' + error.message);
  }
}*/

/*const syncToResearchSummary = async (teacherInfo) => {
  try {
    const summaryData = {
      name: teacherInfo.name,
      employeeid: teacherInfo.employeeid,
      department: teacherInfo.department,
      nowyear: teacherInfo.yearid
    };

    // 这里需要根据实际API路径调整URL
    await request({
      method: 'post',
      url: '/kysummary', // 请替换为实际的API路径
      data: summaryData
    });
    /!*await request({
      method: form.id ? 'put' : 'post',
      url: form.id ? `/kysummary/${form.id}` : '/kysummary',
      data: summaryData
    })*!/
  } catch (error) {
    console.error('同步到科研工作量汇总数据库失败:', error);
    // 可以选择是否提示用户同步失败
  }
}*/
  // 批量导入读数据写到后端数据库中
 /* const beforeBatchUpload = async (file) => {
    let fd = new FormData()
    fd.append('file', file)
    await request.post('/teacherinfo/batch/upload', fd, {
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
  }*/
// 批量导入读数据写到后端数据库中
const beforeBatchUpload = async (file) => {
  let fd = new FormData()
  fd.append('file', file)

  try {
    const res = await request.post('/teacherinfo/batch/upload', fd, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (res.code === 200) {
      ElMessage({
        showClose: true,
        message: '上传成功',
        type: 'success'
      })
      // 批量导入成功后，同步数据到科研工作量汇总表
      /*await syncBatchToResearchSummary();*/
    } else {
      ElMessage({
        showClose: true,
        message: '上传失败：' + res.msg,
        type: 'error'
      })
    }
  } catch (error) {
    ElMessage({
      showClose: true,
      message: '上传出错，请检查文件格式或联系管理员',
      type: 'error'
    })
    console.error(error)
  }

  await load()
}
// 同步批量导入的教师信息到科研工作量汇总数据库
/*const syncBatchToResearchSummary = async () => {
  try {
    // 调用后端接口进行批量同步
    await request({
      method: 'post',
      url: '/kysummary/sync/batch' // 请替换为实际的API路径
    });
  } catch (error) {
    console.error('批量同步到科研工作量汇总数据库失败:', error);
  }
}*/

  // 批量导出方法
  const handleBatchExport = async () => {
    const ids = multipleSelection.value.map((row) => row.id)
    const res = await request(
        {
          url: `/teacherinfo/batch/export/${ids}`,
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
        const res = await request.get(`/teacherinfo/${id}`)
        // 将获取到的数据作为请求体发送，触发后端重新计算绩点
        await request.put(`/teacherinfo/${id}`, res.data)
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
        message: '批量更新绩点失败: ' + (error.message || '请检查各系统年度汇总数据是否存在'),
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
                        employeeid: undefined,
                        department: undefined,
                        evaluationtype: undefined,
                        positionlevel: undefined,
                        teachingstandard: 0,
                        researchstandard: 0,
                        msstandard: 0,
                        evaluationmonth: 0,
                        teachingpoints: 0,
                        researchpoints: 0,
                        mspoints: 0,
                        excesspoints: 0,
                        compensation: 0,
                        yearid: undefined,
                        employid: undefined,
          remarks: undefined,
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
        label-width="150px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="!(isUser || isAdmin)"
    >

      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" placeholder="请输入姓名"/>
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

      <el-form-item label="考核类型" prop="evaluationtype">
        <el-select v-model="form.evaluationtype" clearable filterable placeholder="请选择考核类型" @change="autoFillWorkload">
          <el-option label="教学为主型" value="教学为主型"></el-option>
          <el-option label="教学科研型" value="教学科研型"></el-option>
          <el-option label="科研为主型" value="科研为主型"></el-option>
          <el-option label="社会服务与推广型" value="社会服务与推广型"></el-option>
          <el-option label="研究型" value="研究型"></el-option>
          <el-option label="管理岗" value="管理岗"></el-option>
          <el-option label="思政教育岗位" value="思政教育岗位"></el-option>
          <el-option label="专职党务岗位" value="专职党务岗位"></el-option>
          <el-option label="中层干部" value="中层干部"></el-option>
          <el-option label="其他专业技术岗位" value="其他专业技术岗位"></el-option>
          <el-option label="其他" value="其他"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="X岗等级" prop="positionlevel">
        <el-select v-model="form.positionlevel" clearable filterable placeholder="请选择X岗等级" @change="autoFillWorkload">
          <el-option label="X1" value="X1"></el-option>
          <el-option label="X2" value="X2"></el-option>
          <el-option label="X3" value="X3"></el-option>
          <el-option label="X4" value="X4"></el-option>
          <el-option label="X5" value="X5"></el-option>
          <el-option label="X6" value="X6"></el-option>
          <el-option label="X7" value="X7"></el-option>
          <el-option label="X8" value="X8"></el-option>
          <el-option label="X9" value="X9"></el-option>
          <el-option label="X10" value="X10"></el-option>
          <el-option label="X11" value="X11"></el-option>
          <el-option label="X12" value="X12"></el-option>
          <el-option label="X13" value="X13"></el-option>
          <el-option label="其他" value="其他"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="考核月份" prop="evaluationmonth">
        <el-input-number :min="0" :max="12" v-model="form.evaluationmonth"/>
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    请先填写考核类型和X岗位等级，系统会自动填写教学工作量基准、研究工作量基准、管理服务工作量基准。
        </span>
      </el-form-item>

      <el-form-item label="教学工作量基准" prop="teachingstandard">
        <el-input-number :min="0" :step="0.01" v-model="form.teachingstandard" :disabled="!isManualInputAllowed"/>
      </el-form-item>

      <el-form-item label="研究工作量基准" prop="researchstandard">
        <el-input-number :min="0" :step="0.01" v-model="form.researchstandard" :disabled="!isManualInputAllowed"/>
      </el-form-item>

      <el-form-item label="管理服务工作量基准" prop="msstandard">
        <el-input-number :min="0" :step="0.01" v-model="form.msstandard" :disabled="!isManualInputAllowed"/>
      </el-form-item>


      <el-form-item label="统计年份" prop="yearid">
        <el-date-picker
            v-model="form.yearid"
            type="year"
            value-format="YYYY"
            placeholder="请选择统计年份"
            size="default"      style="width: 160px;"
        ></el-date-picker>
      </el-form-item>

      <el-form-item label="职称" prop="employid">
        <el-input v-model="form.employid" placeholder="请输入职称"/>
      </el-form-item>

      <el-form-item label="年度教学绩点" prop="teachingpoints">
        <el-input-number :min="0" :step="0.01" v-model="form.teachingpoints"/>
      </el-form-item>

      <el-form-item label="年度研究绩点" prop="researchpoints">
        <el-input-number :min="0" :step="0.01" v-model="form.researchpoints"/>
      </el-form-item>

      <el-form-item label="年度管理服务绩点" prop="mspoints">
        <el-input-number :min="0" :step="0.01" v-model="form.mspoints"/>
      </el-form-item>

      <el-form-item label="合计超工作量绩点" prop="excesspoints">
        <el-input-number :min="0" :step="0.01" v-model="form.excesspoints"/>
      </el-form-item>

      <el-form-item label="合计酬金" prop="compensation">
        <el-input-number :min="0" :step="0.01" v-model="form.compensation"/>
      </el-form-item>


      <el-form-item label="特殊工作量基准备注" prop="remarks">
        <el-input type="textarea" :rows="3" v-model="form.remarks"/>
      </el-form-item>

      <!--                  <el-form-item label="统计年份" prop="yearid">
                          <el-date-picker
                              v-model="form.yearid"
                              type="date"
                              value-format="YYYY"
                              placeholder="请选择统计年份"
                              size="default"
                          />
                        </el-form-item>-->



    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button  v-if="isUser || isAdmin" type="primary" @click="handleSubmitForm(ruleFormRef)"> 提交 </el-button>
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


                        <el-form-item label-width="5px">
                          <el-input v-model="name" placeholder="输入姓名"/>
                        </el-form-item>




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
              <!--                          <el-input v-model="evaluationtype" placeholder="输入考核类型"/>-->
              <el-select v-model="evaluationtype" clearable filterable placeholder="请选择考核类型"  @change="load">
                <el-option label="教学为主型" value="教学为主型" style="font-weight: bold"></el-option>
                <el-option label="教学科研型" value="教学科研型" style="font-weight: bold"></el-option>
                <el-option label="科研为主型" value="科研为主型" style="font-weight: bold"></el-option>
                <el-option label="社会服务与推广型" value="社会服务与推广型" style="font-weight: bold"></el-option>
                <el-option label="研究型" value="研究型" style="font-weight: bold"></el-option>
                <el-option label="管理岗" value="管理岗" style="font-weight: bold"></el-option>
                <el-option label="思政教育岗位" value="思政教育岗位" style="font-weight: bold"></el-option>
                <el-option label="专职党务岗位" value="专职党务岗位" style="font-weight: bold"></el-option>
                <el-option label="中层干部" value="中层干部" style="font-weight: bold"></el-option>
                <el-option label="其他专业技术岗位" value="其他专业技术岗位" style="font-weight: bold"></el-option>
                <el-option label="其他" value="其他" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>




            <el-form-item label-width="5px">
              <!--                          <el-input v-model="positionlevel" placeholder="输入X岗等级"/>-->
              <el-select v-model="positionlevel" clearable filterable placeholder="请选择X岗等级"  @change="load">
                <el-option label="X1" value="X1" style="font-weight: bold"></el-option>
                <el-option label="X2" value="X2" style="font-weight: bold"></el-option>
                <el-option label="X3" value="X3" style="font-weight: bold"></el-option>
                <el-option label="X4" value="X4" style="font-weight: bold"></el-option>
                <el-option label="X5" value="X5" style="font-weight: bold"></el-option>
                <el-option label="X6" value="X6" style="font-weight: bold"></el-option>
                <el-option label="X7" value="X7" style="font-weight: bold"></el-option>
                <el-option label="X8" value="X8" style="font-weight: bold"></el-option>
                <el-option label="X9" value="X9" style="font-weight: bold"></el-option>
                <el-option label="X10" value="X10" style="font-weight: bold"></el-option>
                <el-option label="X11" value="X11" style="font-weight: bold"></el-option>
                <el-option label="X12" value="X12" style="font-weight: bold"></el-option>
                <el-option label="X13" value="X13" style="font-weight: bold"></el-option>
                <el-option label="其他" value="其他" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="evaluationmonth" placeholder="输入考核月份"/>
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
      <div v-permission="'sys:teacherinfo:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:teacherinfo:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:teacherinfo:batch:delete'">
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

      <div v-permission="'sys:teacherinfo:batch:export'">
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
      <div v-permission="'sys:teacherinfo:batch:update'">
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
<!--      <el-scrollbar>
        <div class="table-wrapper">-->
      <el-table
          :data="tableData"
          style="width: 100%; max-width: 2000px;"
          :header-cell-style="{ background: '#cceec8', color: '#666063' }"
          @selection-change="handleSelectionChange"
          stripe
          border
          highlight-current-row
          :default-sort="{prop: 'yearid', order: 'descending'}"
          >
        <el-table-column type="selection" fixed="left" width="55"/>
        <el-table-column type="index"  fixed="left" label="序号" align="center"  width="70"/>
        <el-table-column prop="yearid" fixed="left" label="统计年份" sortable :sort-orders="['descending', 'ascending']" align="center" width="120"/>
        <el-table-column prop="name" fixed="left" label="姓名" align="center"  width="70"/>
        <el-table-column prop="employeeid" fixed="left" label="工号" align="center"  width="120"/>
        <el-table-column prop="department" fixed="left" label="归属部门" align="center"  width="90"/>
        <el-table-column prop="evaluationtype" label="考核类型" align="center"  width="100"/>
        <el-table-column prop="positionlevel" label="X岗等级" align="center"  width="90"/>
        <el-table-column prop="employid" label="职称" align="center" width="90"/>
        <el-table-column prop="teachingstandard" label="教学工作量基准"  align="center" width="125"/>
        <el-table-column prop="researchstandard" label="研究工作量基准"  align="center" width="130"/>
        <el-table-column prop="msstandard" label="管理服务工作量基准"  align="center" width="160"/>
        <el-table-column prop="evaluationmonth" label="考核月份"  align="center" width="90"/>
        <el-table-column prop="teachingpoints" label="年度教学绩点"  align="center" width="120"/>
        <el-table-column prop="researchpoints" label="年度研究绩点"  align="center" width="120"/>
        <el-table-column prop="mspoints" label="年度管理服务绩点"  align="center" width="150"/>
        <el-table-column prop="excesspoints" label="合计超工作量绩点"  align="center" width="150"/>
        <el-table-column prop="compensation" label="合计酬金"  align="center" width="100"/>
        <el-table-column prop="remarks"  label="特殊工作量基准备注"  align="center" width="100"/>

        <el-table-column label="操作" align="center" width="240">
          <template #default="scope">
            <div class="page-table-editout--layout">
              <div v-permission="'sys:teacherinfo:update'">
                <el-button
                    type="primary"
                    :icon="Edit"
                    size="small"
                    @click="handleUpdate(scope.row.id)"
                >{{ (isUser || isAdmin) ? '编辑' : '查看' }}
                </el-button>
              </div>
              <div v-permission="'sys:teacherinfo:delete'">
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
<!--        </div>
      </el-scrollbar>-->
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
