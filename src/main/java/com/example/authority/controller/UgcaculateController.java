package com.example.authority.controller;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.core.map.MapUtil;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.authority.common.Result;
import com.example.authority.entity.Bs;
import com.example.authority.entity.Teacherinfo;
import com.example.authority.service.TeacherinfoService;
import com.example.authority.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;

import com.example.authority.service.UgcaculateService;
import com.example.authority.entity.Ugcaculate;



/**
 * @program: authority-2026.0.3
 * @ClassName:UgcaculateController
 * @description: UgcaculateController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "本科教学工作量 前端控制器")
@RestController
@RequestMapping("/ugcaculate")
public class UgcaculateController {

    @Resource
    private UgcaculateService ugcaculateService;
    @Resource
    private TeacherinfoService teacherinfoService;
    @Resource
    private UserService userService;

    @GetMapping("/authInfo")
    public SaResult getPerms() {
        // 获取当前的用户信息
        return SaResult.data(
                MapUtil.builder().put("rolePerms", StpUtil.getRoleList())
                        .build()
        );
    }
    /**
     * 新增
     * @param ugcaculate
     * @return
     */
    @Operation(summary = "新增")
    @PostMapping
    public Result save(@RequestBody Ugcaculate ugcaculate){
        ugcaculate.setTeachersname(userService.getUserInfo().getNickname());
        ugcaculate.setEmployeeid(userService.getUserInfo().getUsername());
        return Result.success(ugcaculateService.save(ugcaculate));
    }
    /**
     * 修改
     *
     * @param ugcaculate
     * @return
     */
    @Operation(summary = "修改")
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id,@RequestBody Ugcaculate ugcaculate) {
        return Result.success(ugcaculateService.updateById(ugcaculate));
    }

    /**
     * 查询所有Ugcaculate
     * @return
     */
    @Operation(summary = "查询所有Ugcaculate")
    @GetMapping
    public Result findAll(){
        return Result.success(ugcaculateService.list());
    }
    /**
     * 获取单个
     * @param id
     * @return
     */
    @Operation(summary = "获取单个")
    @GetMapping("/{id}")
    public Result findOne(@PathVariable Integer id){
        return Result.success(ugcaculateService.getById(id));
    }
    /**
     * 分页显示
     * @param
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Operation(summary = "分页显示")
    @GetMapping("/page")
    public Result findPage(
            @RequestParam(defaultValue = "") String academicyear,
            @RequestParam(defaultValue = "") String teachersname,
            @RequestParam(defaultValue = "") String classname,
            @RequestParam(defaultValue = "") String department,
            @RequestParam(defaultValue = "") String courseid,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Ugcaculate>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(academicyear)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Ugcaculate::getAcademicyear,academicyear);
        }
        if (StrUtil.isNotEmpty(teachersname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Ugcaculate::getTeachersname,teachersname);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Ugcaculate::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(courseid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Ugcaculate::getCourseid,courseid);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Ugcaculate::getStatus,status);
        }
        if (StrUtil.isNotEmpty(classname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Ugcaculate::getClassname,classname);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")){
            queryWrapper.eq(Ugcaculate::getEmployeeid, userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
            queryWrapper.eq(Ugcaculate::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
            queryWrapper.eq(Ugcaculate::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
            queryWrapper.eq(Ugcaculate::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Ugcaculate::getId);
        /* return Result.success(ugcaculateService.page(new Page<>(pageNum,pageSize),queryWrapper));*/
        Page<Ugcaculate>page=ugcaculateService.page(new Page<>(pageNum,pageSize),queryWrapper);
        List<Ugcaculate > records = page.getRecords();
        for (Ugcaculate ugcaculateService : records) {
            Teacherinfo teacherinfo = teacherinfoService.getById(ugcaculateService.getTeachersname());
            if (ObjectUtil.isNotEmpty(teacherinfo)){
                ugcaculateService.setTeacherinfo(teacherinfo);
            }
        }
        page.setRecords(records);
        return Result.success(page);
    }
    /**
     * 单个删除
     * @param id
     * @return
     */
    @Operation(summary = "单个删除")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id){
        return Result.success(ugcaculateService.removeById(id));
    }
    /**
     * 批量删除
     * @param ids
     * @return
     */
    @Operation(summary = "批量删除")
    @DeleteMapping("/batch/{ids}")
    @Transactional
    public Result deleteByIds(@PathVariable String[]ids){
        return Result.success(ugcaculateService.removeByIds(Arrays.asList(ids)));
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

        List<Ugcaculate> list = ugcaculateService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("ugcaculate导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Ugcaculate.class).sheet("sheel1").doWrite(list);

    }

    /**
     * 批量导入
     * 使用的技术为alibaba下面的easyexcel
     * 读数据
     *
     * @param
     */
    @Operation(summary = "批量导入")
    @PostMapping("/batch/upload")
    public Result writeExcel(MultipartFile file) throws IOException {
        EasyExcel.read(file.getInputStream(), Ugcaculate.class, new PageReadListener<Ugcaculate>(dataList -> {
            dataList.forEach(entity -> ugcaculateService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
    }

}