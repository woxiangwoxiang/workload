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

import com.example.authority.service.JyawardService;
import com.example.authority.entity.Jyaward;



/**
 * @program: authority-2026.0.3
 * @ClassName:JyawardController
 * @description: JyawardController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教学成果 前端控制器")
    @RestController
@RequestMapping("/jyaward")
    public class JyawardController {

@Resource
private JyawardService jyawardService;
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
 * @param jyaward
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Jyaward jyaward){
        jyaward.setNameid(userService.getUserInfo().getNickname());
        jyaward.setEmployeeid(userService.getUserInfo().getUsername());
        return Result.success(jyawardService.save(jyaward));
        }
/**
* 修改
*
* @param jyaward
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Jyaward jyaward) {
        return Result.success(jyawardService.updateById(jyaward));
        }

/**
 * 查询所有Jyaward
 * @return
 */
@Operation(summary = "查询所有Jyaward")
@GetMapping
public Result findAll(){
        return Result.success(jyawardService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(jyawardService.getById(id));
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
        @RequestParam(defaultValue = "") String level,
        @RequestParam(defaultValue = "") String granting,
        @RequestParam(defaultValue = "") String yearid,
        @RequestParam(defaultValue = "") String status,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Jyaward>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(author)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jyaward::getAuthor,author);
        }
        if (StrUtil.isNotEmpty(level)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jyaward::getLevel,level);
        }
        if (StrUtil.isNotEmpty(granting)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jyaward::getGranting,granting);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jyaward::getYearid,yearid);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jyaward::getStatus,status);
        }
        if(StpUtil.hasRole("teacher")){
                queryWrapper.or().like(Jyaward::getAuthor, userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jyaward::getNameid,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Jyaward::getEmployeeid,userService.getUserInfo().getUsername());
        }
        queryWrapper.orderByDesc(Jyaward::getId);
        return Result.success(jyawardService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(jyawardService.removeById(id));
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
        return Result.success(jyawardService.removeByIds(Arrays.asList(ids)));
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

        List<Jyaward> list = jyawardService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("jyaward导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Jyaward.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Jyaward.class, new PageReadListener<Jyaward>(dataList -> {
        dataList.forEach(entity -> jyawardService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }