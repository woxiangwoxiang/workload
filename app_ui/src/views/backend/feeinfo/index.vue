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
const  teacherinfoList=ref([])
  //定义查询值
          //   nameList
          const  name=ref('')
          //   departmentList
          const  department=ref('')
          //   yearidList
          const  yearid=ref('')
  // 表单数据定义
  const form = reactive({
                  id: undefined,
                  name: undefined,
                  department: undefined,
                  quality1: 0,
                  qualityremark1: undefined,
                  quality2: 0,
                  qualityremark2: undefined,
                  interviewfee: 0,
                  supervisionfee: 0,
                  partyfee: 0,
                  teacherfee: 0,
                  otherfee1: 0,
                  otherremark1: undefined,
                  otherfee2: 0,
                  otherremark2: undefined,
                  otherfee3: 0,
                  otherremark3: undefined,
                  yearid: undefined,
                  money: 0,
    employeeid: undefined,
  })
  // 遍历多图片上传
/*// 定义所有可能的列配置
const allColumns = [
 /!* { prop: 'yearid', label: '统计年份', width: 120 },
  { prop: 'name', label: '姓名', width: 70 },
  { prop: 'department', label: '归属部门', width: 100 },*!/
  { prop: 'quality1', label: '优课优酬1', width: 100 },
  { prop: 'qualityremark1', label: '优课优酬备注1', width: 120 },
  { prop: 'quality2', label: '优课优酬2', width: 100 },
  { prop: 'qualityremark2', label: '优课优酬备注2', width: 120 },
  { prop: 'interviewfee', label: '研究生招生面试酬金', width: 160 },
  { prop: 'supervisionfee', label: '督导工作酬金', width: 110 },
  { prop: 'partyfee', label: '支部工作酬金', width: 110 },
  { prop: 'teacherfee', label: '青年教师导师酬金', width: 150 },
  { prop: 'otherfee1', label: '其他酬金1', width: 100 },
  { prop: 'otherremark1', label: '其他酬金备注1', width: 120 },
  { prop: 'otherfee2', label: '其他酬金2', width: 100 },
  { prop: 'otherremark2', label: '其他酬金备注2', width: 120 },
  { prop: 'otherfee3', label: '其他酬金3', width: 100 },
  { prop: 'otherremark3', label: '其他酬金备注3', width: 120 },
  { prop: 'money', label: '年度合计酬金', width: 110 }
];*/

// 计算需要显示的列
/*const visibleColumns = computed(() => {
  // 如果不是教师角色，显示所有列
  if (!isTeacher.value) {
    return allColumns;
  }

  // 对于教师角色，只显示有数值的列
  return allColumns.filter(column => {
    // 检查是否有任意一行数据在该列上有非空且非0的值
    return tableData.value.some(row => {
      const value = row[column.prop];
      return value !== null && value !== undefined && value !== '' && value !== 0;
    });
  });
});*/


// 计算教师应该看到的列
const teacherVisibleColumns = computed(() => {
  if (!isTeacher.value) {
    // 如果不是教师角色，返回所有列
    return [
      'name', 'department', 'quality1', 'qualityremark1', 'quality2',
      'qualityremark2', 'interviewfee', 'supervisionfee', 'partyfee', 'teacherfee',
      'otherfee1', 'otherremark1', 'otherfee2', 'otherremark2', 'otherfee3',
      'otherremark3', 'money', 'employeeid'
    ];
  }

// 如果是教师角色，根据当前表格数据计算应该显示的列
  const columnsToShow = new Set();

  // 遍历所有表格数据
  tableData.value.forEach(row => {
    // 检查各列是否有有效数值
    if (row.quality1 !== null && row.quality1 !== undefined && row.quality1 !== 0) {
      columnsToShow.add('quality1');
    }
    if (row.qualityremark1 !== null && row.qualityremark1 !== undefined && row.qualityremark1 !== '') {
      columnsToShow.add('qualityremark1');
    }

    if (row.quality2 !== null && row.quality2 !== undefined && row.quality2 !== 0) {
      columnsToShow.add('quality2');
    }
    if (row.qualityremark2 !== null && row.qualityremark2 !== undefined && row.qualityremark2 !== '') {
      columnsToShow.add('qualityremark2');
    }
    if (row.interviewfee !== null && row.interviewfee !== undefined && row.interviewfee !== 0) {
      columnsToShow.add('interviewfee');
    }
    if (row.supervisionfee !== null && row.supervisionfee !== undefined && row.supervisionfee !== 0) {
      columnsToShow.add('supervisionfee');
    }
    if (row.partyfee !== null && row.partyfee !== undefined && row.partyfee !== 0) {
      columnsToShow.add('partyfee');
    }
    if (row.teacherfee !== null && row.teacherfee !== undefined && row.teacherfee !== 0) {
      columnsToShow.add('teacherfee');
    }
    if (row.otherfee1 !== null && row.otherfee1 !== undefined && row.otherfee1 !== 0) {
      columnsToShow.add('otherfee1');
    }
    if (row.otherfee2 !== null && row.otherfee2 !== undefined && row.otherfee2 !== 0) {
      columnsToShow.add('otherfee2');
    }
    if (row.otherfee3 !== null && row.otherfee3 !== undefined && row.otherfee3 !== 0) {
      columnsToShow.add('otherfee3');
    }
    if (row.otherremark1 !== null && row.otherremark1 !== undefined && row.otherremark1 !== '') {
      columnsToShow.add('otherremark1');
    }
    if (row.otherremark2 !== null && row.otherremark2 !== undefined && row.otherremark2 !== '') {
      columnsToShow.add('otherremark2');
    }
    if (row.otherremark3 !== null && row.otherremark3 !== undefined && row.otherremark3 !== '') {
      columnsToShow.add('otherremark3');
    }
    if (row.money !== null && row.money !== undefined && row.money !== 0) {
      columnsToShow.add('money');
    }
  });


  return Array.from(columnsToShow);
});













  // 表单样式
  const formSize = ref('default')
  // 表单ref标识数据
  const ruleFormRef = ref()
  // 自定义校验规则

  // 表单校验规则
  const rules = reactive({

                          name: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          quality1: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          /*qualityremark1: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/

                          quality2: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          /*qualityremark2: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/

                          interviewfee: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          supervisionfee: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          partyfee: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          teacherfee: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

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
    const res = await request.get(`/feeinfo/${id}`)
    Object.assign(form, res.data)



















  }
  // 定义响应式数据
  const nickname = ref('');
  const roles = ref([]);

  // 获取用户信息和角色列表
  const fetchAuthInfo = async () => {
    try {
      const res = await request.get('/feeinfo/authInfo');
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
    await request.delete(`/feeinfo/${id}`)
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
    await request.delete(`/feeinfo/batch/${ids}`)
    ElMessage({
      showClose: true,
      message: '批量删除成功',
      type: 'success'
    })
    await load()
  }

  // 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
  const load = async () => {
    const res = await request.get('/feeinfo/page', {
      params: {

        pageNum: pageNum.value,
        pageSize: pageSize.value,
    name:name.value,
    department:department.value,
    yearid:yearid.value,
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
        name.value=''
        department.value=''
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
          url: form.id ? `/feeinfo/${form.id}` : '/feeinfo',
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
    await request.post('/feeinfo/batch/upload', fd, {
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
          url: `/feeinfo/batch/export/${ids}`,
          method: 'get',
          responseType: 'blob'
        } //在请求中加上这一行，特别重要
    )
    downloadExcel(res, '导出数据表')
  }
// 批量更新绩点方法
const handleBatchUpdatePoints = async () => {
  const ids = multipleSelection.value.map((row) => row.id)

  ElMessageBox.confirm('确定要批量更新选中的酬金记录吗？这将重新计算并更新所选记录的酬金数据。', '批量更新确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 发送批量更新请求
      for (let id of ids) {
        // 先获取当前记录的完整数据
        const res = await request.get(`/feeinfo/${id}`)
        // 将获取到的数据作为请求体发送，触发后端重新计算绩点
        await request.put(`/feeinfo/${id}`, res.data)
      }

      ElMessage({
        showClose: true,
        message: '批量更新酬金成功',
        type: 'success'
      })
      await load()
    } catch (error) {
      ElMessage({
        showClose: true,
        message: '批量更新酬金失败: ' + (error.message || '未知错误'),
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
          quality1: 0,
          qualityremark1: undefined,
          quality2: 0,
          qualityremark2: undefined,
          interviewfee: 0,
          supervisionfee: 0,
          partyfee: 0,
          teacherfee: 0,
          otherfee1: 0,
          otherremark1: undefined,
          otherfee2: 0,
          otherremark2: undefined,
          otherfee3: 0,
          otherremark3: undefined,
          yearid: undefined,
          money: 0,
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
        label-width="150px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="!(isUser || isAdmin)"
    >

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
                            size="default"      style="width: 160px;"
                        ></el-date-picker>
                      </el-form-item>

                      <el-form-item label="优课优酬1" prop="quality1">
                        <el-input-number min="0" :step="0.01" v-model="form.quality1"/>
                      </el-form-item>

                      <el-form-item label="优课优酬1备注" prop="qualityremark1" >
                        <el-input v-model="form.qualityremark1" placeholder="请填写优课优酬1的备注" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="优课优酬2" prop="quality2">
                        <el-input-number min="0" :step="0.01" v-model="form.quality2"/>
                      </el-form-item>

                      <el-form-item label="优课优酬2备注" prop="qualityremark2">
                        <el-input v-model="form.qualityremark2" placeholder="请填写优课优酬2的备注" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="研究生招生面试酬金" prop="interviewfee">
                        <el-input-number min="0" :step="0.01" v-model="form.interviewfee"/>
                      </el-form-item>

                      <el-form-item label="督导工作酬金" prop="supervisionfee">
                        <el-input-number min="0" :step="0.01" v-model="form.supervisionfee"/>
                      </el-form-item>

                      <el-form-item label="支部工作酬金" prop="partyfee">
                        <el-input-number min="0" :step="0.01" v-model="form.partyfee"/>
                      </el-form-item>

                      <el-form-item label="青年教师导师酬金" prop="teacherfee">
                        <el-input-number min="0" :step="0.01" v-model="form.teacherfee"/>
                      </el-form-item>

                      <el-form-item label="其他酬金1" prop="otherfee1">
                        <el-input-number min="0" :step="0.01" v-model="form.otherfee1"/>
                      </el-form-item>

                      <el-form-item label="其他酬金1备注" prop="otherremark1">
                        <el-input v-model="form.otherremark1" placeholder="请填写其他酬金1的备注" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="其他酬金2" prop="otherfee2">
                        <el-input-number min="0" :step="0.01" v-model="form.otherfee2"/>
                      </el-form-item>

                      <el-form-item label="其他酬金2备注" prop="otherremark2">
                        <el-input v-model="form.otherremark2" placeholder="请填写其他酬金2的备注" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="其他酬金3" prop="otherfee3">
                        <el-input-number min="0" :step="0.01" v-model="form.otherfee3"/>
                      </el-form-item>

                      <el-form-item label="其他酬金3备注" prop="otherremark3">
                        <el-input v-model="form.otherremark3" placeholder="请填写其他酬金3的备注" type="textarea" rows="3"/>
                      </el-form-item>
      <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    其他酬金1、其他酬金2、其他酬金3为可能新增的酬金，默认纳入年度合计酬金，请根据实际情况填写。
        </span>
      <br>

                      <el-form-item label="年度合计酬金" prop="money">
                        <el-input-number min="0" :step="0.01" v-model="form.money"/>
                      </el-form-item>


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">取消</el-button>
        <el-button v-if="isUser || isAdmin" type="primary" @click="handleSubmitForm(ruleFormRef)"> 提交 </el-button>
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
      <div v-permission="'sys:feeinfo:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:feeinfo:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:feeinfo:batch:delete'">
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

      <div v-permission="'sys:feeinfo:batch:export'">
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
      <div v-permission="'sys:feeinfo:batch:update'">
        <el-button
            type="primary"
            :icon="Refresh"
            :disabled="disabled"
            size="small"
            @click="handleBatchUpdatePoints"
            plain
        >批量更新酬金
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
                <el-table-column type="index"  fixed="left" label="序号" sortable align="center"  width="90"  />
        <el-table-column prop="yearid" fixed="left" label="统计年份" sortable :sort-orders="['descending', 'ascending']" align="center"  width="120"/>
                <el-table-column prop="name" fixed="left" label="姓名"  align="center"  width="70"/>
        <el-table-column prop="employeeid" fixed="left" label="工号"  align="center"  width="100"/>
                <el-table-column prop="department" fixed="left" label="归属部门"  align="center"  width="100"/>
        <el-table-column
            prop="quality1"
            label="优课优酬1"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('quality1')"
        />
        <el-table-column
            prop="qualityremark1"
            label="优课优酬1备注"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('qualityremark1')"
        />
        <el-table-column
            prop="quality2"
            label="优课优酬2"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('quality2')"
        />
        <el-table-column
            prop="qualityremark2"
            label="优课优酬2备注"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('qualityremark2')"
        />
        <el-table-column
            prop="interviewfee"
            label="研究生招生面试酬金"
            align="center"
            width="160"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('interviewfee')"
        />
        <el-table-column
            prop="supervisionfee"
            label="督导工作酬金"
            align="center"
            width="110"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('supervisionfee')"
        />
        <el-table-column
            prop="partyfee"
            label="支部工作酬金"
            align="center"
            width="110"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('partyfee')"
        />
        <el-table-column
            prop="teacherfee"
            label="青年教师导师酬金"
            align="center"
            width="150"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('teacherfee')"
        />
        <el-table-column
            prop="otherfee1"
            label="其他酬金1"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherfee1')"
        />
        <el-table-column
            prop="otherremark1"
            label="其他酬金1备注"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherremark1')"
        />
        <el-table-column
            prop="otherfee2"
            label="其他酬金2"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherfee2')"
        />
        <el-table-column
            prop="otherremark2"
            label="其他酬金2备注"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherremark2')"
        />
        <el-table-column
            prop="otherfee3"
            label="其他酬金3"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherfee3')"
        />
        <el-table-column
            prop="otherremark3"
            label="其他酬金3备注"
            align="center"
            width="125"
            show-overflow-tooltip
            v-if="!isTeacher || teacherVisibleColumns.includes('otherremark3')"
        />
        <el-table-column
            prop="money"
            label="年度合计酬金"
            align="center"
            width="125"
        />











<!--                <el-table-column prop="qualityremark1" label="优课优酬备注1"  align="center"  width="120"/>
                <el-table-column prop="quality2" label="优课优酬2"  align="center"  width="100"/>
                <el-table-column prop="qualityremark2" label="优课优酬备注2"  align="center"  width="120"/>
                <el-table-column prop="interviewfee" label="研究生招生面试酬金"  align="center"  width="160"/>
                <el-table-column prop="supervisionfee" label="督导工作酬金"  align="center"  width="110"/>
                <el-table-column prop="partyfee" label="支部工作酬金"  align="center"  width="110"/>
                <el-table-column prop="teacherfee" label="青年教师导师酬金"  align="center"  width="150"/>
                <el-table-column prop="otherfee1" label="其他酬金1" align="center"  width="100"/>
                <el-table-column prop="otherremark1" label="其他酬金备注1"  align="center"  width="120"/>
                <el-table-column prop="otherfee2" label="其他酬金2"  align="center"  width="100"/>
                <el-table-column prop="otherremark2" label="其他酬金备注2"  align="center"  width="120"/>
                <el-table-column prop="otherfee3" label="其他酬金3"  align="center"  width="100"/>
                <el-table-column prop="otherremark3" label="其他酬金备注3"  align="center"  width="120"/>-->
        <!-- 动态渲染列 -->
<!--        <template v-for="column in visibleColumns" :key="column.prop">
          <el-table-column
              :prop="column.prop"
              :label="column.label"
              :width="column.width"
              align="center"
          />
        </template>-->

<!--                <el-table-column prop="money" label="年度合计酬金"  align="center"  width="110"/>-->
        <el-table-column label="操作" align="center" width="240">
          <template #default="scope">
            <div class="page-table-editout--layout">
              <div v-permission="'sys:feeinfo:update'">
                <el-button
                    type="primary"
                    :icon="Edit"
                    size="small"
                    @click="handleUpdate(scope.row.id)"
                >{{ (isUser || isAdmin) ? '编辑' : '查看' }}
                </el-button>
              </div>
              <div v-permission="'sys:feeinfo:delete'">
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
