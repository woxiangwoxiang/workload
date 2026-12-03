<script setup >
import {computed, reactive, ref} from 'vue'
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
          //   directoryList
          const  directory=ref('')
          //   belongingnameList
          const  belongingname=ref('')
          //   allocatorList
          const  allocator=ref('')
          //   recipientList
          const  recipient=ref('')
          //   statusList
          const  status=ref('')
          //   yearidList
          const  yearid=ref('')

  // 表单数据定义
  const form = reactive({
                  id: undefined,
                  directory: undefined,
                  belongingname: undefined,
                  allocator: undefined,
                  allocationtime: undefined,
                  workload: 0,
                  recipient: undefined,
                  status:'待审核',
                  fileid: undefined,
                  fileupload: undefined,
                  remarks: undefined,
                  yearid: undefined,
                  pictureid: undefined,
                  opinion: undefined,
    department: undefined,
    updateTime: undefined,
    allocatorid: undefined,
    employeeid: undefined,
  })
  // 遍历多图片上传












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

                          directory: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          belongingname: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          /*allocator: [{required: true, message: '必选项不能为空', trigger: 'blur'}],*/

                      allocationtime: [{required: true, message: '必选项不能为空', trigger: 'change'}],
                          workload: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          recipient: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          yearid: [{required: true, message: '必选项不能为空', trigger: 'blur'}],
    department: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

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
    const res = await request.get(`/detailjx/${id}`)
    Object.assign(form, res.data)












    //响应式数组
    imgListpictureid  .value=JSON.parse(form. pictureid)

  }
const rolePerms = ref([])

const loadRolePerms = async () => {
  try {
    const res = await request.get('/detailjx/authInfo')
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
  // 单个删除方法
  const handleDel = async (id) => {
    await request.delete(`/detailjx/${id}`)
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
    await request.delete(`/detailjx/batch/${ids}`)
    ElMessage({
      showClose: true,
      message: '批量删除成功',
      type: 'success'
    })
    await load()
  }

  // 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
  const load = async () => {
    const res = await request.get('/detailjx/page', {
      params: {

        pageNum: pageNum.value,
        pageSize: pageSize.value,
    directory:directory.value,
    belongingname:belongingname.value,
    allocator:allocator.value,
    recipient:recipient.value,
    status:status.value,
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
        directory.value=''
        belongingname.value=''
        allocator.value=''
        recipient.value=''
        status.value=''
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
        url: form.id ? `/detailjx/${form.id}` : '/detailjx',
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

    // 设置状态为审核通过
    // 设置状态基于角色
    if (!isTeacher.value) {
      form.status = '审核通过'
    } else {
      form.status = '待审核'
    }



    if (imgListpictureid.value && imgListpictureid.value.length > 0) {
      form.pictureid = JSON.stringify(imgListpictureid.value)
    } else {
      form.pictureid = ''
    }




    await formEl.validate(async (valid, fields) => {
      if (valid) {
        await request({
          method: form.id ? 'put' : 'post',
          url: form.id ? `/detailjx/${form.id}` : '/detailjx',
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
    await request.post('/detailjx/batch/upload', fd, {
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
          url: `/detailjx/batch/export/${ids}`,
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
                        directory: undefined,
                        belongingname: undefined,
                        allocator: undefined,
                        allocationtime: undefined,
                        workload: undefined,
                        recipient: undefined,
                        status:'待审核',
                        fileid: undefined,
                        fileupload: undefined,
                        remarks: undefined,
                        yearid: undefined,
                        pictureid: undefined,
                        opinion: undefined,
          department: undefined,
          updateTime: undefined,
          allocatorid: undefined,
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
        label-width="150px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="isTeacher && form.status==='审核通过'"
    >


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

      <el-form-item label="所属目录" prop="directory">
        <el-select v-model="form.directory" clearable filterable placeholder="请输入所属目录"  @change="load">
          <el-option label="本科教学工作量" value="本科教学工作量"></el-option>
          <el-option label="研究生教学工作量" value="研究生教学工作量"></el-option>
          <el-option label="毕业设计" value="毕业设计"></el-option>
          <el-option label="导师指导工作量" value="导师指导工作量"></el-option>
        </el-select>
      </el-form-item>

      <el-form-item label="所属名称" prop="belongingname">
        <el-input v-model="form.belongingname" placeholder="请输入所属名称" type="textarea" rows="3"/>
        <span style="color: red; margin-left: 10px;">
                        1.毕业设计填写第一导师姓名<br/>
                        2.导师指导工作量填写导师姓名<br/>
                        3.本科生教学工作量填写教学班名称<br/>
                        4.研究生教学工作量填写教学班名称
                        </span>
      </el-form-item>

      <el-form-item label="划拨人" prop="allocator">
        <el-input v-model="form.allocator" :disabled/>
        <span style="color: red; margin-left: 10px;">
                        系统自动填充划拨人姓名、工号
                        </span>
      </el-form-item>
      <el-form-item label="划拨人工号" prop="allocatorid">
        <el-input v-model="form.allocatorid" :disabled/>
      </el-form-item>



      <el-form-item label="划拨时间" prop="allocationtime">
        <el-date-picker
            v-model="form.allocationtime"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="请选择日期"
            size="default"
        />
      </el-form-item>
      <el-form-item label="划拨绩点数量" prop="workload">
        <el-input-number min="0" :step="0.01" v-model="form.workload"/>
        <span style="color: red; margin-left: 10px;">
                        请确保划拨绩点数量符合学院工作量计算办法！
                        </span>
      </el-form-item>

<!--      <el-form-item label="接收人" prop="recipient">
        <el-input v-model="form.recipient"/>
      </el-form-item>-->
      <el-form-item label="接收人" prop="recipient">
        <el-select v-model="form.recipient" clearable filterable placeholder="请选择接收人姓名">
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
      <el-form-item label="接收人工号" prop="employeeid">
        <el-input v-model="form.employeeid"/>
      </el-form-item>

      <el-form-item label="核算年份" prop="yearid">
        <el-date-picker
            v-model="form.yearid"
            type="year"
            value-format="YYYY"
            placeholder="请选择核算年份"
            size="default"      style="width: 150px;"
        ></el-date-picker>
      </el-form-item>
      <!--                      <el-form-item label="审核状态" prop="status">
                              <el-input v-model="form.status"/>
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
    支持格式：png、jpg、jpeg、gif 等图片格式，支持多图上传，拖拽上传！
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

      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" type="textarea" rows="3"/>
      </el-form-item>
      <span style="color: #409eff; display: block; text-align: center; font-weight: bold;">
  ----------请填写审核意见----------
      </span>
      <br/>
      <el-form-item label="审核意见" prop="opinion" >
        <el-input v-model="form.opinion" type="textarea" rows="5" :disabled="isTeacher"/>
      </el-form-item>


    </el-form>
    <template #footer>
      <div class="el-drawer__footer-container--line">
        <el-button @click="handleResetForm(ruleFormRef)">关闭</el-button>
        <el-button v-if="!isTeacher" type="danger" @click="handleReturnForModification(ruleFormRef)">退回修改</el-button>
        <el-button type="primary" v-if="form.status!=='审核通过'" @click="handleSubmitForm(ruleFormRef)"> {{ !isTeacher ? '审核通过' : (isTeacher ? '提交' : '提交') }} </el-button>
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
              <el-select v-model="directory" clearable filterable placeholder="输入所属目录"  @change="load">
                <el-option label="本科教学工作量" value="本科教学工作量" style="font-weight: bold"></el-option>
                <el-option label="研究生教学工作量" value="研究生教学工作量" style="font-weight: bold"></el-option>
                <el-option label="毕业设计" value="毕业设计" style="font-weight: bold"></el-option>
                <el-option label="导师指导工作量" value="导师指导工作量" style="font-weight: bold"></el-option>
              </el-select>
            </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="belongingname" placeholder="输入所属名称"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="allocator" placeholder="输入划拨人"/>
                        </el-form-item>




            <el-form-item label-width="5px">
              <el-select v-model="recipient" clearable filterable placeholder="请输入接收人姓名" @change="load">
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
              <el-radio-group v-model="status" size="large" fill="#6cf" @change="load">
                <el-radio-button label="待审核" value="待审核" />
                <el-radio-button label="审核通过" value="审核通过" />
                <el-radio-button label="退回修改" value="退回修改" />
              </el-radio-group>
            </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="yearid" placeholder="请输入核算年份"/>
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
      <div v-permission="'sys:detailjx:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:detailjx:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:detailjx:batch:delete'">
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

      <div v-permission="'sys:detailjx:batch:export'">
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
          :default-sort="{prop: 'yearid', order: 'descending'}"
      >
        <el-table-column type="selection" width="55"/>
        <el-table-column type="index"  label="序号" align="center"  width="70"  />
        <el-table-column prop="department" label="归属部门"  align="center"  width="100"/>
        <el-table-column prop="directory" label="所属目录"  align="center"  width="100"/>
        <el-table-column prop="belongingname" label="所属名称"  align="center"  width="120"/>
        <el-table-column prop="allocator" label="划拨人"  align="center"  width="100"/>
        <el-table-column prop="allocationtime" label="划拨时间"  align="center"  width="100"/>
        <el-table-column prop="workload" label="划拨绩点数量"  align="center"  width="110"/>
        <el-table-column prop="recipient" label="接收人"  align="center"  width="100"/>

        <el-table-column prop="fileid" label="文档名称"  align="center"  width="100"/>
        <el-table-column prop="fileupload" label="文档下载" align="center"  width="100">
          <template #default="scope">
            <el-button class="ml-2" type="success" size="small" @click="dowload(scope.row.fileupload)">下载</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注"  align="center"  width="100"/>
        <el-table-column prop="yearid" label="核算年份" sortable align="center" width="120" :sort-orders="['descending', 'ascending']" />
        <el-table-column prop="status" label="审核状态" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status==='待审核'" type="danger">{{scope.row.status}}</el-tag>
            <el-tag v-if="scope.row.status==='退回修改'" type="warning">{{scope.row.status}}</el-tag>
            <el-tag v-if="scope.row.status==='审核通过'" type="success">{{scope.row.status}}</el-tag>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="审核时间"  align="center"  width="100"/>
        <!--                <el-table-column prop="pictureid" label="佐证材料图片" align="center">
                          <template #default="scope">
                            <el-image
                                style="width: 50px; height: 50px"
                                :src="JSON.parse(scope.row.pictureid).map(item=>item.url)[0]"
                                :preview-src-list="JSON.parse(scope.row.pictureid).map(item=>item.url)"
                                :zoom-rate="1.2"
                                :max-scale="7"
                                :preview-teleported="true"
                                :min-scale="0.2"
                                :initial-index="0"
                                fit="contain"
                            />
                          </template>
                        </el-table-column>-->
        <el-table-column prop="opinion" label="审核意见"  align="center" width="120"/>
        <el-table-column label="操作" align="center" width="240">
          <template #default="scope">
            <div class="page-table-editout--layout">
              <div v-permission="'sys:detailjx:update'">
                <el-button
                    type="primary"
                    :icon="Edit"
                    size="small"
                    @click="handleUpdate(scope.row.id)"
                >{{ (!isTeacher) ? '审核' : (isTeacher ? '编辑' : '编辑') }}
                </el-button>
              </div>
              <div v-permission="'sys:detailjx:delete'">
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
