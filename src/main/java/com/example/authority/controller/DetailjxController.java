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
import com.example.authority.entity.*;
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
import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;


/**
 * @program: authority-2026.0.3
 * @ClassName:DetailjxController
 * @description: DetailjxController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教学绩点划拨记录 前端控制器")
@RestController
@RequestMapping("/detailjx")
    public class DetailjxController {

@Resource
private DetailjxService detailjxService;
@Resource
private UserService userService;
@Resource
private BsService bsService;
@Resource
private PostgraduateService postgraduateService;
@Resource
private UgcaculateService ugcaculateService;
@Resource
private PgworkloadService pgworkloadService;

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
 * @param detailjx
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Detailjx detailjx){
        detailjx.setAllocator(userService.getUserInfo().getNickname());
        detailjx.setAllocatorid(userService.getUserInfo().getUsername());
        if ("毕业设计".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 Bs 表获取项目ID
                Bs bs = bsService.getOne(new LambdaQueryWrapper<Bs>()
                        .eq(Bs::getMentor, projectName)
                        .eq(Bs::getStatus, "确认无误")
                        .eq(Bs::getEmployeeid, userService.getUserInfo().getUsername())
                        .eq(Bs::getYearid, detailjx.getYearid()));

                if (bs == null) {
                        return Result.error("未找到对应的符合划拨要求的毕业设计记录");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (bs.getWorkload() != null && !bs.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = bs.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条毕业设计记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条毕业设计记录可分配绩点格式不正确");
                        }
                }
        }
        else if ("研究生教学工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
                Postgraduate postgraduate = postgraduateService.getOne(new LambdaQueryWrapper<Postgraduate>()
                        .eq(Postgraduate::getClassname, projectName)
                        .eq(Postgraduate::getStatus, "确认无误")
                        .eq(Postgraduate::getAcademicyear, detailjx.getYearid()));

                if (postgraduate == null) {
                        return Result.error("未找到对应的符合划拨要求的研究生教学记录");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (postgraduate.getWorkload() != null && !postgraduate.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = postgraduate.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条研究生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条研究生教学记录可分配绩点格式不正确");
                        }
                }
        }
        else if ("本科教学工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
               /* Ugcaculate ugcaculate = ugcaculateService.getOne(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getClassname, projectName)
                        .eq(Ugcaculate::getStatus, "确认无误")
                        .eq(Ugcaculate::getAcademicyear, detailjx.getYearid()));

                if (ugcaculate == null) {
                        return Result.error("未找到对应的符合划拨要求的本科生教学记录");
                }*/
                List<Ugcaculate> ugcaculates = ugcaculateService.list(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getClassname, projectName)
                        .eq(Ugcaculate::getStatus, "确认无误")
                        .eq(Ugcaculate::getAcademicyear, detailjx.getYearid()));

                if (ugcaculates.isEmpty()) {
                        return Result.error("未找到对应的符合划拨要求的本科生教学记录");
                }

               // 合并 workload
                double totalWorkload = ugcaculates.stream()
                        .mapToDouble(Ugcaculate::getWorkload)
                        .sum();

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                // 使用 totalWorkload 进行后续的划拨限制判断
                Double maxAllowable = totalWorkload;
                double newTotal = currentTotal + detailjx.getWorkload();

                if (newTotal > maxAllowable) {
                        return Result.error("该条本科生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                }

                /*if (ugcaculate.getWorkload() != null && !ugcaculate.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = ugcaculate.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条本科生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条本科生教学记录可分配绩点格式不正确");
                        }
                }*/
        }
        else if ("导师指导工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
                /*Pgworkload pgworkload = pgworkloadService.getOne(new LambdaQueryWrapper<Pgworkload>()
                        .eq(Pgworkload::getAdvisorname, projectName)
                        .eq(Pgworkload::getStatus, "确认无误")
                        .eq(Pgworkload::getYearid, detailjx.getYearid()));

                if (pgworkload == null) {
                        return Result.error("未找到对应的符合划拨要求的导师指导工作量记录");
                }*/
                List<Pgworkload> pgworkloads = pgworkloadService.list(new LambdaQueryWrapper<Pgworkload>()
                        .eq(Pgworkload::getAdvisorname, projectName)
                        .eq(Pgworkload::getStatus, "确认无误")
                        .eq(Pgworkload::getYearid, detailjx.getYearid()));
                if (pgworkloads.isEmpty()) {
                        return Result.error("未找到对应的符合划拨要求的导师指导工作量记录");
                }

                // 合并 workload
                double totalWorkload = pgworkloads.stream()
                        .mapToDouble(Pgworkload::getWorkload)
                        .sum();

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                // 使用 totalWorkload 进行后续的划拨限制判断
                Double maxAllowable = totalWorkload;
                double newTotal = currentTotal + detailjx.getWorkload();

                if (newTotal > maxAllowable) {
                        return Result.error("该条导师指导工作量记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                }
                /*if (pgworkload.getWorkload() != null && !pgworkload.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = pgworkload.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条导师指导工作量记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条导师指导工作量记录可分配绩点格式不正确");
                        }
                }*/
        }
        return Result.success(detailjxService.save(detailjx));
        }
/**
* 修改
*
* @param detailjx
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Detailjx detailjx) {
        if ("毕业设计".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 Bs 表获取项目ID
                Bs bs = bsService.getOne(new LambdaQueryWrapper<Bs>()
                        .eq(Bs::getMentor, projectName)
                        .eq(Bs::getStatus, "确认无误")
                        .eq(Bs::getYearid, detailjx.getYearid()));

                if (bs == null) {
                        return Result.error("未找到对应的符合划拨要求的毕业设计记录");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                        .ne(Detailjx::getId, detailjx.getId())// 排除当前记录
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (bs.getWorkload() != null && !bs.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = bs.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条毕业设计记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条毕业设计记录可分配绩点格式不正确");
                        }
                }
        }
        else if ("研究生教学工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
                Postgraduate postgraduate = postgraduateService.getOne(new LambdaQueryWrapper<Postgraduate>()
                        .eq(Postgraduate::getClassname, projectName)
                        .eq(Postgraduate::getStatus, "确认无误")
                        .eq(Postgraduate::getAcademicyear, detailjx.getYearid()));

                if (postgraduate == null) {
                        return Result.error("未找到对应的符合划拨要求的研究生教学记录");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                        .ne(Detailjx::getId, detailjx.getId())// 排除当前记录
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (postgraduate.getWorkload() != null && !postgraduate.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = postgraduate.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条研究生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条研究生教学记录可分配绩点格式不正确");
                        }
                }
        }
        else if ("本科教学工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
                /*Ugcaculate ugcaculate = ugcaculateService.getOne(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getClassname, projectName)
                        .eq(Ugcaculate::getStatus, "确认无误")
                        .eq(Ugcaculate::getAcademicyear, detailjx.getYearid()));

                if (ugcaculate == null) {
                        return Result.error("未找到对应的符合划拨要求的本科生教学记录");
                }*/
                List<Ugcaculate> ugcaculates = ugcaculateService.list(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getClassname, projectName)
                        .eq(Ugcaculate::getStatus, "确认无误")
                        .eq(Ugcaculate::getAcademicyear, detailjx.getYearid()));

                if (ugcaculates.isEmpty()) {
                        return Result.error("未找到对应的符合划拨要求的本科生教学记录");
                }

                // 合并 workload
                double totalWorkload = ugcaculates.stream()
                        .mapToDouble(Ugcaculate::getWorkload)
                        .sum();

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                        .ne(Detailjx::getId, detailjx.getId())// 排除当前记录
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                // 使用 totalWorkload 进行后续的划拨限制判断
                Double maxAllowable = totalWorkload;
                double newTotal = currentTotal + detailjx.getWorkload();

                if (newTotal > maxAllowable) {
                        return Result.error("该条本科生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                }
               /* if (ugcaculate.getWorkload() != null && !ugcaculate.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = ugcaculate.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条本科生教学记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条本科生教学记录可分配绩点格式不正确");
                        }
                }*/
        }
        else if ("导师指导工作量".equals(detailjx.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjx.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("名称不能为空");
                }

                // 根据项目名称查询 postgraduate 表获取项目ID
                /*Pgworkload pgworkload = pgworkloadService.getOne(new LambdaQueryWrapper<Pgworkload>()
                        .eq(Pgworkload::getAdvisorname, projectName)
                        .eq(Pgworkload::getStatus, "确认无误")
                        .eq(Pgworkload::getYearid, detailjx.getYearid()));

                if (pgworkload == null) {
                        return Result.error("未找到对应的符合划拨要求的导师指导工作量记录");
                }*/
                List<Pgworkload> pgworkloads = pgworkloadService.list(new LambdaQueryWrapper<Pgworkload>()
                        .eq(Pgworkload::getAdvisorname, projectName)
                        .eq(Pgworkload::getStatus, "确认无误")
                        .eq(Pgworkload::getYearid, detailjx.getYearid()));
                if (pgworkloads.isEmpty()) {
                        return Result.error("未找到对应的符合划拨要求的导师指导工作量记录");
                }

                // 合并 workload
                double totalWorkload = pgworkloads.stream()
                        .mapToDouble(Pgworkload::getWorkload)
                        .sum();

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjx> existingAllocations = detailjxService.list(new LambdaQueryWrapper<Detailjx>()
                        .eq(Detailjx::getBelongingname, projectName)
                        .eq(Detailjx::getYearid, detailjx.getYearid())
                        .eq(Detailjx::getStatus, "审核通过")
                        .ne(Detailjx::getId, detailjx.getId())// 排除当前记录
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjx::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                // 使用 totalWorkload 进行后续的划拨限制判断
                Double maxAllowable = totalWorkload;
                double newTotal = currentTotal + detailjx.getWorkload();

                if (newTotal > maxAllowable) {
                        return Result.error("该条导师指导工作量记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                }
                /*if (pgworkload.getWorkload() != null && !pgworkload.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = pgworkload.getWorkload();
                                double newTotal = currentTotal + detailjx.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该条导师指导工作量记录可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("该条导师指导工作量记录可分配绩点格式不正确");
                        }
                }*/
        }
        return Result.success(detailjxService.updateById(detailjx));
        }

/**
 * 查询所有Detailjx
 * @return
 */
@Operation(summary = "查询所有Detailjx")
@GetMapping
public Result findAll(){
        return Result.success(detailjxService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(detailjxService.getById(id));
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
        @RequestParam(defaultValue = "") String directory,
        @RequestParam(defaultValue = "") String belongingname,
        @RequestParam(defaultValue = "") String allocator,
        @RequestParam(defaultValue = "") String recipient,
        @RequestParam(defaultValue = "") String status,
        @RequestParam(defaultValue = "") String yearid,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Detailjx>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(directory)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getDirectory,directory);
        }
        if (StrUtil.isNotEmpty(belongingname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getBelongingname,belongingname);
        }
        if (StrUtil.isNotEmpty(allocator)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getAllocator,allocator);
        }
        if (StrUtil.isNotEmpty(recipient)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getRecipient,recipient);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getStatus,status);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjx::getYearid,yearid);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")){
                queryWrapper.or().like(Detailjx::getAllocator,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Detailjx::getRecipient,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Detailjx::getEmployeeid,userService.getUserInfo().getUsername());
                queryWrapper.or().like(Detailjx::getAllocatorid,userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Detailjx::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Detailjx::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Detailjx::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Detailjx::getId);
        return Result.success(detailjxService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(detailjxService.removeById(id));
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
        return Result.success(detailjxService.removeByIds(Arrays.asList(ids)));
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

        List<Detailjx> list = detailjxService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("detailjx导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Detailjx.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Detailjx.class, new PageReadListener<Detailjx>(dataList -> {
        dataList.forEach(entity -> detailjxService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }