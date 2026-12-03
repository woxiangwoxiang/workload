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
 * @ClassName:DetailkyController
 * @description: DetailkyController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "科研绩点划拨记录 前端控制器")
    @RestController
@RequestMapping("/detailky")
    public class DetailkyController {

@Resource
private DetailkyService detailkyService;
@Resource
private UserService userService;
@Resource
private ZprojectsService zprojectsService;
@Resource
private HprojectsService hprojectsService;
@Resource
private PaperinfoService paperinfoService;
@Resource
private HcpaperService hcpaperService;
@Resource
private AchievementService achievementService;
@Resource
private KyplatformService kyplatformService;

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
 * @param detailky
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Detailky detailky){
        detailky.setAllocator(userService.getUserInfo().getNickname());
        detailky.setAllocatorid(userService.getUserInfo().getUsername());
        if ("纵向项目".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("项目名称不能为空");
                }

                // 根据项目名称查询 Zprojects 表获取项目ID
                Zprojects zprojects = zprojectsService.getOne(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getProjectname, projectName)
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getYearid, detailky.getYearid()));

                if (zprojects == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (zprojects.getStatusid() != null && zprojects.getStatusid() != 0) {
                        return Result.error("该项目未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (StrUtil.isNotEmpty(zprojects.getCurrentyear())) {
                        try {
                                Double maxAllowable = Double.valueOf(zprojects.getCurrentyear());
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该纵向项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("横向项目".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("项目名称不能为空");
                }

                // 根据项目名称查询 Hprojects 表获取项目ID
                Hprojects hprojects = hprojectsService.getOne(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getProjectname, projectName)
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getYearid, detailky.getYearid()));

                if (hprojects == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (hprojects.getStatusid() != null && hprojects.getStatusid() != 0) {
                        return Result.error("该项目未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (hprojects.getWorkload() != null && !hprojects.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = hprojects.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该横向项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研论文".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研论文名称不能为空");
                }

                // 根据项目名称查询 paperinfo 表获取项目ID
                Paperinfo paperinfo = paperinfoService.getOne(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getPaperTitle, projectName)
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getYearid, detailky.getYearid()));

                if (paperinfo == null) {
                        return Result.error("未找到对应的符合划拨要求的科研论文");
                }
                // 添加statusid检查
                if (paperinfo.getStatusid() != null && paperinfo.getStatusid() != 0) {
                        return Result.error("该科研论文未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (paperinfo.getWorkload() != null && !paperinfo.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = paperinfo.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研论文当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("高被引/热点论文".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("高被引/热点论文名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Hcpaper hcpaper = hcpaperService.getOne(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getTitle, projectName)
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getYearid, detailky.getYearid())
                );
                if (hcpaper == null) {
                        return Result.error("未找到对应的符合划拨要求的高被引/热点论文");
                }
                // 添加statusid检查
                if (hcpaper.getStatusid() != null && hcpaper.getStatusid() != 0) {
                        return Result.error("该高被引/热点论文未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (hcpaper.getWorkload() != null && !hcpaper.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = hcpaper.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该高被引/热点论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("高被引/热点论文当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研成果".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研成果名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Achievement achievement = achievementService.getOne(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getName, projectName)
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getYearid, detailky.getYearid())
                );
                if (achievement == null) {
                        return Result.error("未找到对应的符合划拨要求的科研成果");
                }
                // 添加statusid检查
                if (achievement.getStatusid() != null && achievement.getStatusid() != 0) {
                        return Result.error("该科研成果未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (achievement.getWorkload() != null && !achievement.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = achievement.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研成果当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研成果当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研平台".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研平台名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Kyplatform kyplatform = kyplatformService.getOne(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getName, projectName)
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getYearid, detailky.getYearid())
                );
                if (kyplatform == null) {
                        return Result.error("未找到对应的符合划拨要求的科研平台");
                }
                // 添加statusid检查
                if (kyplatform.getStatusid() != null && kyplatform.getStatusid() != 0) {
                        return Result.error("该科研平台未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (kyplatform.getWordload() != null && !kyplatform.getWordload().toString().isEmpty()){
                        try {
                                Double maxAllowable = kyplatform.getWordload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研平台当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研平台当前年度可分配绩点格式不正确");
                        }
                }
        }
        return Result.success(detailkyService.save(detailky));
        }
/**
* 修改
*
* @param detailky
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Detailky detailky) {

        if ("纵向项目".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("项目名称不能为空");
                }

                // 根据项目名称查询 Zprojects 表获取项目ID
                Zprojects zprojects = zprojectsService.getOne(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getProjectname, projectName)
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getYearid, detailky.getYearid()));

                if (zprojects == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (zprojects.getStatusid() != null && zprojects.getStatusid() != 0) {
                        return Result.error("该项目未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (StrUtil.isNotEmpty(zprojects.getCurrentyear())) {
                        try {
                                Double maxAllowable = Double.valueOf(zprojects.getCurrentyear());
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该纵向项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("横向项目".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("项目名称不能为空");
                }

                // 根据项目名称查询 Hprojects 表获取项目ID
                Hprojects hprojects = hprojectsService.getOne(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getProjectname, projectName)
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getYearid, detailky.getYearid()));

                if (hprojects == null) {
                        return Result.error("未找到对应的符合划拨要求的项目");
                }
                // 添加statusid检查
                if (hprojects.getStatusid() != null && hprojects.getStatusid() != 0) {
                        return Result.error("该项目未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (hprojects.getWorkload() != null && !hprojects.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = hprojects.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该横向项目当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("项目当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研论文".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研论文名称不能为空");
                }

                // 根据项目名称查询 paperinfo 表获取项目ID
                Paperinfo paperinfo = paperinfoService.getOne(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getPaperTitle, projectName)
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getYearid, detailky.getYearid()));

                if (paperinfo == null) {
                        return Result.error("未找到对应的符合划拨要求的科研论文");
                }
                // 添加statusid检查
                if (paperinfo.getStatusid() != null && paperinfo.getStatusid() != 0) {
                        return Result.error("该科研论文未选择是否划拨绩点，无法进行划拨");
                }

                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (paperinfo.getWorkload() != null && !paperinfo.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = paperinfo.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研论文当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("高被引/热点论文".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("高被引/热点论文名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Hcpaper hcpaper = hcpaperService.getOne(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getTitle, projectName)
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getYearid, detailky.getYearid())
                );
                if (hcpaper == null) {
                        return Result.error("未找到对应的符合划拨要求的高被引/热点论文");
                }
                // 添加statusid检查
                if (hcpaper.getStatusid() != null && hcpaper.getStatusid() != 0) {
                        return Result.error("该高被引/热点论文未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (hcpaper.getWorkload() != null && !hcpaper.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = hcpaper.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该高被引/热点论文当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("高被引/热点论文当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研成果".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研成果名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Achievement achievement = achievementService.getOne(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getName, projectName)
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getYearid, detailky.getYearid())
                );
                if (achievement == null) {
                        return Result.error("未找到对应的符合划拨要求的科研成果");
                }
                // 添加statusid检查
                if (achievement.getStatusid() != null && achievement.getStatusid() != 0) {
                        return Result.error("该科研成果未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (achievement.getWorkload() != null && !achievement.getWorkload().toString().isEmpty()){
                        try {
                                Double maxAllowable = achievement.getWorkload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研成果当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研成果当前年度可分配绩点格式不正确");
                        }
                }
        }
        else if ("科研平台".equals(detailky.getDirectory())) {
                // 获取项目中文名称
                String projectName = detailky.getBelongingname();
                if (StrUtil.isEmpty(projectName)) {
                        return Result.error("科研平台名称不能为空");
                }

                // 根据项目名称查询 hcpaper 表获取项目ID
                Kyplatform kyplatform = kyplatformService.getOne(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getName, projectName)
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getYearid, detailky.getYearid())
                );
                if (kyplatform == null) {
                        return Result.error("未找到对应的符合划拨要求的科研平台");
                }
                // 添加statusid检查
                if (kyplatform.getStatusid() != null && kyplatform.getStatusid() != 0) {
                        return Result.error("该科研平台未选择是否划拨绩点，无法进行划拨");
                }
                // 查询该项目下所有已审核通过的划拨记录（不含当前记录）
                List<Detailky> existingAllocations = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                        .eq(Detailky::getBelongingname, projectName)
                        .eq(Detailky::getYearid, detailky.getYearid())
                        .eq(Detailky::getStatus, "审核通过")
                        .ne(Detailky::getId, detailky.getId())
                );

                // 计算已有划拨总和
                double currentTotal = existingAllocations.stream()
                        .mapToDouble(Detailky::getWorkload)
                        .sum();

                // 查询项目可分配绩点
                if (kyplatform.getWordload() != null && !kyplatform.getWordload().toString().isEmpty()){
                        try {
                                Double maxAllowable = kyplatform.getWordload();
                                double newTotal = currentTotal + detailky.getWorkload();

                                if (newTotal > maxAllowable) {
                                        return Result.error("该科研平台当前年度可分配绩点为：" + maxAllowable + "，当前已划拨：" + currentTotal + "，本次划拨后将超出限制");
                                }
                        } catch (NumberFormatException e) {
                                return Result.error("科研平台当前年度可分配绩点格式不正确");
                        }
                }
        }
        return Result.success(detailkyService.updateById(detailky));
        }

/**
 * 查询所有Detailky
 * @return
 */
@Operation(summary = "查询所有Detailky")
@GetMapping
public Result findAll(){
        return Result.success(detailkyService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(detailkyService.getById(id));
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

        LambdaQueryWrapper<Detailky>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(directory)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getDirectory,directory);
        }
        if (StrUtil.isNotEmpty(belongingname)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getBelongingname,belongingname);
        }
        if (StrUtil.isNotEmpty(allocator)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getAllocator,allocator);
        }
        if (StrUtil.isNotEmpty(recipient)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getRecipient,recipient);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getStatus,status);
        }
        if (StrUtil.isNotEmpty(yearid)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Detailky::getYearid,yearid);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")){
                queryWrapper.or().like(Detailky::getAllocator,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Detailky::getRecipient,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Detailky::getEmployeeid,userService.getUserInfo().getUsername());
                queryWrapper.or().like(Detailky::getAllocatorid,userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Detailky::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Detailky::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Detailky::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Detailky::getId);
        return Result.success(detailkyService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(detailkyService.removeById(id));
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
        return Result.success(detailkyService.removeByIds(Arrays.asList(ids)));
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

        List<Detailky> list = detailkyService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("detailky导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Detailky.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Detailky.class, new PageReadListener<Detailky>(dataList -> {
        dataList.forEach(entity -> detailkyService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }