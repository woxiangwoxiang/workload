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
  Search, Setting,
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
          //   reportyearList
          const  reportyear=ref('')
          //   principalList
          const  principal=ref('')
          //   participantsList
          const  participants=ref('')
          //   projectlevelList
          const  projectlevel=ref('')
          //   yearidList
          const  yearid=ref('')
  // 状态
  const  status=ref('')
  // 表单数据定义
  const form = reactive({
    id: undefined,
    reportyear: undefined,
    projectname: undefined,
    projectsource: undefined,
    principal: undefined,
    participants: undefined,
    startendtime: '',
    time: '',
    contractcost: 0,
    receivedcost: 0,
    projectlevel: '',
    firstyear: 0,
    secondyear: 0,
    thirdyear: 0,
    fourthyear: 0,
    fifthyear: 0,
    currentyear: 0,
    comment: undefined,
    alljidian: 0,
    fileid: undefined,
    fileupload: undefined,
    startTime: undefined,  // 新增：起始时间
    endTime: undefined,     // 新增：结束时间
                  yearid: undefined,
                  pictureid: undefined,
                  status:'待审核',
    updateTime: undefined,
                  opinion: undefined,
    statusid: 1,
    nameid: undefined,
    employeeid: undefined,
  })
// 定义响应式数据
const nickname = ref('');
const roles = ref([]);

// 获取用户信息和角色列表
const fetchAuthInfo = async () => {
  try {
    const res = await request.get('/zprojects/authInfo');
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
  // 遍历多图片上传
  const allColumns = [
    'reportyear',
    'projectname',
    'projectsource',
    'principal',
    'participants',
    'startendtime',
      'time',
    'contractcost',
    'receivedcost',
    'projectlevel',
    'firstyear',
    'secondyear',
    'thirdyear',
    'fourthyear',
    'fifthyear',
    'comment',
    'alljidian',
      'yearid',
      'pictureid',
      'status',
      'opinion'
  ];
  const columnSettingVisible = ref(false);
  const visibleColumns = ref([
    'reportyear',
    'projectname',
    'projectsource',
    'principal',
    'participants',
    'time',
    'startendtime',
    'contractcost',
    'receivedcost',
    'projectlevel',
    'currentyear',
    'alljidian',
      'yearid',
      'pictureid',
      'status',
      'opinion'
  ]);
  const columnLabels = {
    reportyear: '申报年份',
    projectname: '项目/课题名称',
    projectsource: '项目来源',
    principal: '负责人',
    participants: '参与人',
    time: '项目起讫时间',
    startendtime: '绩点分配时间',
    contractcost: '合同经费（万元）',
    receivedcost: '到款经费（万元）',
    projectlevel: '项目级别',
    firstyear: '第一年核算',
    secondyear: '第二年核算',
    thirdyear: '第三年核算',
    fourthyear: '第四年核算',
    fifthyear: '第五年核算',

    comment: '备注',
    alljidian: '总绩点',
    yearid: '核算年份',
    pictureid: '佐证材料图片',
    status: '审核状态',
    opinion: '审核意见'
  };

  const getColumnLabel = (key) => columnLabels[key] || key;
  watch(
      () => visibleColumns.value,
      (newVal) => {
        localStorage.setItem('zprojects_visible_columns', JSON.stringify(newVal));
      },
      {deep: true}
  );

  // 初始化时从 localStorage 中读取列设置
  onMounted(() => {
    const storedColumns = localStorage.getItem('zprojects_visible_columns');
    if (storedColumns) {
      visibleColumns.value = JSON.parse(storedColumns);
    }
  });
  // 新增：动态计算年度核算列标题
 /* const currentYearLabel = computed(() => {
    const currentYear = new Date().getFullYear()
    //如果当前年份是2025年，那么在日期2025.7.30到2026年6.30时间范围内都返回2025，以此类推任何一年都是这个逻辑


    return `${currentYear}核算`
  })*/
// 核算周期：每年7月30日至次年6月30日为一个核算周期
const currentYearLabel = computed(() => {
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();
  const day = now.getDate();

  // 7月1日到6.30属于当年核算周期
  if (month > 6 || (month === 6 && day >= 1)) {
    return `${year}核算`;
  } else {
    return `${year - 1}核算`;
  }
});

  // 计算每年核算的标签
  const getYearLabel = (index) => {
    if (!form.startTime) return `第${index}年核算`
    const startYear = parseInt(form.startTime.split('-')[0])
    return `${startYear + index - 1}年核算`
  }
// 项目级别选项及对应绩点
const projectLevelOptions = [
  {label: 'I类', value: 'I类'},
  {label: 'II类', value: 'II类'},
  {label: 'III类', value: 'III类'},
  {label: 'IV类', value: 'IV类'},
  {label: 'V类', value: 'V类'},
  {label: 'VI类', value: 'VI类'},
  {label: 'VII类', value: 'VII类'} // VII类按实际到款每万元计1个绩点，这里先设为0
]
// 动态计算总绩点
/*const computeAllJidian = () => {
  const selectedOption = projectLevelOptions.find(option => option.value === form.projectlevel)

  if (selectedOption) {
    let basePoints = selectedOption.points || 0
    let bonusPoints = 0

    if (['I类', 'II类'].includes(selectedOption.value)) {
      const threshold = selectedOption.threshold || 0
      const maxBonusPoints = selectedOption.maxBonusPoints || 0
      const excessAmount = Math.max(0, form.receivedcost - threshold)

      bonusPoints = Math.min(
          maxBonusPoints,
          parseFloat((excessAmount / 4).toFixed(2))
      )
    } else if (selectedOption.value === 'VII类') {
      bonusPoints = form.receivedcost
    }

    // 保留两位小数
    form.alljidian = (basePoints + bonusPoints).toFixed(2)
  } else {
    form.alljidian = 0
  }
}

// 监听 projectlevel 变化，自动更新 alljidain
watch(() => form.projectlevel, (newValue, oldValue) => {
  computeAllJidian()
})
// 监听 receivedcost 变化，自动更新 alljidain（仅 VII 类）
watch(() => form.receivedcost, (newValue, oldValue) => {
  computeAllJidian()
})*/
// 新增：返回项目级别对应的颜色样式
const getLevelColor = (level) => {
  switch (level) {
    case 'I类':
      return '#f44336' // 红色
    case 'II类':
      return '#2196f3' // 蓝色
    case 'III类':
      return '#4caf50' // 绿色
    case 'IV类':
      return '#ff9800' // 橙色
    case 'V类':
      return '#9c27b0' // 紫色
    case 'VI类':
      return '#00bcd4' // 青色
    case 'VII类':
      return '#607d8b' // 灰色
    default:
      return '#ffffff'
  }
}



















          //响应式数组
          const imgListpictureid = ref([])
          //删除
          const handleRemovepictureid = (uploadFile, uploadFiles) => {
            console.log(uploadFile, uploadFiles)
          }
          //预览
          const handlePreviewpictureid = (file) => {
            console.log(file)
          }
          //上传成功
          const handleSucesspictureid= (res) => {
                  imgListpictureid .value[ imgListpictureid .value.length- 1].url = res.data.url
          }


  // 表单样式
  const formSize = ref('default')
  // 表单ref标识数据
  const ruleFormRef = ref()
  // 自定义校验规则

  // 表单校验规则
  const rules = reactive({

                          reportyear: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          projectname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          projectsource: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          principal: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          participants: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          startendtime: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          contractcost: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          receivedcost: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          projectlevel: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          yearid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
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
    pictureid: [
      {
        required: false,
        message: '请上传文件或佐证图片',
        trigger: 'blur'
      },
      {
        validator: (rule, value, callback) => {
          if (imgListpictureid.value && imgListpictureid.value.length > 0) {
            const invalidImages = imgListpictureid.value.filter(img => {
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
    /*comment: [
      {
        validator: (rule, value, callback) => {
          // 当是否划拨绩点为是（statusid为0）时，备注为必填项
          if (form.statusid === 0 && (!value || value.trim() === '')) {
            callback(new Error('当选择划拨绩点时，必须在备注中说明如何分配'));
          } else {
            callback();
          }
        },
        trigger: 'blur'
      }
    ],*/

    // 新增：自定义校验规则，确保至少一个上传项有值
   /* checkUploadRequired: [
      {
        validator: (rule, value, callback) => {
          const hasFile = form.fileupload && form.fileupload !== '未知 URL';
          const hasPicture = imgListpictureid.value && imgListpictureid.value.length > 0;

          if (!hasFile && !hasPicture) {
            callback(new Error('文档上传和佐证材料图片至少需上传一项'));
          } else {
            callback();
          }
        },
        trigger: 'blur'
      }
    ],*/

  })

  //新增方法
  const handleAdd = async () => {
    headerTitle.value = reactive('新增数据')
    dialogVisible.value = true
  }
// 新增：计算 currentyear 字段
function computeCurrentYear(startTime, firstyear, secondyear, thirdyear, fourthyear, fifthyear) {
  if (!startTime) return ''

  /*const startYear = parseInt(startTime.split('-')[0])
  const currentYear = new Date().getFullYear()
  const yearIndex = currentYear - startYear + 1*/
  const startYear = parseInt(startTime.split('-')[0])
  const now = new Date()
  const currentYear = now.getFullYear()
  const month = now.getMonth()
  const day = now.getDate()
  // 确定当前属于哪个核算年
  let effectiveYear = currentYear
  if (month < 6 || (month === 6 && day < 1)) {
    effectiveYear = currentYear - 1
  }

  const yearIndex = effectiveYear - startYear + 1

  switch (yearIndex) {
    case 1:
      return firstyear
    case 2:
      return secondyear
    case 3:
      return thirdyear
    case 4:
      return fourthyear
    case 5:
      return fifthyear
    default:
      return '超出范围'
  }

}

// 新增：监听 startTime 变化，自动更新 currentyear
watch(() => form.startTime, () => {
  form.currentyear = computeCurrentYear(
      form.startTime,
      form.firstyear,
      form.secondyear,
      form.thirdyear,
      form.fourthyear,
      form.fifthyear
  )
})
  // 修改方法
  const handleUpdate = async (id) => {
    dialogVisible.value = true
    headerTitle.value = reactive('编辑数据')
    const res = await request.get(`/zprojects/${id}`)
    // 解析 time 字段为 startTime 和 endTime
    if (res.data.startendtime) {
      const [start, end] = res.data.startendtime.split('-');
      form.startTime = start.trim();
      form.endTime = end.trim();
    }
    /*Object.assign(form, res.data)*/
    // 其他字段的赋值
    Object.assign(form, res.data, {
      startTime: form.startTime,
      endTime: form.endTime,
    });
    // 使用 computeCurrentYear() 方法计算 currentyear
    form.currentyear = computeCurrentYear(
        form.startTime,
        form.firstyear,
        form.secondyear,
        form.thirdyear,
        form.fourthyear,
        form.fifthyear
    )





















    //响应式数组
    imgListpictureid.value=JSON.parse(form.pictureid)


  }
watch(
    () => [form.startTime, form.endTime],
    ([newStart, newEnd]) => {
      if (newStart && newEnd) {
        form.startendtime = `${newStart}-${newEnd}`;
      }
    },
    {deep: true}
);

// 新增：计算项目总年限
const calculateProjectYears = () => {
  if (!form.startTime || !form.endTime) return 0

  const startYear = parseInt(form.startTime.split('-')[0])
  const endYear = parseInt(form.endTime.split('-')[0])

  return endYear - startYear + 1
}
  // 单个删除方法
  const handleDel = async (id) => {
    await request.delete(`/zprojects/${id}`)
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
    await request.delete(`/zprojects/batch/${ids}`)
    ElMessage({
      showClose: true,
      message: '批量删除成功',
      type: 'success'
    })
    await load()
  }

  // 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
  const load = async () => {
    const res = await request.get('/zprojects/page', {
      params: {

        pageNum: pageNum.value,
        pageSize: pageSize.value,
    reportyear:reportyear.value,
    principal:principal.value,
    participants:participants.value,
    projectlevel:projectlevel.value,
    yearid:yearid.value,
       status: status.value,
  }
  })
    // 处理每行数据，添加或更新 currentyear 字段
    tableData.value = res.data.records.map(row => {
      let computedValue = ''

      if (row.startendtime && row.startendtime.includes('-')) {
        /*const [start] = row.startendtime.split('-');
        const startYear = parseInt(start.trim());
        const currentYear = new Date().getFullYear()
        const yearIndex = currentYear - startYear + 1*/
        const [start] = row.startendtime.split('-');
        const startYear = parseInt(start.trim());
        const now = new Date();
        const currentYear = now.getFullYear();
        const month = now.getMonth();
        const day = now.getDate();

        // 确定当前核算年
        let effectiveYear = currentYear;
        if (month < 6 || (month === 6 && day < 1)) {
          effectiveYear = currentYear - 1;
        }

        const yearIndex = effectiveYear - startYear + 1;

        switch (yearIndex) {
          case 1:
            computedValue = row.firstyear;
            break;
          case 2:
            computedValue = row.secondyear;
            break;
          case 3:
            computedValue = row.thirdyear;
            break;
          case 4:
            computedValue = row.fourthyear;
            break;
          case 5:
            computedValue = row.fifthyear;
            break;
          default:
            computedValue = '超出范围';
        }
      } else {
        computedValue = '时间格式错误'
      }

      return {
        ...row,
        currentyear: computedValue
      };
    });
    pageNum.value = res.data.current
    pageSize.value = res.data.size
    total.value = res.data.total
    /*tableData.value = res.data.records*/
  }
  // 加载页面初始化调用load方法
  load()

  // 清空查询数据重置方法
  const handleReset = () => {
        reportyear.value=''
        principal.value=''
        participants.value=''
        projectlevel.value=''
        yearid.value=''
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
// 处理退回修改操作
const handleReturnForModification = async (formEl) => {
  if (!formEl) return

  // 设置状态为退回修改
  form.status = '退回修改'

  // 处理图片上传数据
  if (imgListpictureid.value && imgListpictureid.value.length > 0) {
    form.pictureid = JSON.stringify(imgListpictureid.value)
  } else {
    form.pictureid = ''
  }

  await formEl.validate(async (valid, fields) => {
    if (valid) {
      await request({
        method: form.id ? 'put' : 'post',
        url: form.id ? `/zprojects/${form.id}` : '/zprojects',
        data: form
      })
      ElMessage({
        showClose: true,
        message: '已退回修改',
        type: 'success'
      })
      await handleResetForm(formEl)
    } else {
      console.log('error submit!', fields)
    }
  })
}

  // 提交表单校验方法
  const handleSubmitForm = async (formEl) => {
    if (!formEl) return

   /* if( imgListpictureid .value.length>0){
      form.pictureid=JSON.stringify( imgListpictureid .value)
    }else {
      form.pictureid=''
    }*/
    if (imgListpictureid.value && imgListpictureid.value.length > 0) {
      form.pictureid = JSON.stringify(imgListpictureid.value)
    } else {
      form.pictureid = ''
    }


// 设置状态基于角色
    if (!isTeacher.value) {
      form.status = '审核通过'
    } else {
      form.status = '待审核'
    }


    await formEl.validate(async (valid, fields) => {
      if (valid) {
        // 在这里可以将 startTime 和 endTime 的值合并为一个字符串，例如 "startTime-endTime"
        form.startendtime = `${form.startTime}-${form.endTime}`;

        //将前端currentyear数值更新到数据库的相应字段中
// 根据 firstyear, secondyear 等字段重新计算 currentyear
        form.currentyear = computeCurrentYear(
            form.startTime,
            form.firstyear,
            form.secondyear,
            form.thirdyear,
            form.fourthyear,
            form.fifthyear
        )
        await request({
          method: form.id ? 'put' : 'post',
          url: form.id ? `/zprojects/${form.id}` : '/zprojects',
          data: form
        })
        ElMessage({
          showClose: true,
          message: '操作成功',
          type: 'success'
        })
        await handleResetForm(formEl)
        // 更新表格中的 currentyear 字段（可选）
        const index = tableData.value.findIndex(item => item.id === res.data.id);
        if (index > -1) {
          tableData.value[index] = {
            ...tableData.value[index],
            ...form,
            currentyear: form.currentyear
          }
        } else {
          await load(); // 如果是新增数据，则重新加载整个列表
        }

      } else {
        console.log('error submit!', fields)
      }
    })
  }
// 处理是否划拨绩点状态改变
const handleStatusIdChange = async (row) => {
  try {
    // 发送请求更新数据库中的状态
    await request.put(`/zprojects/${row.id}`, {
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
    row.statusid = row.statusid === 0 ? 1 : 0;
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
    await request.post('/zprojects/batch/upload', fd, {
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
          url: `/zprojects/batch/export/${ids}`,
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
                  imgListpictureid.value  = []

    Object.assign(form,
        {
                        id: undefined,
                        reportyear: undefined,
                        projectname: undefined,
                        projectsource: undefined,
                        principal: undefined,
                        participants: undefined,
                        time: undefined,
                        startendtime: undefined,
                        contractcost: 0,
                        receivedcost: 0,
                        projectlevel: undefined,
                        firstyear: 0,
                        secondyear: 0,
                        thirdyear: 0,
                        fourthyear: 0,
                        fifthyear: 0,
                        currentyear: 0,
                        comment: undefined,
                        alljidian: 0,
                        fileid: undefined,
                        fileupload: undefined,
                        yearid: undefined,
                        pictureid: undefined,
                        status:'待审核',
                        opinion: undefined,
          updateTime: undefined,
          startTime: undefined,  // 新增：起始时间
          endTime: undefined,     // 新增：结束时间
          statusid: 1,
          nameid: undefined,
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
        label-width="120px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="isTeacher && form.status === '审核通过'"
    >

      <el-form-item label="申报年份" prop="reportyear">
        <el-input v-model="form.reportyear" placeholder="请输入申报年份"/>
      </el-form-item>

      <el-form-item label="项目/课题名称" prop="projectname">
        <el-input v-model="form.projectname" placeholder="请输入项目/课题名称" type="textarea" rows="3"/>
      </el-form-item>

      <el-form-item label="项目来源" prop="projectsource">
        <el-input v-model="form.projectsource" placeholder="请输入项目来源" type="textarea" rows="3"/>
      </el-form-item>

      <el-form-item label="负责人" prop="principal">
        <el-input v-model="form.principal" placeholder="请输入项目负责人"/>
      </el-form-item>

      <el-form-item label="参与人" prop="participants">
        <el-input v-model="form.participants" placeholder="请输入项目参与人" type="textarea" rows="3"/>
      </el-form-item>


      <el-form-item label="项目起讫时间" prop="time">
        <el-input v-model="form.time"/>
        <span style="color: red; margin-left: 10px;">
                        注:项目起讫时间仅作为参考，不作为最终的计量绩点标准
                        </span>
      </el-form-item>

      <el-form-item label="绩点分配时间" prop="startendtime">
        <div style="display: flex; align-items: center">
          <el-date-picker
              v-model="form.startTime"
              type="date"
              value-format="YYYY/MM/DD"
              placeholder="请选择起始时间"
              size="default"
              style="width: 150px;"
          />
          <span style="margin: 0 10px">-</span>
          <el-date-picker
              v-model="form.endTime"
              type="date"
              value-format="YYYY/MM/DD"
              placeholder="请选择结束时间"
              size="default"
              style="width: 150px;"
          />
        </div>
      </el-form-item>

      <el-form-item label="合同经费(万元)" prop="contractcost">
        <el-input v-model="form.contractcost" placeholder="请输入合同经费(万元)"/>
      </el-form-item>

      <!--                    <el-form-item label="到款经费(万元)" prop="receivedcost">
                            <el-input v-model="form.receivedcost"/>
                          </el-form-item>-->


      <!--                    <el-form-item label="项目级别" prop="projectlevel">
                            <el-input v-model="form.projectlevel"/>
                          </el-form-item>

                          <el-form-item label="总绩点" prop="alljidain">
                            <el-input v-model="form.alljidain"/>
                          </el-form-item>-->
      <!-- 项目级别下拉框 -->
      <el-form-item label="项目级别" prop="projectlevel">
        <el-select v-model="form.projectlevel" placeholder="请选择项目级别">
          <el-option
              v-for="option in projectLevelOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
          />
        </el-select>
      </el-form-item>
      <!-- VII 类到款金额输入框 -->
      <el-form-item label="到款经费(万元)" prop="receivedcost"
                    v-if="['VII类', 'I类', 'II类'].includes(form.projectlevel)">
        <el-input
            v-model.number="form.receivedcost"
            placeholder="请输入实际到款金额（万元）"
            type="number"
            step="0.01"
        ></el-input>
      </el-form-item>

      <el-form-item label="核算年份" prop="yearid">
        <el-date-picker
            v-model="form.yearid"
            type="year"
            value-format="YYYY"
            placeholder="请选择核算年份"
            size="default"      style="width: 180px;"
        ></el-date-picker>
      </el-form-item>
      <!-- 总绩点显示 -->
      <el-form-item label="总绩点" prop="alljidian">
        <el-input v-model="form.alljidian"></el-input>
      </el-form-item>
<!--      <el-form-item label="是否划拨绩点" prop="statusid">
        <el-switch
            v-model="form.statusid"
            :active-value="0"
            :inactive-value="1"
            inline-prompt
            active-text="是"
            inactive-text="否"
            style="&#45;&#45;el-switch-on-color: #13ce66; &#45;&#45;el-switch-off-color: #ff4949"
        />
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    如需绩点划拨请勾选按钮为绿色，待审核通过后在操作栏点击绩点划拨按钮。
        </span>
      </el-form-item>-->
      <el-form-item label="填报人" prop="nameid">
        <el-input v-model="form.nameid" :disabled="isTeacher"/>
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    填报人默认为当前登录用户，若不划拨，绩点直接全部分配给填报人。
        </span>
      </el-form-item>

      <el-form-item label="填报人工号" prop="employeeid">
        <el-input v-model="form.employeeid" :disabled="isTeacher"/>
      </el-form-item>

      <el-form-item :label="getYearLabel(1)" prop="firstyear" v-if="calculateProjectYears() >= 1">
        <el-input v-model="form.firstyear"/>
      </el-form-item>

      <el-form-item :label="getYearLabel(2)" prop="secondyear" v-if="calculateProjectYears() >= 2">
        <el-input v-model="form.secondyear"/>
      </el-form-item>

      <el-form-item :label="getYearLabel(3)" prop="thirdyear" v-if="calculateProjectYears() >= 3">
        <el-input v-model="form.thirdyear"/>
      </el-form-item>

      <el-form-item :label="getYearLabel(4)" prop="fourthyear" v-if="calculateProjectYears() >= 4">
        <el-input v-model="form.fourthyear"/>
      </el-form-item>

      <el-form-item :label="getYearLabel(5)" prop="fifthyear" v-if="calculateProjectYears() >= 5">
        <el-input v-model="form.fifthyear"/>
      </el-form-item>

      <!--                    <el-form-item label="当前年度核算" prop="currentyear">
                            <el-input v-model="form.currentyear"/>
                          </el-form-item>-->


      <el-form-item label="文档名称" prop="fileid">
        <el-input v-model="form.fileid" :disabled="isTeacher"/>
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

      <el-form-item  prop="pictureid">
        <el-upload
            v-model:file-list="imgListpictureid"
            class="upload-demo"
            drag
            action="http://10.9.106.35:9090/api/file/upload"
            :on-preview="handlePreviewpictureid"
            :on-remove="handleRemovepictureid"
            :on-success="handleSucesspictureid"
            list-type="picture"
        >
          <el-button type="primary">点击上传</el-button>
          <template #tip>
            <div class="el-upload__tip">

            </div>
          </template>
        </el-upload>
        <template #label>
                    <span>
                      佐证材料图片
                      <el-tooltip content="文档上传和佐证材料图片至少需上传一项" placement="top">
                        <el-icon><InfoFilled/></el-icon>
                      </el-tooltip>
                    </span>
        </template>

        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    支持格式：png、jpg、jpeg、gif 等图片格式，支持多图上传，拖拽上传!
  </span>
        <span style="color: #409eff; margin-left: 10px;">
                        图片预览:
                        </span>

        <div v-if="imgListpictureid && imgListpictureid.length > 0" class="image-preview-area" style="margin-top: 15px;">
          <el-image
              v-for="(image, index) in imgListpictureid"
              :key="index"
              :src="image.url"
              :preview-src-list="imgListpictureid.map(img => img.url)"
              :initial-index="index"
              :preview-teleported="true"        style="width: 50px; height: 50px; margin-left: 10px; cursor: pointer;"
              fit="cover"
          />
        </div>
      </el-form-item>
<!--      <el-form-item label="文件上传" prop="fileupload">
        <el-row :gutter="20">
          &lt;!&ndash; 文件上传 &ndash;&gt;
          <el-col :span="12">
            <el-upload drag action="" :before-upload="uploadfileupload" :show-file-list="true">
              <el-button type="primary">点击上传</el-button>
            </el-upload>
            <span style="color: #666; font-size: 12px; margin-top: 5px; display: block;">
        支持格式：PDF、DOCX、XLSX、TXT 等文档类型
      </span>
          </el-col>

          &lt;!&ndash; 佐证材料图片 &ndash;&gt;
          <el-col :span="12">
            <el-upload
                v-model:file-list="imgListpictureid"
                class="upload-demo"
                drag
                action="http://10.9.106.35:9090/api/file/upload"
                :on-preview="handlePreviewpictureid"
                :on-remove="handleRemovepictureid"
                :on-success="handleSucesspictureid"
                list-type="picture"
            >
              <el-button type="primary">点击上传</el-button>
            </el-upload>
            <span style="color: #666; font-size: 12px; margin-top: 5px; display: block;">
        支持格式：PNG、JPG、JPEG、GIF 等图片格式，支持多图上传
      </span>
            &lt;!&ndash; 图片预览区域 &ndash;&gt;
            <div v-if="imgListpictureid && imgListpictureid.length > 0" class="image-preview-area" style="margin-top: 15px;">
              <el-image
                  v-for="(image, index) in imgListpictureid"
                  :key="index"
                  :src="image.url"
                  :preview-src-list="imgListpictureid.map(img => img.url)"
                  :initial-index="index"
                  :preview-teleported="true"
                  style="width: 50px; height: 50px; margin-left: 10px; cursor: pointer;"
                  fit="cover"
              />
            </div>
          </el-col>
        </el-row>
      </el-form-item>-->

      <el-form-item label="备注" prop="comment">
        <el-input v-model="form.comment" placeholder="如需备注请输入" type="textarea" rows="3"/>
      </el-form-item>
<!--                      <el-form-item label="审核状态" prop="status">
                        <el-input v-model="form.status"/>
                      </el-form-item>-->
      <span style="color: #409eff; display: block; text-align: center; font-weight: bold;">
----------请填写审核意见----------
      </span>
      <br/>
                      <el-form-item label="审核意见" prop="opinion">
                        <el-input v-model="form.opinion" type="textarea" rows="5" :disabled="isTeacher"/>
                      </el-form-item>
<!--      <el-form-item label=" " prop="checkUploadRequired">
        <div style="height: 1px; overflow: hidden;"></div>
      </el-form-item>-->


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">关闭</el-button>
        <el-button v-if="!isTeacher" type="danger" @click="handleReturnForModification(ruleFormRef)">退回修改</el-button>
        <el-button :disabled="isTeacher && form.status === '审核通过'" type="primary" @click="handleSubmitForm(ruleFormRef)"> {{ !isTeacher ? '审核通过' : (isTeacher ? '提交' : '提交') }} </el-button>
      </div>
    </template>
  </el-drawer>

  <el-row class="page">
    <!--  分页查询表单按钮-->
    <el-col>
      <el-form :inline="true">
        <!--        查询输入框-->
        <el-row>
          <el-col>


                        <el-form-item label-width="5px">
                          <el-input v-model="reportyear" placeholder="输入申报年份"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="principal" placeholder="输入负责人"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="participants" placeholder="输入参与人"/>
                        </el-form-item>




                      <el-form-item label-width="5px">
                        <el-select v-model="projectlevel" placeholder="请选择项目级别" clearable style="width: 140px">
                          <el-option
                              v-for="option in projectLevelOptions"
                              :key="option.value"
                              :label="option.label"
                              :value="option.value"
                              style="font-weight: bold"
                          />
                        </el-select>
                      </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="yearid" placeholder="输入核算年份"/>
                        </el-form-item>
            <el-form-item label-width="5px">
              <el-radio-group v-model="status" size="large" fill="#6cf" @change="load">
                <el-radio-button label="待审核" value="待审核" />
                <el-radio-button label="审核通过" value="审核通过" />
                <el-radio-button label="退回修改" value="退回修改" />
              </el-radio-group>
            </el-form-item>


            <!--        查询按钮 and 重置按钮-->
            <el-form-item label-width="5px">
              <el-button type="primary" :icon="Search" @click="load">查询</el-button>
              <el-button type="warning" :icon="Refresh" @click="handleReset">重置</el-button>
              <el-button type="success" :icon="Setting" @click="columnSettingVisible = true">列设置</el-button>
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>
    </el-col>
    <el-drawer
        v-model="columnSettingVisible"
        title="列设置"
        direction="rtl"
        size="30%"
    >
      <div style="padding: 20px">
        <el-checkbox-group v-model="visibleColumns">
          <el-row>
            <el-col :span="24" v-for="col in allColumns" :key="col">
              <el-checkbox :label="col">
                {{ getColumnLabel(col) }}
              </el-checkbox>
            </el-col>
          </el-row>
        </el-checkbox-group>
      </div>
    </el-drawer>
    <!-- 新增和批量按钮 -->
    <el-col class="page-operate--layout">
      <!--   新增   -->
      <div v-permission="'sys:zprojects:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:zprojects:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:zprojects:batch:delete'">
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

      <div v-permission="'sys:zprojects:batch:export'">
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
<!--        <el-table-column type="selection" width="55"/>
                <el-table-column type="index"  label="序号" align="center"  width="70"  />
                <el-table-column prop="reportyear" label="申报年份"  show-overflow-tooltip/>
                <el-table-column prop="projectname" label="项目/课题名称"  show-overflow-tooltip/>
                <el-table-column prop="projectsource" label="项目来源"  show-overflow-tooltip/>
                <el-table-column prop="principal" label="负责人"  show-overflow-tooltip/>
                <el-table-column prop="participants" label="参与人"  show-overflow-tooltip/>
                <el-table-column prop="startendtime" label="起讫时间"  show-overflow-tooltip/>
                <el-table-column prop="contractcost" label="合同经费(万元)"  show-overflow-tooltip/>
                <el-table-column prop="receivedcost" label="到款经费(万元)"  show-overflow-tooltip/>
                <el-table-column prop="projectlevel" label="项目级别"  show-overflow-tooltip/>
                <el-table-column prop="firstyear" label="第一年核算"  show-overflow-tooltip/>
                <el-table-column prop="secondyear" label="第二年核算"  show-overflow-tooltip/>
                <el-table-column prop="thirdyear" label="第三年核算"  show-overflow-tooltip/>
                <el-table-column prop="fourthyear" label="第四年核算"  show-overflow-tooltip/>
                <el-table-column prop="fifthyear" label="第五年核算"  show-overflow-tooltip/>
                <el-table-column prop="currentyear" label="当前年度核算"  show-overflow-tooltip/>
                <el-table-column prop="comment" label="备注"  show-overflow-tooltip/>
                <el-table-column prop="alljidian" label="总绩点"  show-overflow-tooltip/>
                <el-table-column prop="fileid" label="文件名称"  show-overflow-tooltip/>
                <el-table-column prop="fileupload" label="文件上传" align="center">
                  <template #default="scope">
                    <el-button class="ml-2" type="success" size="small" @click="dowload(scope.row.fileupload)">下载</el-button>
                  </template>
                </el-table-column>-->


        <el-table-column type="selection" fixed="left" width="55"/>
        <el-table-column type="index" fixed="left" label="序号" align="center" width="70"/>
        <el-table-column prop="report" fixed="left" label="申报年份" align="center" width="100"
                         v-if="visibleColumns.includes('reportyear')">
          <template #default="scope">{{ scope.row.reportyear }}</template>
        </el-table-column>
        <!--        <el-table-column prop="projectname" label="项目/课题名称" align="center" width="150"
                                 v-if="visibleColumns.includes('projectname')">
                  <template #default="scope">{{ scope.row.projectname }}</template>
                </el-table-column>-->
        <el-table-column prop="projectname" fixed="left" label="项目/课题名称" show-overflow-tooltip align="center" width="150"
                         v-if="visibleColumns.includes('projectname')">
          <template #default="scope">{{ scope.row.projectname }}</template>
        </el-table-column>
        <el-table-column prop="projectsource" fixed="left" label="项目来源" show-overflow-tooltip align="center" width="100"
                         v-if="visibleColumns.includes('projectsource')">
          <template #default="scope">{{ scope.row.projectsource }}</template>
        </el-table-column>
        <el-table-column prop="principal" fixed="left" label="负责人" align="center" width="100"
                         v-if="visibleColumns.includes('principal')">
          <template #default="scope">{{ scope.row.principal }}</template>
        </el-table-column>
        <el-table-column prop="participants" label="参与人" align="center" width="100"
                         v-if="visibleColumns.includes('participants')">
          <template #default="scope">{{ scope.row.participants }}</template>
        </el-table-column>
        <el-table-column prop="time" label="项目起讫时间" align="center" width="150"
                         v-if="visibleColumns.includes('time')">
          <template #default="scope">{{ scope.row.time }}</template>
        </el-table-column>

        <el-table-column prop="startendtime" label="绩点分配时间" align="center" width="150"
                         v-if="visibleColumns.includes('startendtime')">
          <template #default="scope">{{ scope.row.startendtime }}</template>
        </el-table-column>
        <el-table-column prop="contractcost" label="合同经费(万元)" align="center" width="120"
                         v-if="visibleColumns.includes('contractcost')">
          <template #default="scope">{{ scope.row.contractcost }}</template>
        </el-table-column>

        <el-table-column prop="receivedcost" label="到款经费(万元)" align="center" width="120"
                         v-if="visibleColumns.includes('receivedcost')">
          <template #default="scope">{{ scope.row.receivedcost }}</template>
        </el-table-column>

        <!--        <el-table-column prop="projectlevel" label="项目级别" align="center" width="100"
                                 v-if="visibleColumns.includes('projectlevel')">
                  <template #default="scope">{{ scope.row.projectlevel }}</template>
                </el-table-column>-->
        <el-table-column
            prop="projectlevel"
            label="项目级别"
            align="center"
            width="100"
            v-if="visibleColumns.includes('projectlevel')"
        >
          <template #default="scope">
              <span :style="{
              display: 'inline-block',
              width: '100%',
              padding: '4px 0',
              borderRadius: '4px',
              backgroundColor: getLevelColor(scope.row.projectlevel),
              color: '#fff',
              fontWeight: 'bold'
          }">
            {{ scope.row.projectlevel }}
          </span>
          </template>
        </el-table-column>

        <el-table-column prop="firstyear" label="第一年核算" align="center" width="100"
                         v-if="visibleColumns.includes('firstyear')">
          <template #default="scope">{{ scope.row.firstyear }}</template>
        </el-table-column>

        <el-table-column prop="secondyear" label="第二年核算" align="center" width="100"
                         v-if="visibleColumns.includes('secondyear')">
          <template #default="scope">{{ scope.row.secondyear }}</template>
        </el-table-column>

        <el-table-column prop="thirdyear" label="第三年核算" align="center" width="100"
                         v-if="visibleColumns.includes('thirdyear')">
          <template #default="scope">{{ scope.row.thirdyear }}</template>
        </el-table-column>

        <el-table-column prop="fourthyear" label="第四年核算" align="center" width="100"
                         v-if="visibleColumns.includes('fourthyear')">
          <template #default="scope">{{ scope.row.fourthyear }}</template>
        </el-table-column>

        <el-table-column prop="fifthyear" label="第五年核算" align="center" width="100"
                         v-if="visibleColumns.includes('fifthyear')">
          <template #default="scope">{{ scope.row.fifthyear }}</template>
        </el-table-column>

        <!--        <el-table-column prop="currentyear" label="当前年度核算" align="center" width="100"
                                 v-if="visibleColumns.includes('currentyear')">
                  <template #default="scope">{{ scope.row.currentyear }}</template>
                </el-table-column>-->
        <el-table-column
            prop="currentyear"
            :label="currentYearLabel"
            align="center"
            width="100"
            v-if="visibleColumns.includes('currentyear')"
        >
          <template #default="scope">{{ scope.row.currentyear }}</template>
        </el-table-column>

        <el-table-column prop="alljidian" label="总绩点" align="center" width="100"
                         v-if="visibleColumns.includes('alljidian')">
          <template #default="scope">{{ scope.row.alljidian }}</template>
        </el-table-column>

        <el-table-column prop="comment" label="备注" align="center" width="120"
                         v-if="visibleColumns.includes('comment')">
          <template #default="scope">{{ scope.row.comment }}</template>
        </el-table-column>
<!--        <el-table-column prop="fileid" label="文档名称" align="center" width="100"/>-->
        <el-table-column prop="fileupload" label="文档下载" align="center" width="100">
          <template #default="scope">
            <el-button class="ml-2" type="success" size="small" @click="dowload(scope.row.fileupload)">下载</el-button>
          </template>
        </el-table-column>
                <el-table-column prop="yearid" label="核算年份"  sortable :sort-orders="['descending', 'ascending']" align="center" width="120"
                                 v-if="visibleColumns.includes('yearid')"
                >
                  <template #default="scope">{{ scope.row.yearid }}</template>
                </el-table-column>
                <el-table-column prop="status" label="审核状态"  align="center" width="100"
                                 v-if="visibleColumns.includes('status')"
                >
                  <template #default="scope">
                    <el-tag v-if="scope.row.status==='待审核'" type="danger">{{scope.row.status}}</el-tag>
                    <el-tag v-if="scope.row.status==='退回修改'" type="warning">{{scope.row.status}}</el-tag>
                    <el-tag v-if="scope.row.status==='审核通过'" type="success">{{scope.row.status}}</el-tag>
                    <span v-else></span>
                  </template>
                </el-table-column>
        <el-table-column prop="updateTime" label="审核时间" align="center" width="100" />
<!--                <el-table-column prop="opinion" label="审核意见"  align="center" width="100"
                                 v-if="visibleColumns.includes('opinion')"
                >
                  <template #default="scope">{{ scope.row.opinion }}</template>
                </el-table-column>-->
        <el-table-column prop="statusid" label="是否划拨绩点" align="center" width="120">
          <template #default="scope">
            <el-switch
                v-model="scope.row.statusid"
                :active-value="0"
                :inactive-value="1"
                inline-prompt
                active-text="是"
                inactive-text="否"
                @change="handleStatusIdChange(scope.row)"
                style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="240">
          <template #default="scope">
            <div class="page-table-editout--layout">
              <div v-permission="'sys:zprojects:update'">
                <el-button
                    type="primary"
                    :icon="Edit"
                    size="small"
                    @click="handleUpdate(scope.row.id)"
                >{{ (!isTeacher) ? '审核' : (scope.row.status === '审核通过' ? '查看' : '编辑') }}
                </el-button>
              </div>
              <div>
                <el-button
                    v-if="scope.row.statusid === 0 && scope.row.status === '审核通过'"
                    type="success"
                    size="small"
                    @click="router.push('/detailky')"
                >绩点划拨</el-button>
              </div>
              <div v-permission="'sys:zprojects:delete'">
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
