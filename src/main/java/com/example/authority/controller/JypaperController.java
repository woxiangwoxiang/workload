package com.example.authority.controller;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.authority.common.Result;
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
import java.util.HashMap;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Map;

import com.example.authority.service.JypaperService;
import com.example.authority.entity.Jypaper;



/**
 * @program: authority-2026.0.3
 * @ClassName:JypaperController
 * @description: JypaperController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教学论文 前端控制器")
    @RestController
@RequestMapping("/jypaper")
    public class JypaperController {

@Resource
private JypaperService jypaperService;
@Resource
private UserService userService;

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
 * @param jypaper
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Jypaper jypaper){
        jypaper.setNameid(userService.getUserInfo().getNickname());
        jypaper.setEmployeeid(userService.getUserInfo().getUsername());
        return Result.success(jypaperService.save(jypaper));
        }
/**
* 修改
*
* @param jypaper
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Jypaper jypaper) {
        return Result.success(jypaperService.updateById(jypaper));
        }

/**
 * 查询所有Jypaper
 * @return
 */
@Operation(summary = "查询所有Jypaper")
@GetMapping
public Result findAll(){
        return Result.success(jypaperService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(jypaperService.getById(id));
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
        @RequestParam(defaultValue = "") String author,
        @RequestParam(defaultValue = "") String firstauthor,
        @RequestParam(defaultValue = "") String level,
        @RequestParam(defaultValue = "") String yearid,
        @RequestParam(defaultValue = "") String status,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Jypaper>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(author)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jypaper::getAuthor,author);
        }
        if (StrUtil.isNotEmpty(firstauthor)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jypaper::getFirstauthor,firstauthor);
        }
        if (StrUtil.isNotEmpty(level)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jypaper::getLevel,level);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jypaper::getYearid,yearid);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Jypaper::getStatus,status);
        }
        /*if(StpUtil.hasRole("teacher")){
                queryWrapper.eq(Jypaper::getAuthor,userService.getUserInfo().getNickname());
        }*/
        if(StpUtil.hasRole("teacher")){
                queryWrapper.or().like(Jypaper::getFirstauthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jypaper::getAuthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jypaper::getCfirstauthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jypaper::getNameid,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jypaper::getEmployeeid,userService.getUserInfo().getUsername());
        }


        queryWrapper.orderByDesc(Jypaper::getId);
        return Result.success(jypaperService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(jypaperService.removeById(id));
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
        return Result.success(jypaperService.removeByIds(Arrays.asList(ids)));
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

        List<Jypaper> list = jypaperService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("jypaper导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Jypaper.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Jypaper.class, new PageReadListener<Jypaper>(dataList -> {
        dataList.forEach(entity -> jypaperService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }