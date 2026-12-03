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
import java.util.HashMap;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Map;


/**
 * @program: authority-2026.0.3
 * @ClassName:DetailjyController
 * @description: DetailjyController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教研绩点划拨记录 前端控制器")
    @RestController
@RequestMapping("/detailjy")
    public class DetailjyController {

@Resource
private DetailjyService detailjyService;
@Resource
private UserService userService;
@Resource
private TeachprojectService teachprojectService;
@Resource
private JypaperService jypaperService;
@Resource
private BookService bookService;
@Resource
private JyawardService jyawardService;
@Resource
private JyplatformService jyplatformService;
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
 * @param detailjy
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Detailjy detailjy){
        detailjy.setAllocator(userService.getUserInfo().getNickname());
        detailjy.setAllocatorid(userService.getUserInfo().getUsername());
        if ("教学类项目".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Teachproject 表获取项目ID
                Teachproject teachproject = teachprojectService.getOne(new LambdaQueryWrapper<Teachproject>()
                        .eq(Teachproject::getName, projectName)
                        .eq(Teachproject::getStatus, "审核通过")
                        .eq(Teachproject::getYearid, detailjy.getYearid()));
                if (teachproject == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (teachproject.getStatusid() != null && teachproject.getStatusid() != 0) {
                        return Result.error("该项目未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .eq(Detailjy::getStatus, "审核通过"));

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (teachproject.getWorkload() != null && !teachproject.getWorkload().toString().isEmpty())
                        {
                        try {
                                Double maxAllowable = teachproject.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学类项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("教学论文".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Jypaper 表获取项目ID
                Jypaper jypaper = jypaperService.getOne(new LambdaQueryWrapper<Jypaper>()
                        .eq(Jypaper::getTitle, projectName)
                        .eq(Jypaper::getStatus, "审核通过")
                        .eq(Jypaper::getYearid, detailjy.getYearid()));
                if (jypaper == null) {
                        return Result.error("未找到对应的符合划拨要求的论文");
                }
                // 添加statusid检查
                if (jypaper.getStatusid() != null && jypaper.getStatusid() != 0) {
                        return Result.error("该教学论文未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .eq(Detailjy::getStatus, "审核通过"));

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jypaper.getWorkload() != null && !jypaper.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jypaper.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("著作及教材".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Book book = bookService.getOne(new LambdaQueryWrapper<Book>()
                        .eq(Book::getTitle, projectName)
                        .eq(Book::getStatus, "审核通过")
                        .eq(Book::getYearid, detailjy.getYearid()));
                if (book == null) {
                        return Result.error("未找到对应的符合划拨要求的著作及教材");
                }
                // 添加statusid检查
                if (book.getStatusid() != null && book.getStatusid() != 0) {
                        return Result.error("该著作及教材未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .eq(Detailjy::getStatus, "审核通过"));
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (book.getWorkload() != null && !book.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = book.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该著作及教材当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }
        else if ("教学成果".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Jyaward jyaward = jyawardService.getOne(new LambdaQueryWrapper<Jyaward>()
                        .eq(Jyaward::getName, projectName)
                        .eq(Jyaward::getStatus, "审核通过")
                        .eq(Jyaward::getYearid, detailjy.getYearid()));
                if (jyaward == null) {
                        return Result.error("未找到对应的符合划拨要求的教学成果");
                }
                // 添加statusid检查
                if (jyaward.getStatusid() != null && jyaward.getStatusid() != 0) {
                        return Result.error("该教学成果未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .eq(Detailjy::getStatus, "审核通过"));
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jyaward.getWorkload() != null && !jyaward.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jyaward.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学成果当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }
        else if ("教学平台".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Jyplatform jyplatform = jyplatformService.getOne(new LambdaQueryWrapper<Jyplatform>()
                        .eq(Jyplatform::getName, projectName)
                        .eq(Jyplatform::getStatus, "审核通过")
                        .eq(Jyplatform::getYearid, detailjy.getYearid()));
                if (jyplatform == null) {
                        return Result.error("未找到对应的符合划拨要求的教学成果");
                }
                // 添加statusid检查
                if (jyplatform.getStatusid() != null && jyplatform.getStatusid() != 0) {
                        return Result.error("该教学平台未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .eq(Detailjy::getStatus, "审核通过"));
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jyplatform.getWorkload() != null && !jyplatform.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jyplatform.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学平台当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }

        return Result.success(detailjyService.save(detailjy));
        }
/**
* 修改
*
* @param detailjy
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Detailjy detailjy) {
        if ("教学类项目".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Teachproject 表获取项目ID
                Teachproject teachproject = teachprojectService.getOne(new LambdaQueryWrapper<Teachproject>()
                        .eq(Teachproject::getName, projectName)
                        .eq(Teachproject::getStatus, "审核通过")
                        .eq(Teachproject::getYearid, detailjy.getYearid()));
                if (teachproject == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (teachproject.getStatusid() != null && teachproject.getStatusid() != 0) {
                        return Result.error("该教学类项目未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getStatus, "审核通过")
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .ne(Detailjy::getId, detailjy.getId()));// 排除当前记录
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (teachproject.getWorkload() != null && !teachproject.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = teachproject.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学类项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("教学论文".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Jypaper 表获取项目ID
                Jypaper jypaper = jypaperService.getOne(new LambdaQueryWrapper<Jypaper>()
                        .eq(Jypaper::getTitle, projectName)
                        .eq(Jypaper::getStatus, "审核通过")
                        .eq(Jypaper::getYearid, detailjy.getYearid()));
                if (jypaper == null) {
                        return Result.error("未找到对应的符合划拨要求的论文");
                }
                // 添加statusid检查
                if (jypaper.getStatusid() != null && jypaper.getStatusid() != 0) {
                        return Result.error("该教学论文未选择是否划拨绩点，无法进行划拨");
                }
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getStatus, "审核通过")
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .ne(Detailjy::getId, detailjy.getId()));// 排除当前记录

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jypaper.getWorkload() != null && !jypaper.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jypaper.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("著作及教材".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Book book = bookService.getOne(new LambdaQueryWrapper<Book>()
                        .eq(Book::getTitle, projectName)
                        .eq(Book::getStatus, "审核通过")
                        .eq(Book::getYearid, detailjy.getYearid()));
                if (book == null) {
                        return Result.error("未找到对应的符合划拨要求的著作及教材");
                }
                // 添加statusid检查
                if (book.getStatusid() != null && book.getStatusid() != 0) {
                        return Result.error("该著作及教材未选择是否划拨绩点，无法进行划拨");
                }
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getStatus, "审核通过")
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .ne(Detailjy::getId, detailjy.getId()));// 排除当前记录
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (book.getWorkload() != null && !book.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = book.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该著作及教材当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }
        else if ("教学成果".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Jyaward jyaward = jyawardService.getOne(new LambdaQueryWrapper<Jyaward>()
                        .eq(Jyaward::getName, projectName)
                        .eq(Jyaward::getStatus, "审核通过")
                        .eq(Jyaward::getYearid, detailjy.getYearid()));
                if (jyaward == null) {
                        return Result.error("未找到对应的符合划拨要求的教学成果");
                }
                // 添加statusid检查
                if (jyaward.getStatusid() != null && jyaward.getStatusid() != 0) {
                        return Result.error("该教学成果未选择是否划拨绩点，无法进行划拨");
                }
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getStatus, "审核通过")
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .ne(Detailjy::getId, detailjy.getId()));// 排除当前记录
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jyaward.getWorkload() != null && !jyaward.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jyaward.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学成果当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }
        else if ("教学平台".equals(detailjy.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailjy.getBelongingname();
                // 根据项目名称查询 Zprojects 表获取项目ID
                Jyplatform jyplatform = jyplatformService.getOne(new LambdaQueryWrapper<Jyplatform>()
                        .eq(Jyplatform::getName, projectName)
                        .eq(Jyplatform::getStatus, "审核通过")
                        .eq(Jyplatform::getYearid, detailjy.getYearid()));
                if (jyplatform == null) {
                        return Result.error("未找到对应的符合划拨要求的教学成果");
                }
                // 添加statusid检查
                if (jyplatform.getStatusid() != null && jyplatform.getStatusid() != 0) {
                        return Result.error("该教学平台未选择是否划拨绩点，无法进行划拨");
                }
                List<Detailjy> existingAllocations = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getBelongingname, projectName)
                        .eq(Detailjy::getStatus, "审核通过")
                        .eq(Detailjy::getYearid, detailjy.getYearid())
                        .ne(Detailjy::getId, detailjy.getId()));// 排除当前记录
                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                // 查询项目可分配绩点
                if (jyplatform.getWorkload() != null && !jyplatform.getWorkload().toString().isEmpty())
                {
                        try {
                                Double maxAllowable = jyplatform.getWorkload();
                                double newTotal = currentTotal + detailjy.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该教学平台当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }

        }
        return Result.success(detailjyService.updateById(detailjy));
        }

/**
 * 查询所有Detailjy
 * @return
 */
@Operation(summary = "查询所有Detailjy")
@GetMapping
public Result findAll(){
        return Result.success(detailjyService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(detailjyService.getById(id));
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
        @RequestParam(defaultValue = "") String yearid,
        @RequestParam(defaultValue = "") String status,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Detailjy>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(directory)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjy::getDirectory,directory);
        }
        if (StrUtil.isNotEmpty(belongingname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjy::getBelongingname,belongingname);
        }
        if (StrUtil.isNotEmpty(allocator)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjy::getAllocator,allocator);
        }
        if (StrUtil.isNotEmpty(recipient)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjy::getRecipient,recipient);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailjy::getYearid,yearid);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Detailjy::getStatus,status);
        }

        if(StpUtil.hasRole("teacher")){
            queryWrapper.or().like(Detailjy::getAllocator,userService.getUserInfo().getNickname());
            queryWrapper.or().like(Detailjy::getRecipient,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Detailjy::getEmployeeid,userService.getUserInfo().getUsername());
                queryWrapper.or().like(Detailjy::getAllocatorid,userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Detailjy::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Detailjy::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Detailjy::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Detailjy::getId);
        return Result.success(detailjyService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(detailjyService.removeById(id));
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
        return Result.success(detailjyService.removeByIds(Arrays.asList(ids)));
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

        List<Detailjy> list = detailjyService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("detailjy导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Detailjy.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Detailjy.class, new PageReadListener<Detailjy>(dataList -> {
        dataList.forEach(entity -> detailjyService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }