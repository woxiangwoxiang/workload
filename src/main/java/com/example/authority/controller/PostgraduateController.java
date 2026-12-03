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
import com.example.authority.entity.Kysummary;
import com.example.authority.entity.Pgworkload;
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

import com.example.authority.service.PostgraduateService;
import com.example.authority.entity.Postgraduate;



/**
 * @program: authority-2026.0.3
 * @ClassName:PostgraduateController
 * @description: PostgraduateController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "研究生教学工作量 前端控制器")
    @RestController
@RequestMapping("/postgraduate")
    public class PostgraduateController {

@Resource
private PostgraduateService postgraduateService;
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
 * @param postgraduate
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Postgraduate postgraduate){
        /*postgraduate.setName(userService.getUserInfo().getNickname());
        postgraduate.setEmployeeid(userService.getUserInfo().getUsername());*/
        return Result.success(postgraduateService.save(postgraduate));
        }
/**
* 修改
*
* @param postgraduate
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Postgraduate postgraduate) {
        return Result.success(postgraduateService.updateById(postgraduate));
        }

/**
 * 查询所有Postgraduate
 * @return
 */
@Operation(summary = "查询所有Postgraduate")
@GetMapping
public Result findAll(){
        return Result.success(postgraduateService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(postgraduateService.getById(id));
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
        @RequestParam(defaultValue = "") String name,
        @RequestParam(defaultValue = "") String status,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "") String category,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Postgraduate>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(academicyear)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Postgraduate::getAcademicyear,academicyear);
        }
        if (StrUtil.isNotEmpty(name)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Postgraduate::getName,name);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Postgraduate::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Postgraduate::getStatus,status);
        }
        if (StrUtil.isNotEmpty(category)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Postgraduate::getCategory,category);
        }
        if(StpUtil.hasRole("teacher")) {
                queryWrapper.eq(Postgraduate::getEmployeeid, userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Postgraduate::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Postgraduate::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Postgraduate::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Postgraduate::getId);
        Page<Postgraduate>page=postgraduateService.page(new Page<>(pageNum,pageSize),queryWrapper);
        List<Postgraduate > records = page.getRecords();
        for (Postgraduate postgraduate : records) {
                Teacherinfo teacherinfo = teacherinfoService.getById(postgraduate.getName());
                if (ObjectUtil.isNotEmpty(teacherinfo)){
                        postgraduate.setTeacherinfo(teacherinfo);
                }
        }
        page.setRecords(records);
        return Result.success(page);
        /*return Result.success(postgraduateService.page(new Page<>(pageNum,pageSize),queryWrapper));*/

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(postgraduateService.removeById(id));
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
        return Result.success(postgraduateService.removeByIds(Arrays.asList(ids)));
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

        List<Postgraduate> list = postgraduateService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("postgraduate导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Postgraduate.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Postgraduate.class, new PageReadListener<Postgraduate>(dataList -> {
        dataList.forEach(entity -> postgraduateService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }