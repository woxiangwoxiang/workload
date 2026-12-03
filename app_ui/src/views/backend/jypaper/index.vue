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
  //定义查询值
          //   authorList
          const  author=ref('')
          //   firstauthorList
          const  firstauthor=ref('')
          //   levelList
          const  level=ref('')
          //   yearidList
          const  yearid=ref('')
          //   statusList
          const  status=ref('')
  // 表单数据定义
  const form = reactive({
                  id: undefined,
                  author: undefined,
                  title: undefined,
                  time: undefined,
                  journal: undefined,
                  firstauthor: undefined,
                  cfirstauthor: undefined,
                  level: undefined,
                  workload: 0,
                  remarks: undefined,
                  fileid: undefined,
                  fileupload: undefined,
                  pictureid: undefined,
                  yearid: undefined,
                  status:'待审核',
    updateTime: undefined,
                  opinion: undefined,
    statusid: 1,
    nameid: undefined,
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

                          author: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          title: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          time: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          journal: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          firstauthor: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          cfirstauthor: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

                          level: [{required: true, message: '必选项不能为空', trigger: 'blur'}],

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

    // 新增：自定义校验规则，确保至少一个上传项有值
    /*checkUploadRequired: [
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
    /*remarks: [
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
    const res = await request.get(`/jypaper/${id}`)
    Object.assign(form, res.data)












    //响应式数组
    imgListpictureid  .value=JSON.parse(form. pictureid)



  }
  // 定义响应式数据
  const nickname = ref('');
  const roles = ref([]);

  // 获取用户信息和角色列表
  const fetchAuthInfo = async () => {
    try {
      const res = await request.get('/jypaper/authInfo');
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
    await request.delete(`/jypaper/${id}`)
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
    await request.delete(`/jypaper/batch/${ids}`)
    ElMessage({
      showClose: true,
      message: '批量删除成功',
      type: 'success'
    })
    await load()
  }

  // 分页查询方法（初始化方法，页面加载成功以后就调用的方法）
  const load = async () => {
    const res = await request.get('/jypaper/page', {
      params: {

        pageNum: pageNum.value,
        pageSize: pageSize.value,
    author:author.value,
    firstauthor:firstauthor.value,
    level:level.value,
    yearid:yearid.value,
    status:status.value,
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
        author.value=''
        firstauthor.value=''
        level.value=''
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
        url: form.id ? `/jypaper/${form.id}` : '/jypaper',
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
          url: form.id ? `/jypaper/${form.id}` : '/jypaper',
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
    await request.put(`/jypaper/${row.id}`, {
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
    await request.post('/jypaper/batch/upload', fd, {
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
          url: `/jypaper/batch/export/${ids}`,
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
                        author: undefined,
                        title: undefined,
                        time: undefined,
                        journal: undefined,
                        firstauthor: undefined,
                        cfirstauthor: undefined,
                        level: undefined,
                        workload: 0,
                        remarks: undefined,
                        fileid: undefined,
                        fileupload: undefined,
                        pictureid: undefined,
                        yearid: undefined,
                        status:'待审核',
          updateTime: undefined,
                        opinion: undefined,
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
        label-width="170px"
        label-position="left"
        class="ruleForm"
        :size="formSize"
        status-icon
        :disabled="isTeacher && form.status === '审核通过'"
    >

                      <el-form-item label="作者（署名情况）" prop="author">
                        <el-input v-model="form.author" placeholder="请填写作者姓名"/>
                      </el-form-item>

                      <el-form-item label="论文题目" prop="title">
                        <el-input v-model="form.title" placeholder="请填写论文题目" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="发表时间、ISSN" prop="time">
                        <el-input v-model="form.time" placeholder="请填写发表时间、ISSN"/>
                      </el-form-item>

                      <el-form-item label="发表刊物/卷期页" prop="journal">
                        <el-input v-model="form.journal" placeholder="请填写发表刊物/卷期页"/>
                      </el-form-item>

                      <el-form-item label="第一作者及其署名单位" prop="firstauthor">
                        <el-input v-model="form.firstauthor" placeholder="请填写第一作者及其署名单位" type="textarea" rows="3"/>
                      </el-form-item>

                      <el-form-item label="通讯作者及其署名单位" prop="cfirstauthor">
                        <el-input v-model="form.cfirstauthor" placeholder="请填写通讯作者及其署名单位"/>
                      </el-form-item>

                      <el-form-item label="刊物级别" prop="level">
                        <el-input v-model="form.level" placeholder="请填写刊物级别"/>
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

      <el-form-item label="绩点" prop="workload">
        <el-input-number min="0" :step="0.01" v-model="form.workload"/>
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
    如绩点划拨请勾选按钮为绿色，待审核通过后在操作栏点击绩点划拨按钮。
        </span>
      </el-form-item>-->
      <el-form-item label="填报人" prop="nameid">
        <el-input v-model="form.nameid" :disabled/>
        <span style="color: red; font-size: 12px; margin-top: 5px; display: block;">
    填报人默认为当前登录用户，若不划拨，绩点直接全部分配给填报人。
        </span>
      </el-form-item>

      <el-form-item label="填报人工号" prop="employeeid">
        <el-input v-model="form.employeeid" :disabled/>
      </el-form-item>

      <el-form-item label="文档名称" prop="fileid">
        <el-input v-model="form.fileid" disabled/>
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


<!--                      <el-form-item label="审核状态" prop="status">
                        <el-input v-model="form.status"/>
                      </el-form-item>-->
      <el-form-item label="备注" prop="remarks">
        <el-input v-model="form.remarks" placeholder="如需备注请输入" type="textarea" rows="3"/>
      </el-form-item>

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
                          <el-input v-model="author" placeholder="输入作者（署名情况）"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="firstauthor" placeholder="输入第一作者及其署名单位"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="level" placeholder="输入刊物级别"/>
                        </el-form-item>




                        <el-form-item label-width="5px">
                          <el-input v-model="yearid" placeholder="输入核算年份"/>
                        </el-form-item>




<!--                        <el-form-item label-width="5px">
                          <el-input v-model="status" placeholder="输入审核状态"/>
                        </el-form-item>-->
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
            </el-form-item>
          </el-col>
        </el-row>

      </el-form>
    </el-col>
    <!-- 新增和批量按钮 -->
    <el-col class="page-operate--layout">
      <!--   新增   -->
      <div v-permission="'sys:jypaper:add'">
        <el-button type="primary" :icon="Plus" @click="handleAdd" size="small" plain
        >新增
        </el-button>
      </div>
      <!--   批量导入   -->
      <div v-permission="'sys:jypaper:batch:upload'">
        <el-upload action="" :before-upload="beforeBatchUpload" :show-file-list="true">
          <el-button type="success" :icon="Upload" size="small" plain>批量导入</el-button>
        </el-upload>
      </div>
      <!--   批量删除   -->
      <div v-permission="'sys:jypaper:batch:delete'">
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

      <div v-permission="'sys:jypaper:batch:export'">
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
        <el-table-column prop="author" label="作者（署名情况）" align="center"  width="150"  />
        <el-table-column prop="title" label="论文题目" align="center"  width="120"  />
        <el-table-column prop="time" label="发表时间、ISSN" align="center"  width="120"  />
        <el-table-column prop="journal" label="发表刊物/卷期页"  align="center"  width="130" />
        <el-table-column prop="firstauthor" label="第一作者及其署名单位"  align="center"  width="120" />
        <el-table-column prop="cfirstauthor" label="通讯作者及其署名单位"  align="center"  width="120" />
        <el-table-column prop="level" label="刊物级别"  align="center"  width="100" />
        <el-table-column prop="workload" label="绩点"  align="center"  width="70" />
        <el-table-column prop="remarks" label="备注"  align="center"  width="70" />
<!--        <el-table-column label="文档名称" align="center" width="100">
          <template #default="scope">
            <span>{{ scope.row.fileid }}</span>
          </template>
        </el-table-column>-->
        <el-table-column prop="fileupload" label="文档下载" align="center" width="100">
          <template #default="scope">
            <el-button class="ml-2" type="success" size="small" @click="dowload(scope.row.fileupload)">下载</el-button>
          </template>
        </el-table-column>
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
        <el-table-column prop="yearid" label="核算年份" sortable :sort-orders="['descending', 'ascending']" align="center" width="120"/>
        <el-table-column prop="status" label="审核状态" align="center" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status==='待审核'" type="danger">{{scope.row.status}}</el-tag>
            <el-tag v-if="scope.row.status==='退回修改'" type="warning">{{scope.row.status}}</el-tag>
            <el-tag v-if="scope.row.status==='审核通过'" type="success">{{scope.row.status}}</el-tag>
            <span v-else></span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="审核时间" align="center" width="100" />
<!--        <el-table-column prop="opinion" label="审核意见"  align="center" width="120"/>-->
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
              <div v-permission="'sys:jypaper:update'">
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
                    @click="router.push('/detailjy')"
                >绩点划拨</el-button>
              </div>
              <div v-permission="'sys:jypaper:delete'">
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
