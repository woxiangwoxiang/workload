package com.example.authority.controller;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.authority.common.Result;
import com.example.authority.entity.Feeinfo;
import com.example.authority.entity.Teacherinfo;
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

import com.example.authority.service.MsworkloadService;
import com.example.authority.entity.Msworkload;



/**
 * @program: authority-2026.0.3
 * @ClassName:MsworkloadController
 * @description: MsworkloadController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "管理服务绩点 前端控制器")
    @RestController
@RequestMapping("/msworkload")
    public class MsworkloadController {

@Resource
private MsworkloadService msworkloadService;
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
 * @param msworkload
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Msworkload msworkload){
        // 校验年份和姓名唯一性
        LambdaQueryWrapper<Msworkload> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Msworkload::getYearid, msworkload.getYearid())
                .eq(Msworkload::getName, msworkload.getName())
                .eq(Msworkload::getEmployeeid, msworkload.getEmployeeid());


        if (msworkloadService.count(queryWrapper) > 0) {
                return Result.error("该年份下已存在相同姓名和工号的管理服务记录");
        }
        //计算当前行的每一列的和到年度合计绩点
//如果有数据未填写，则设置该列为0
        msworkload.setPoint1(ObjectUtil.isNotEmpty(msworkload.getPoint1()) ? msworkload.getPoint1() : 0);
        msworkload.setPoint2(ObjectUtil.isNotEmpty(msworkload.getPoint2()) ? msworkload.getPoint2() : 0);
        msworkload.setPoint3(ObjectUtil.isNotEmpty(msworkload.getPoint3()) ? msworkload.getPoint3() : 0);
        msworkload.setPoint4(ObjectUtil.isNotEmpty(msworkload.getPoint4()) ? msworkload.getPoint4() : 0);
        msworkload.setPoint5(ObjectUtil.isNotEmpty(msworkload.getPoint5()) ? msworkload.getPoint5() : 0);
        msworkload.setPoint6(ObjectUtil.isNotEmpty(msworkload.getPoint6()) ? msworkload.getPoint6() : 0);
        msworkload.setPoint7(ObjectUtil.isNotEmpty(msworkload.getPoint7()) ? msworkload.getPoint7() : 0);
        msworkload.setPoint8(ObjectUtil.isNotEmpty(msworkload.getPoint8()) ? msworkload.getPoint8() : 0);
        msworkload.setWorkload(ObjectUtil.isNotEmpty(msworkload.getWorkload()) ? msworkload.getWorkload() : 0);
        msworkload.setWorkload(msworkload.getPoint2()+msworkload.getPoint3()+msworkload.getPoint4()+msworkload.getPoint5()+msworkload.getPoint6()+msworkload.getPoint7()+msworkload.getPoint8());
        return Result.success(msworkloadService.saveOrUpdate(msworkload));
    }
/**
* 修改
*
* @param msworkload
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Msworkload msworkload) {
        // 校验年份和姓名唯一性
        LambdaQueryWrapper<Msworkload> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Msworkload::getYearid, msworkload.getYearid())
                .eq(Msworkload::getName, msworkload.getName())
                .eq(Msworkload::getEmployeeid, msworkload.getEmployeeid())
                        .ne(Msworkload::getId, id);


        if (msworkloadService.count(queryWrapper) > 0) {
                return Result.error("该年份下已存在相同姓名和工号的管理服务记录");
        }
        //计算当前行的每一列的和到年度合计绩点
//如果有数据未填写，则设置该列为0
        msworkload.setPoint1(ObjectUtil.isNotEmpty(msworkload.getPoint1()) ? msworkload.getPoint1() : 0);
        msworkload.setPoint2(ObjectUtil.isNotEmpty(msworkload.getPoint2()) ? msworkload.getPoint2() : 0);
        msworkload.setPoint3(ObjectUtil.isNotEmpty(msworkload.getPoint3()) ? msworkload.getPoint3() : 0);
        msworkload.setPoint4(ObjectUtil.isNotEmpty(msworkload.getPoint4()) ? msworkload.getPoint4() : 0);
        msworkload.setPoint5(ObjectUtil.isNotEmpty(msworkload.getPoint5()) ? msworkload.getPoint5() : 0);
        msworkload.setPoint6(ObjectUtil.isNotEmpty(msworkload.getPoint6()) ? msworkload.getPoint6() : 0);
        msworkload.setPoint7(ObjectUtil.isNotEmpty(msworkload.getPoint7()) ? msworkload.getPoint7() : 0);
        msworkload.setPoint8(ObjectUtil.isNotEmpty(msworkload.getPoint8()) ? msworkload.getPoint8() : 0);
        msworkload.setWorkload(ObjectUtil.isNotEmpty(msworkload.getWorkload()) ? msworkload.getWorkload() : 0);
        msworkload.setWorkload(msworkload.getPoint2()+msworkload.getPoint3()+msworkload.getPoint4()+msworkload.getPoint5()+msworkload.getPoint6()+msworkload.getPoint7()+msworkload.getPoint8());
        return Result.success(msworkloadService.updateById(msworkload));
        }

/**
 * 查询所有Msworkload
 * @return
 */
@Operation(summary = "查询所有Msworkload")
@GetMapping
public Result findAll(){
        return Result.success(msworkloadService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(msworkloadService.getById(id));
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

        LambdaQueryWrapper<Msworkload>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(name)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Msworkload::getName,name);
        }
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Msworkload::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Msworkload::getYearid,yearid);
        }
        // 判断用户角色
        /*if(StpUtil.hasRole("teacher")) {
                queryWrapper.eq(Msworkload::getName, userService.getUserInfo().getNickname());
        }*/
        if (!(StpUtil.hasRole("admin") || StpUtil.hasRole("user"))) {
                queryWrapper.eq(Msworkload::getEmployeeid, userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Msworkload::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Msworkload::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Msworkload::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Msworkload::getId);
        return Result.success(msworkloadService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(msworkloadService.removeById(id));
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
        return Result.success(msworkloadService.removeByIds(Arrays.asList(ids)));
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

        List<Msworkload> list = msworkloadService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("msworkload导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Msworkload.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Msworkload.class, new PageReadListener<Msworkload>(dataList -> {
        dataList.forEach(entity -> msworkloadService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }
        }