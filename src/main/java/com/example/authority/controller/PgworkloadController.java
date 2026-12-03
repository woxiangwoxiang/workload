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
import com.example.authority.entity.Msworkload;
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

import com.example.authority.service.PgworkloadService;
import com.example.authority.entity.Pgworkload;



/**
 * @program: authority-2026.0.3
 * @ClassName:PgworkloadController
 * @description: PgworkloadController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "导师指导工作量 前端控制器")
    @RestController
@RequestMapping("/pgworkload")
    public class PgworkloadController {

@Resource
private PgworkloadService pgworkloadService;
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
 * @param pgworkload
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Pgworkload pgworkload){
        /*pgworkload.setAdvisorname(userService.getUserInfo().getNickname());
        pgworkload.setEmployeeid(userService.getUserInfo().getUsername());*/
        return Result.success(pgworkloadService.save(pgworkload));
        }
/**
* 修改
*
* @param pgworkload
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Pgworkload pgworkload) {
        return Result.success(pgworkloadService.updateById(pgworkload));
        }

/**
 * 查询所有Pgworkload
 * @return
 */
@Operation(summary = "查询所有Pgworkload")
@GetMapping
public Result findAll(){
        return Result.success(pgworkloadService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(pgworkloadService.getById(id));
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
        @RequestParam(defaultValue = "") String advisorname,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "") String semester,
        @RequestParam(defaultValue = "") String studentgrade,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Pgworkload>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(advisorname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Pgworkload::getAdvisorname,advisorname);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Pgworkload::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(studentgrade)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Pgworkload::getStudentgrade,studentgrade);
        }
        if (StrUtil.isNotEmpty(semester)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Pgworkload::getSemester,semester);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")) {
                queryWrapper.eq(Pgworkload::getEmployeeid, userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Pgworkload::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Pgworkload::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Pgworkload::getDepartment, "统计与数据科学系");
        }


        queryWrapper.orderByDesc(Pgworkload::getId);
        return Result.success(pgworkloadService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(pgworkloadService.removeById(id));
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
        return Result.success(pgworkloadService.removeByIds(Arrays.asList(ids)));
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

        List<Pgworkload> list = pgworkloadService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("pgworkload导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Pgworkload.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Pgworkload.class, new PageReadListener<Pgworkload>(dataList -> {
        dataList.forEach(entity -> pgworkloadService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }