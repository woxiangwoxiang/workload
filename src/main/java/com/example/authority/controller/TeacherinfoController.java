package com.example.authority.controller;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.authority.common.Result;
import com.example.authority.entity.*;
import com.example.authority.entity.dto.Options;
import com.example.authority.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.*;
import java.time.LocalDateTime;


/**
 * @program: authority-2026.0.3
 * @ClassName:TeacherinfoController
 * @description: TeacherinfoController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教师信息 前端控制器")
    @RestController
@RequestMapping("/teacherinfo")
    public class TeacherinfoController {

    @Resource
    private TeacherinfoService teacherinfoService;
    @Resource
    private UserService userService;
    @Resource
    private KysummaryService kysummaryService;
    @Resource
    private JysummaryService jysummaryService;
    @Resource
    private JxsummaryService jxsummaryService;
    @Resource
    private MsworkloadService msworkloadService;
    @Resource
    private FeeinfoService feeinfoService;

    @GetMapping("/authInfo")
    public Result<Map<String, Object>> getAuthInfo() {
        String nickname = userService.getUserInfo().getNickname();
        List<String> roles = StpUtil.getRoleList();

        Map<String, Object> data = new HashMap<>();
        data.put("nickname", nickname);
        data.put("roles", roles);

        return Result.success(data);
    }

    /**
     * 新增
     *
     * @param teacherinfo
     * @return
     */
    @Operation(summary = "新增")
    @PostMapping
    public Result save(@RequestBody Teacherinfo teacherinfo) {
        // 校验年份和姓名唯一性
        LambdaQueryWrapper<Teacherinfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Teacherinfo::getYearid, teacherinfo.getYearid())
                .eq(Teacherinfo::getName, teacherinfo.getName())
                .eq(Teacherinfo::getEmployeeid, teacherinfo.getEmployeeid());


        if (teacherinfoService.count(queryWrapper) > 0) {
            return Result.error("该年份下已存在相同姓名和工号的教师记录");
        }
        //把其它系统汇总的绩点填充到教师信息中
        if (ObjectUtil.isNotEmpty(teacherinfo.getName())) {
            // 查询该教师的所有 kysummaryService 记录
            List<Kysummary> kysummary = kysummaryService.list(new LambdaQueryWrapper<Kysummary>()
                    .eq(Kysummary::getEmployeeid, teacherinfo.getEmployeeid())
                    .eq(Kysummary::getNowyear, teacherinfo.getYearid())
            );
            // 查询该教师的所有 jysummaryService 记录
            List<Jysummary> jysummary = jysummaryService.list(new LambdaQueryWrapper<Jysummary>()
                    .eq(Jysummary::getEmployeeid, teacherinfo.getEmployeeid())
                    .eq(Jysummary::getNowyear, teacherinfo.getYearid())
            );

            double pointkysummary = 0;
            if (ObjectUtil.isNotEmpty(kysummary)) {
                pointkysummary = kysummary.get(0).getSummary();
            }
            double pointjysummary = 0;
            if (ObjectUtil.isNotEmpty(jysummary)) {
                pointjysummary = jysummary.get(0).getSummary();
            }

            teacherinfo.setResearchpoints(pointkysummary + pointjysummary);
            // 查询该教师的所有 msworkloadService 记录
            List<Msworkload> msworkload = msworkloadService.list(new LambdaQueryWrapper<Msworkload>()
                    .eq(Msworkload::getEmployeeid, teacherinfo.getEmployeeid())
                    .eq(Msworkload::getYearid, teacherinfo.getYearid())
            );
            double pointmsworkload = 0;
            if (ObjectUtil.isNotEmpty(msworkload)) {
                pointmsworkload = msworkload.get(0).getWorkload();
            }
            teacherinfo.setMspoints(pointmsworkload);
            // 查询该教师的所有 feeinfoService 记录
            List<Feeinfo> feeinfo = feeinfoService.list(new LambdaQueryWrapper<Feeinfo>()
                    .eq(Feeinfo::getEmployeeid, teacherinfo.getEmployeeid())
                    .eq(Feeinfo::getYearid, teacherinfo.getYearid())
            );
            double pointfeeinfo = 0;
            if (ObjectUtil.isNotEmpty(feeinfo)) {
                pointfeeinfo = feeinfo.get(0).getMoney();
            }
            teacherinfo.setCompensation(pointfeeinfo);

            // 查询该教师的所有 jxsummaryService 记录
            List<Jxsummary> jxsummary = jxsummaryService.list(new LambdaQueryWrapper<Jxsummary>()
                    .eq(Jxsummary::getEmployeeid, teacherinfo.getEmployeeid())
                    .eq(Jxsummary::getNowyear, teacherinfo.getYearid())
            );

            double pointjxsummary = 0;
            if (ObjectUtil.isNotEmpty(jxsummary)) {
                pointjxsummary = jxsummary.get(0).getSummary();
            }
            teacherinfo.setTeachingpoints(pointjxsummary);
            //合计超工作量绩点 = (教学工作量基准 + 研究工作量基准 + 管理服务工作量基准) - (年度教学绩点 + 年度研究绩点 + 年度管理服务绩点)
            teacherinfo.setExcesspoints(teacherinfo.getTeachingpoints() + teacherinfo.getResearchpoints() + teacherinfo.getMspoints()
                    - teacherinfo.getTeachingstandard() - teacherinfo.getResearchstandard() - teacherinfo.getMsstandard());
        }

        return Result.success(teacherinfoService.save(teacherinfo));
    }

    /**
     * 修改
     *
     * @param teacherinfo
     * @return
     */
    @Operation(summary = "修改")
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody Teacherinfo teacherinfo) {
        // 校验年份和姓名唯一性（排除当前记录）
        LambdaQueryWrapper<Teacherinfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Teacherinfo::getYearid, teacherinfo.getYearid())
                .eq(Teacherinfo::getName, teacherinfo.getName())
                .eq(Teacherinfo::getEmployeeid, teacherinfo.getEmployeeid())
                .ne(Teacherinfo::getId, id);

        if (teacherinfoService.count(queryWrapper) > 0) {
            return Result.error("该年份下已存在相同姓名和工号的教师记录");
        }
//如果有数据未填写，则设置该列为0
        teacherinfo.setTeachingstandard(ObjectUtil.isNotEmpty(teacherinfo.getTeachingstandard()) ? teacherinfo.getTeachingstandard() : 0);
        teacherinfo.setResearchstandard(ObjectUtil.isNotEmpty(teacherinfo.getResearchstandard()) ? teacherinfo.getResearchstandard() : 0);
        teacherinfo.setMsstandard(ObjectUtil.isNotEmpty(teacherinfo.getMsstandard()) ? teacherinfo.getMsstandard() : 0);
        teacherinfo.setTeachingpoints(ObjectUtil.isNotEmpty(teacherinfo.getTeachingpoints()) ? teacherinfo.getTeachingpoints() : 0);
        teacherinfo.setResearchpoints(ObjectUtil.isNotEmpty(teacherinfo.getResearchpoints()) ? teacherinfo.getResearchpoints() : 0);
        teacherinfo.setMspoints(ObjectUtil.isNotEmpty(teacherinfo.getMspoints()) ? teacherinfo.getMspoints() : 0);
        teacherinfo.setCompensation(ObjectUtil.isNotEmpty(teacherinfo.getCompensation()) ? teacherinfo.getCompensation() : 0);
        teacherinfo.setExcesspoints(ObjectUtil.isNotEmpty(teacherinfo.getExcesspoints()) ? teacherinfo.getExcesspoints() : 0);

        //把其它系统汇总的绩点填充到教师信息中
            // 查询该教师的所有 kysummaryService 记录
            List<Kysummary> kysummary = kysummaryService.list(new LambdaQueryWrapper<Kysummary>()
                    .eq(Kysummary::getName, teacherinfo.getName())
                    .eq(Kysummary::getNowyear, teacherinfo.getYearid())
            );
            // 查询该教师的所有 jysummaryService 记录
            List<Jysummary> jysummary = jysummaryService.list(new LambdaQueryWrapper<Jysummary>()
                    .eq(Jysummary::getName, teacherinfo.getName())
                    .eq(Jysummary::getNowyear, teacherinfo.getYearid())
            );
            double pointkysummary = 0;
            if (ObjectUtil.isNotEmpty(kysummary)) {
                pointkysummary = kysummary.get(0).getSummary();
            }
            double pointjysummary = 0;
            if (ObjectUtil.isNotEmpty(jysummary)) {
                pointjysummary = jysummary.get(0).getSummary();
            }

            teacherinfo.setResearchpoints(pointkysummary + pointjysummary);
            // 查询该教师的所有 msworkloadService 记录
            List<Msworkload> msworkload = msworkloadService.list(new LambdaQueryWrapper<Msworkload>()
                    .eq(Msworkload::getName, teacherinfo.getName())
                    .eq(Msworkload::getYearid, teacherinfo.getYearid())
            );
            double pointmsworkload = 0;
            if (ObjectUtil.isNotEmpty(msworkload)) {
                pointmsworkload = msworkload.get(0).getWorkload();
            }
            teacherinfo.setMspoints(pointmsworkload);
            // 查询该教师的所有 feeinfoService 记录
            List<Feeinfo> feeinfo = feeinfoService.list(new LambdaQueryWrapper<Feeinfo>()
                    .eq(Feeinfo::getName, teacherinfo.getName())
                    .eq(Feeinfo::getYearid, teacherinfo.getYearid())
            );
            double pointfeeinfo = 0;
            if (ObjectUtil.isNotEmpty(feeinfo)) {
                pointfeeinfo = feeinfo.get(0).getMoney();
            }
            teacherinfo.setCompensation(pointfeeinfo);

            // 查询该教师的所有 jxsummaryService 记录
            List<Jxsummary> jxsummary = jxsummaryService.list(new LambdaQueryWrapper<Jxsummary>()
                    .eq(Jxsummary::getName, teacherinfo.getName())
                    .eq(Jxsummary::getNowyear, teacherinfo.getYearid())
            );

            double pointjxsummary = 0;
            if (ObjectUtil.isNotEmpty(jxsummary)) {
                pointjxsummary = jxsummary.get(0).getSummary();
            }
            teacherinfo.setTeachingpoints(pointjxsummary);
            //合计超工作量绩点 = (教学工作量基准 + 研究工作量基准 + 管理服务工作量基准) - (年度教学绩点 + 年度研究绩点 + 年度管理服务绩点)
            teacherinfo.setExcesspoints(teacherinfo.getTeachingpoints() + teacherinfo.getResearchpoints() + teacherinfo.getMspoints()
                    - teacherinfo.getTeachingstandard() - teacherinfo.getResearchstandard() - teacherinfo.getMsstandard());






            return Result.success(teacherinfoService.updateById(teacherinfo));
    }

    /**
     * 查询所有Teacherinfo
     *
     * @return
     */
    @Operation(summary = "查询所有Teacherinfo")
    @GetMapping
    public Result findAll() {
        // 获取所有教师信息
        List<Teacherinfo> allTeachers = teacherinfoService.list();

        // 创建部门分类映射
        Map<String, Options> departmentMap = new HashMap<>();

        // 遍历所有教师，按部门分类
        for (Teacherinfo teacher : allTeachers) {
            String department = teacher.getDepartment();

            // 如果该部门还未创建父级选项，则创建
            if (!departmentMap.containsKey(department)) {
                Options parentOption = new Options().toBuilder()
                        .label(department)
                        .value(department)
                        .build();
                departmentMap.put(department, parentOption);
            }

            // 为每个教师创建子级选项并添加到对应部门下
            Options childOption = new Options().toBuilder()
                    .label(teacher.getName())
                    .value(teacher.getId().toString())
                    .build();
            departmentMap.get(department).getChildren().add(childOption);
        }

        // 将分类后的数据转换为列表
        List<Options> optionsList = new ArrayList<>(departmentMap.values());

        return Result.success(optionsList);
        /*return Result.success(teacherinfoService.list());*/
    }

    /**
     * 获取单个
     *
     * @param id
     * @return
     */
    @Operation(summary = "获取单个")
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id) {
        return Result.success(teacherinfoService.getById(id));
    }

    /**
     * 分页显示
     *
     * @param
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Operation(summary = "分页显示")
    @GetMapping("/page")
    public Result findPage(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String department,
            @RequestParam(defaultValue = "") String evaluationtype,
            @RequestParam(defaultValue = "") String positionlevel,
            @RequestParam(defaultValue = "") String evaluationmonth,
            @RequestParam(defaultValue = "") String yearid,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        LambdaQueryWrapper<Teacherinfo> queryWrapper = new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(name)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getName, name);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getDepartment, department);
        }
        if (StrUtil.isNotEmpty(evaluationtype)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getEvaluationtype, evaluationtype);
        }
        if (StrUtil.isNotEmpty(positionlevel)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getPositionlevel, positionlevel);
        }
        if (StrUtil.isNotEmpty(evaluationmonth)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getEvaluationmonth, evaluationmonth);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Teacherinfo::getYearid, yearid);
        }
        //admin和user看所有记录，其他人只能看自己的信息
        /*if(StpUtil.hasRole("teacher")){
            queryWrapper.eq(Teacherinfo::getName, userService.getUserInfo().getNickname());
        }
        if(StpUtil.hasRole("user1")){
            queryWrapper.eq(Teacherinfo::getName, userService.getUserInfo().getNickname());
        }*/
        if (!(StpUtil.hasRole("admin") || StpUtil.hasRole("user"))) {
            queryWrapper.eq(Teacherinfo::getEmployeeid, userService.getUserInfo().getUsername());
        }
        queryWrapper.orderByDesc(Teacherinfo::getId);
        return Result.success(teacherinfoService.page(new Page<>(pageNum, pageSize), queryWrapper));

    }

    /**
     * 单个删除
     *
     * @param id
     * @return
     */
    @Operation(summary = "单个删除")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        return Result.success(teacherinfoService.removeById(id));
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @Operation(summary = "批量删除")
    @DeleteMapping("/batch/{ids}")
    @Transactional
    public Result deleteByIds(@PathVariable String[] ids) {
        return Result.success(teacherinfoService.removeByIds(Arrays.asList(ids)));
    }

    /**
     * 批量导出
     * 使用的技术为alibaba下面的easyexcel
     * 写数据
     *
     * @param ids
     * @return
     */
    @Operation(summary = "批量导出")
    @GetMapping("/batch/export/{ids}")
    public void exportByIds(@PathVariable String[] ids, HttpServletResponse response) throws IOException {

        List<Teacherinfo> list = teacherinfoService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("teacherinfo导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Teacherinfo.class).sheet("sheel1").doWrite(list);

    }

    /**
     * 批量导入
     * 使用的技术为alibaba下面的easyexcel
     * 读数据
     *
     * @param
     */
/*
@Operation(summary = "批量导入")
@PostMapping("/batch/upload")
public Result writeExcel(MultipartFile file) throws IOException {
        EasyExcel.read(file.getInputStream(), Teacherinfo.class, new PageReadListener<Teacherinfo>(dataList -> {
        dataList.forEach(entity -> teacherinfoService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }*/
/*    @Operation(summary = "批量导入")
    @PostMapping("/batch/upload")
    public Result writeExcel(MultipartFile file) throws IOException {
        List<Teacherinfo> dataList = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), Teacherinfo.class, new PageReadListener<Teacherinfo>(list -> {
            // 改变Lambda表达式的参数名为 list，避免与外层 dataList 冲突
            for (Teacherinfo entity : list) {
                entity.setId(null); // 清除ID，避免重复
                dataList.add(entity);
            }
        })).sheet().doRead();

        // 校验批量导入的数据中是否存在同一年份的重复姓名
        Map<String, Set<String>> yearNameMap = new HashMap<>();
        List<String> errorMessages = new ArrayList<>();

        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String name = teacherinfo.getName();

            if (yearId == null || name == null) {
                continue;
            }

            yearNameMap.computeIfAbsent(yearId, k -> new HashSet<>());
            if (!yearNameMap.get(yearId).add(name)) {
                errorMessages.add("年份：" + yearId + "，姓名：" + name + " 已存在重复记录");
            }
        }

        // 如果有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 如果没有重复记录，保存数据
        dataList.forEach(entity -> teacherinfoService.save(entity));

        return Result.success();
    }*/
 /*   @Operation(summary = "批量导入")
    @PostMapping("/batch/upload")
    public Result writeExcel(MultipartFile file) throws IOException {
        List<Teacherinfo> dataList = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), Teacherinfo.class, new PageReadListener<Teacherinfo>(list -> {
            // 改变Lambda表达式的参数名为 list，避免与外层 dataList 冲突
            for (Teacherinfo entity : list) {
                entity.setId(null); // 清除ID，避免重复
                dataList.add(entity);
            }
        })).sheet().doRead();

        // 校验批量导入的数据中是否存在同一年份的重复姓名
        Map<String, Set<String>> yearNameMap = new HashMap<>();
        List<String> errorMessages = new ArrayList<>();

        // 先校验导入文件内部的重复
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String name = teacherinfo.getName();

            if (yearId == null || name == null) {
                continue;
            }

            yearNameMap.computeIfAbsent(yearId, k -> new HashSet<>());
            if (!yearNameMap.get(yearId).add(name)) {
                errorMessages.add("年份：" + yearId + "，姓名：" + name + " 在导入文件中已存在重复记录");
            }
        }

        // 再校验导入数据与数据库中已有数据的冲突
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 查询数据库中已有的教师信息
        LambdaQueryWrapper<Teacherinfo> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.select(Teacherinfo::getYearid, Teacherinfo::getName);
        List<Teacherinfo> existingTeachers = teacherinfoService.list(existingWrapper);

        // 构建已有数据的映射
        Map<String, Set<String>> existingYearNameMap = new HashMap<>();
        for (Teacherinfo existingTeacher : existingTeachers) {
            String yearId = existingTeacher.getYearid();
            String name = existingTeacher.getName();

            if (yearId != null && name != null) {
                existingYearNameMap.computeIfAbsent(yearId, k -> new HashSet<>()).add(name);
            }
        }

        // 检查导入数据与已有数据的冲突
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String name = teacherinfo.getName();

            if (yearId == null || name == null) {
                continue;
            }

            if (existingYearNameMap.containsKey(yearId) && existingYearNameMap.get(yearId).contains(name)) {
                errorMessages.add("年份：" + yearId + "，姓名：" + name + " 在数据库中已存在，不能重复导入");
            }
        }

        // 如果有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 如果没有重复记录，保存数据
        dataList.forEach(entity -> teacherinfoService.save(entity));

        return Result.success();
    }*/
    /*@Operation(summary = "批量导入")
    @PostMapping("/batch/upload")
    public Result writeExcel(MultipartFile file) throws IOException {
        List<Teacherinfo> dataList = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), Teacherinfo.class, new PageReadListener<Teacherinfo>(list -> {
            // 改变Lambda表达式的参数名为 list，避免与外层 dataList 冲突
            for (Teacherinfo entity : list) {
                entity.setId(null); // 清除ID，避免重复
                dataList.add(entity);
            }
        })).sheet().doRead();

        // 校验批量导入的数据中是否存在同一年份、姓名和工号的重复记录
        Set<String> uniqueKeyInFile = new HashSet<>();
        List<String> errorMessages = new ArrayList<>();

        // 先校验导入文件内部的重复
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String name = teacherinfo.getName();
            String employeeId = teacherinfo.getEmployeeid();

            if (yearId == null || name == null || employeeId == null) {
                continue;
            }

            String uniqueKey = yearId + "_" + name + "_" + employeeId;
            if (!uniqueKeyInFile.add(uniqueKey)) {
                errorMessages.add("年份：" + yearId + "，姓名：" + name + "，工号：" + employeeId + " 在导入文件中已存在重复记录");
            }
        }

        // 如果文件内有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 查询数据库中已有的教师信息
        LambdaQueryWrapper<Teacherinfo> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.select(Teacherinfo::getYearid, Teacherinfo::getName, Teacherinfo::getEmployeeid);
        List<Teacherinfo> existingTeachers = teacherinfoService.list(existingWrapper);

        // 构建已有数据的映射
        Set<String> existingUniqueKeys = new HashSet<>();
        for (Teacherinfo existingTeacher : existingTeachers) {
            String yearId = existingTeacher.getYearid();
            String name = existingTeacher.getName();
            String employeeId = existingTeacher.getEmployeeid();

            if (yearId != null && name != null && employeeId != null) {
                String uniqueKey = yearId + "_" + name + "_" + employeeId;
                existingUniqueKeys.add(uniqueKey);
            }
        }

        // 检查导入数据与已有数据的冲突
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String name = teacherinfo.getName();
            String employeeId = teacherinfo.getEmployeeid();

            if (yearId == null || name == null || employeeId == null) {
                continue;
            }

            String uniqueKey = yearId + "_" + name + "_" + employeeId;
            if (existingUniqueKeys.contains(uniqueKey)) {
                errorMessages.add("年份：" + yearId + "，姓名：" + name + "，工号：" + employeeId + " 在数据库中已存在，不能重复导入");
            }
        }

        // 如果有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 如果没有重复记录，保存数据
        dataList.forEach(entity -> teacherinfoService.save(entity));

        return Result.success();
    }*/
    @Operation(summary = "批量导入")
    @PostMapping("/batch/upload")
    public Result writeExcel(MultipartFile file) throws IOException {
        List<Teacherinfo> dataList = new ArrayList<>();
        EasyExcel.read(file.getInputStream(), Teacherinfo.class, new PageReadListener<Teacherinfo>(list -> {
            // 改变Lambda表达式的参数名为 list，避免与外层 dataList 冲突
            for (Teacherinfo entity : list) {
                entity.setId(null); // 清除ID，避免重复
                dataList.add(entity);
            }
        })).sheet().doRead();

        // 校验批量导入的数据中是否存在同一年份和工号的重复记录（去除姓名校验）
        Set<String> uniqueKeyInFile = new HashSet<>();
        List<String> errorMessages = new ArrayList<>();

        // 先校验导入文件内部的重复
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String employeeId = teacherinfo.getEmployeeid();

            if (yearId == null || employeeId == null) {
                continue;
            }

            // 只使用年份和工号作为唯一键
            String uniqueKey = yearId + "_" + employeeId;
            if (!uniqueKeyInFile.add(uniqueKey)) {
                errorMessages.add("年份：" + yearId + "，工号：" + employeeId + " 在导入文件中已存在重复记录");
            }
        }

        // 如果文件内有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 查询数据库中已有的教师信息
        LambdaQueryWrapper<Teacherinfo> existingWrapper = new LambdaQueryWrapper<>();
        existingWrapper.select(Teacherinfo::getYearid, Teacherinfo::getEmployeeid);
        List<Teacherinfo> existingTeachers = teacherinfoService.list(existingWrapper);

        // 构建已有数据的映射
        Set<String> existingUniqueKeys = new HashSet<>();
        for (Teacherinfo existingTeacher : existingTeachers) {
            String yearId = existingTeacher.getYearid();
            String employeeId = existingTeacher.getEmployeeid();

            if (yearId != null && employeeId != null) {
                // 只使用年份和工号作为唯一键
                String uniqueKey = yearId + "_" + employeeId;
                existingUniqueKeys.add(uniqueKey);
            }
        }

        // 检查导入数据与已有数据的冲突
        for (Teacherinfo teacherinfo : dataList) {
            String yearId = teacherinfo.getYearid();
            String employeeId = teacherinfo.getEmployeeid();

            if (yearId == null || employeeId == null) {
                continue;
            }

            // 只使用年份和工号作为唯一键
            String uniqueKey = yearId + "_" + employeeId;
            if (existingUniqueKeys.contains(uniqueKey)) {
                errorMessages.add("年份：" + yearId + "，工号：" + employeeId + " 在数据库中已存在，不能重复导入");
            }
        }

        // 如果有重复记录，返回错误信息
        if (!errorMessages.isEmpty()) {
            return Result.error(String.join("; ", errorMessages));
        }

        // 如果没有重复记录，保存数据
        dataList.forEach(entity -> teacherinfoService.save(entity));

        return Result.success();
    }

}