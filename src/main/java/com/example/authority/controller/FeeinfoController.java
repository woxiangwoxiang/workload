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

import com.example.authority.service.FeeinfoService;
import com.example.authority.entity.Feeinfo;



/**
 * @program: authority-2026.0.3
 * @ClassName:FeeinfoController
 * @description: FeeinfoController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "酬金信息 前端控制器")
    @RestController
@RequestMapping("/feeinfo")
    public class FeeinfoController {

@Resource
private FeeinfoService feeinfoService;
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
 * @param feeinfo
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Feeinfo feeinfo){
        // 校验年份和姓名唯一性
        LambdaQueryWrapper<Feeinfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Feeinfo::getYearid, feeinfo.getYearid())
                .eq(Feeinfo::getName, feeinfo.getName())
                .eq(Feeinfo::getEmployeeid, feeinfo.getEmployeeid());


        if (feeinfoService.count(queryWrapper) > 0) {
                return Result.error("该年份下已存在相同姓名和工号的酬金记录");
        }
        //计算每一列酬金的和到年度合计酬金
        //如果有数据未填写，则设置该列为0
        feeinfo.setQuality1(ObjectUtil.isNotEmpty(feeinfo.getQuality1()) ? feeinfo.getQuality1() : 0);
        feeinfo.setQuality2(ObjectUtil.isNotEmpty(feeinfo.getQuality2()) ? feeinfo.getQuality2() : 0);
        feeinfo.setInterviewfee(ObjectUtil.isNotEmpty(feeinfo.getInterviewfee()) ? feeinfo.getInterviewfee() : 0);
        feeinfo.setSupervisionfee(ObjectUtil.isNotEmpty(feeinfo.getSupervisionfee()) ? feeinfo.getSupervisionfee() : 0);
        feeinfo.setPartyfee(ObjectUtil.isNotEmpty(feeinfo.getPartyfee()) ? feeinfo.getPartyfee() : 0);
        feeinfo.setTeacherfee(ObjectUtil.isNotEmpty(feeinfo.getTeacherfee()) ? feeinfo.getTeacherfee() : 0);
        feeinfo.setOtherfee1(ObjectUtil.isNotEmpty(feeinfo.getOtherfee1()) ? feeinfo.getOtherfee1() : 0);
        feeinfo.setOtherfee2(ObjectUtil.isNotEmpty(feeinfo.getOtherfee2()) ? feeinfo.getOtherfee2() : 0);
        feeinfo.setOtherfee3(ObjectUtil.isNotEmpty(feeinfo.getOtherfee3()) ? feeinfo.getOtherfee3() : 0);
        feeinfo.setMoney(feeinfo.getQuality1() + feeinfo.getQuality2() + feeinfo.getInterviewfee() + feeinfo.getSupervisionfee() + feeinfo.getPartyfee() + feeinfo.getTeacherfee() + feeinfo.getOtherfee1() + feeinfo.getOtherfee2() + feeinfo.getOtherfee3());

        return Result.success(feeinfoService.save(feeinfo));
        }
/**
* 修改
*
* @param feeinfo
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Feeinfo feeinfo) {
        // 校验年份和姓名唯一性
        LambdaQueryWrapper<Feeinfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Feeinfo::getYearid, feeinfo.getYearid())
                .eq(Feeinfo::getName, feeinfo.getName())
                .eq(Feeinfo::getEmployeeid, feeinfo.getEmployeeid())
                .ne(Feeinfo::getId, id);


        if (feeinfoService.count(queryWrapper) > 0) {
                return Result.error("该年份下已存在相同姓名和工号的酬金记录");
        }
        //计算当前行的每一列酬金的和到年度合计酬金
//如果有数据未填写，则设置该列为0
        feeinfo.setQuality1(ObjectUtil.isNotEmpty(feeinfo.getQuality1()) ? feeinfo.getQuality1() : 0);
        feeinfo.setQuality2(ObjectUtil.isNotEmpty(feeinfo.getQuality2()) ? feeinfo.getQuality2() : 0);
        feeinfo.setInterviewfee(ObjectUtil.isNotEmpty(feeinfo.getInterviewfee()) ? feeinfo.getInterviewfee() : 0);
        feeinfo.setSupervisionfee(ObjectUtil.isNotEmpty(feeinfo.getSupervisionfee()) ? feeinfo.getSupervisionfee() : 0);
        feeinfo.setPartyfee(ObjectUtil.isNotEmpty(feeinfo.getPartyfee()) ? feeinfo.getPartyfee() : 0);
        feeinfo.setTeacherfee(ObjectUtil.isNotEmpty(feeinfo.getTeacherfee()) ? feeinfo.getTeacherfee() : 0);
        feeinfo.setOtherfee1(ObjectUtil.isNotEmpty(feeinfo.getOtherfee1()) ? feeinfo.getOtherfee1() : 0);
        feeinfo.setOtherfee2(ObjectUtil.isNotEmpty(feeinfo.getOtherfee2()) ? feeinfo.getOtherfee2() : 0);
        feeinfo.setOtherfee3(ObjectUtil.isNotEmpty(feeinfo.getOtherfee3()) ? feeinfo.getOtherfee3() : 0);

        feeinfo.setMoney(feeinfo.getQuality1() + feeinfo.getQuality2() + feeinfo.getInterviewfee() + feeinfo.getSupervisionfee() + feeinfo.getPartyfee() + feeinfo.getTeacherfee() + feeinfo.getOtherfee1() + feeinfo.getOtherfee2() + feeinfo.getOtherfee3());

        return Result.success(feeinfoService.updateById(feeinfo));
        }

/**
 * 查询所有Feeinfo
 * @return
 */
@Operation(summary = "查询所有Feeinfo")
@GetMapping
public Result findAll(){
        return Result.success(feeinfoService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(feeinfoService.getById(id));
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
        @RequestParam(defaultValue = "") String name,
        @RequestParam(defaultValue = "") String department,
        @RequestParam(defaultValue = "") String yearid,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Feeinfo>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(name)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Feeinfo::getName,name);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Feeinfo::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Feeinfo::getYearid,yearid);
        }
        // 判断用户角色
        /*if(StpUtil.hasRole("teacher")) {

            queryWrapper.eq(Feeinfo::getName, userService.getUserInfo().getNickname());
        }*/
        if (!(StpUtil.hasRole("admin") || StpUtil.hasRole("user"))) {
                queryWrapper.eq(Feeinfo::getEmployeeid, userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Feeinfo::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Feeinfo::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Feeinfo::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Feeinfo::getId);
        return Result.success(feeinfoService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(feeinfoService.removeById(id));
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
        return Result.success(feeinfoService.removeByIds(Arrays.asList(ids)));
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

        List<Feeinfo> list = feeinfoService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("feeinfo导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Feeinfo.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Feeinfo.class, new PageReadListener<Feeinfo>(dataList -> {
        dataList.forEach(entity -> feeinfoService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }