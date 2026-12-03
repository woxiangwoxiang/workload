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
import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:KysummaryController
 * @description: KysummaryController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "科研工作量汇总 前端控制器")
@RestController
@RequestMapping("/kysummary")
public class KysummaryController {

        @Resource
        private KysummaryService kysummaryService;
        @Resource
        private DetailkyService detailkyService;
        @Resource
        private TeacherinfoService teacherinfoService;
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
        /**
         * 新增
         * @param kysummary
         * @return
         */
// 在新增方法中添加横向项目绩点计算逻辑
        @Operation(summary = "新增")
        @PostMapping
        public Result save(@RequestBody Kysummary kysummary) {

                // 检查是否已存在相同工号和统计年份的其他记录
                Kysummary existingRecord = kysummaryService.getOne(new LambdaQueryWrapper<Kysummary>()
                        .eq(Kysummary::getEmployeeid, kysummary.getEmployeeid())
                        .eq(Kysummary::getNowyear, kysummary.getNowyear())
                );

                if (existingRecord != null) {
                        return Result.error("您本年度科研工作量已存在记录，不能重复添加");
                }
                // 查询该教师的所有 detailky 记录
                List<Detailky> detailkys = detailkyService.list(
                        new LambdaQueryWrapper<Detailky>()
                                .eq(Detailky::getRecipient, kysummary.getName())
                                .eq(Detailky::getStatus, "审核通过")
                                .eq(Detailky::getYearid, kysummary.getNowyear())
                                .eq(Detailky::getEmployeeid, kysummary.getEmployeeid())// 根据员工编号查询
                );

                // 默认设置为 0
                double detailkypoint1 = 0.0;
                double detailkypoint2 = 0.0;
                double detailkypoint3 = 0.0;
                double detailkypoint4 = 0.0;
                double detailkypoint5 = 0.0;
                double detailkypoint6 = 0.0;

                if (ObjectUtil.isNotEmpty(detailkys)) {
                        detailkypoint1 = detailkys.stream()
                                .filter(d -> "纵向项目".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint2 = detailkys.stream()
                                .filter(d -> "横向项目".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint3 = detailkys.stream()
                                .filter(d -> "科研论文".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint4 = detailkys.stream()
                                .filter(d -> "科研成果".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint5 = detailkys.stream()
                                .filter(d -> "高被引/热点论文".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint6 = detailkys.stream()
                                .filter(d -> "科研平台".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();
                }
// 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
                List<Zprojects> zprojects1 = zprojectsService.list(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getNameid, kysummary.getName())
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getStatusid, 1)
                        .eq(Zprojects::getYearid, kysummary.getNowyear())
                        .eq(Zprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double zprojects1Point1 = 0.0;
                if (ObjectUtil.isNotEmpty(zprojects1)) {
                        // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                        zprojects1Point1 = zprojects1.stream()
                                .mapToDouble(z -> Double.parseDouble(z.getCurrentyear()))
                                .sum();
                }

                // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
                List<Zprojects> zprojects0 = zprojectsService.list(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getNameid, kysummary.getName())
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getStatusid, 0)
                        .eq(Zprojects::getYearid, kysummary.getNowyear())
                        .eq(Zprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double zprojects0Point1 = 0.0;
                if (ObjectUtil.isNotEmpty(zprojects0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Zprojects project : zprojects0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getProjectname())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                zprojects0Point1 += (Double.parseDouble(project.getCurrentyear()) - allocatedPoints);

                        }
                }

                // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint1(detailkypoint1 + zprojects1Point1 + zprojects0Point1);
//------------------------------------------------------------------------------------
                // 查询该教师的所有横向项目是否划拨绩点为1的记录（未划拨）
                List<Hprojects> hprojects1 = hprojectsService.list(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getNameid, kysummary.getName())
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getStatusid, 1)
                        .eq(Hprojects::getYearid, kysummary.getNowyear())
                        .eq(Hprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double hprojects1Point2 = 0.0;
                if (ObjectUtil.isNotEmpty(hprojects1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        hprojects1Point2 = hprojects1.stream()
                                .mapToDouble(Hprojects::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Hprojects> hprojects0 = hprojectsService.list(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getNameid, kysummary.getName())
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getStatusid, 0)
                        .eq(Hprojects::getYearid, kysummary.getNowyear())
                        .eq(Hprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double hprojects0Point2 = 0.0;
                if (ObjectUtil.isNotEmpty(hprojects0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Hprojects project : hprojects0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getProjectname())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                hprojects0Point2 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置横向项目绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint2(detailkypoint2 + hprojects1Point2 + hprojects0Point2);
//------------------------------------------------------------------------------------
                // 查询该教师的所有科研论文是否划拨绩点为1的记录（未划拨）
                List<Paperinfo> paperinfo1 = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getNameid, kysummary.getName())
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getStatusid, 1)
                        .eq(Paperinfo::getYearid, kysummary.getNowyear())
                        .eq(Paperinfo::getEmployeeid, kysummary.getEmployeeid())
                );

                double paperinfo1Point3 = 0.0;
                if (ObjectUtil.isNotEmpty(paperinfo1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        paperinfo1Point3 = paperinfo1.stream()
                                .mapToDouble(Paperinfo::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Paperinfo> paperinfo0 = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getNameid, kysummary.getName())
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getStatusid, 0)
                        .eq(Paperinfo::getYearid, kysummary.getNowyear())
                        .eq(Paperinfo::getEmployeeid, kysummary.getEmployeeid())
                );

                double paperinfo0Point3 = 0.0;
                if (ObjectUtil.isNotEmpty(paperinfo0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Paperinfo project : paperinfo0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getPaperTitle())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                paperinfo0Point3 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置科研论文绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint3(detailkypoint3 + paperinfo1Point3 + paperinfo0Point3);
//------------------------------------------------------------------------------------
                // 查询该教师的所有科研成果是否划拨绩点为1的记录（未划拨）
                List<Achievement> achievement1 = achievementService.list(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getNameid, kysummary.getName())
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getStatusid, 1)
                        .eq(Achievement::getYearid, kysummary.getNowyear())
                        .eq(Achievement::getEmployeeid, kysummary.getEmployeeid())
                );

                double achievement1Point4 = 0.0;
                if (ObjectUtil.isNotEmpty(achievement1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        achievement1Point4 = achievement1.stream()
                                .mapToDouble(Achievement::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Achievement> achievement0 = achievementService.list(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getNameid, kysummary.getName())
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getStatusid, 0)
                        .eq(Achievement::getYearid, kysummary.getNowyear())
                        .eq(Achievement::getEmployeeid, kysummary.getEmployeeid())
                );

                double achievement0Point4 = 0.0;
                if (ObjectUtil.isNotEmpty(achievement0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Achievement project : achievement0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getName())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                achievement0Point4 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置科研成果绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint4(detailkypoint4 + achievement1Point4 + achievement0Point4);
                //------------------------------------------------------------------------------------
                // 查询该教师的所有热点论文是否划拨绩点为1的记录（未划拨）
                List<Hcpaper> hcpaper1 = hcpaperService.list(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getNameid, kysummary.getName())
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getStatusid, 1)
                        .eq(Hcpaper::getYearid, kysummary.getNowyear())
                        .eq(Hcpaper::getEmployeeid, kysummary.getEmployeeid())
                );

                double hcpaper1Point5 = 0.0;
                if (ObjectUtil.isNotEmpty(hcpaper1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        hcpaper1Point5 = hcpaper1.stream()
                                .mapToDouble(Hcpaper::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Hcpaper> hcpaper0 = hcpaperService.list(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getNameid, kysummary.getName())
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getStatusid, 0)
                        .eq(Hcpaper::getYearid, kysummary.getNowyear())
                        .eq(Hcpaper::getEmployeeid, kysummary.getEmployeeid())
                );

                double hcpaper0Point5 = 0.0;
                if (ObjectUtil.isNotEmpty(hcpaper0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Hcpaper project : hcpaper0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getTitle())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                hcpaper0Point5 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置热点论文绩点（detailkypoint4）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint5(detailkypoint5 + hcpaper1Point5 + hcpaper0Point5);
//------------------------------------------------------------------------------------



// 查询该教师的所有科研平台是否划拨绩点为1的记录（未划拨）
                List<Kyplatform> kyplatform1 = kyplatformService.list(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getNameid, kysummary.getName())
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getStatusid, 1)
                        .eq(Kyplatform::getYearid, kysummary.getNowyear())
                        .eq(Kyplatform::getEmployeeid, kysummary.getEmployeeid())
                );

                double kyplatform1Point6 = 0.0;
                if (ObjectUtil.isNotEmpty(kyplatform1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        kyplatform1Point6 = kyplatform1.stream()
                                .mapToDouble(Kyplatform::getWordload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Kyplatform> kyplatform0 = kyplatformService.list(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getNameid, kysummary.getName())
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getStatusid, 0)
                        .eq(Kyplatform::getYearid, kysummary.getNowyear())
                        .eq(Kyplatform::getEmployeeid, kysummary.getEmployeeid())
                );

                double kyplatform0Point6 = 0.0;
                if (ObjectUtil.isNotEmpty(kyplatform0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Kyplatform project : kyplatform0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getName())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                kyplatform0Point6 += (project.getWordload() - allocatedPoints);
                        }
                }

                // 设置科研论文绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint6(detailkypoint6 + kyplatform1Point6 + kyplatform0Point6);
//------------------------------------------------------------------------------------
                // 计算总绩点
        /*double totalWorkload = kysummary.getPoint1() + kysummary.getPoint2() + kysummary.getPoint3() +
                kysummary.getPoint4() + kysummary.getPoint5() + kysummary.getPoint6();
        kysummary.setSummary(totalWorkload);*/
                double totalWorkload = 0.0;
                if (kysummary.getPoint1() != null) totalWorkload += kysummary.getPoint1();
                if (kysummary.getPoint2() != null) totalWorkload += kysummary.getPoint2();
                if (kysummary.getPoint3() != null) totalWorkload += kysummary.getPoint3();
                if (kysummary.getPoint4() != null) totalWorkload += kysummary.getPoint4();
                if (kysummary.getPoint5() != null) totalWorkload += kysummary.getPoint5();
                if (kysummary.getPoint6() != null) totalWorkload += kysummary.getPoint6();
                kysummary.setSummary(totalWorkload);

                return Result.success(kysummaryService.save(kysummary));
        }

        @Operation(summary = "修改")
        @PutMapping("/{id}")
        public Result update(@PathVariable Long id, @RequestBody Kysummary kysummary) {
                // 检查是否已存在相同工号和统计年份的其他记录
                Kysummary existingRecord = kysummaryService.getOne(new LambdaQueryWrapper<Kysummary>()
                        .eq(Kysummary::getEmployeeid, kysummary.getEmployeeid())
                        .eq(Kysummary::getNowyear, kysummary.getNowyear())
                        .ne(Kysummary::getId, kysummary.getId())); // 排除当前正在更新的记录

                if (existingRecord != null) {
                        return Result.error("您本年度科研工作量已存在记录，不能重复添加");
                }
                // 查询该教师的所有 detailky 记录
                List<Detailky> detailkys = detailkyService.list(
                        new LambdaQueryWrapper<Detailky>()
                                .eq(Detailky::getRecipient, kysummary.getName())
                                .eq(Detailky::getStatus, "审核通过")
                                .eq(Detailky::getYearid, kysummary.getNowyear())
                                .eq(Detailky::getEmployeeid, kysummary.getEmployeeid())// 根据员工编号查询
                );

                // 默认设置为 0
                double detailkypoint1 = 0.0;
                double detailkypoint2 = 0.0;
                double detailkypoint3 = 0.0;
                double detailkypoint4 = 0.0;
                double detailkypoint5 = 0.0;
                double detailkypoint6 = 0.0;

                if (ObjectUtil.isNotEmpty(detailkys)) {
                        detailkypoint1 = detailkys.stream()
                                .filter(d -> "纵向项目".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint2 = detailkys.stream()
                                .filter(d -> "横向项目".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint3 = detailkys.stream()
                                .filter(d -> "科研论文".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint4 = detailkys.stream()
                                .filter(d -> "科研成果".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint5 = detailkys.stream()
                                .filter(d -> "高被引/热点论文".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();

                        detailkypoint6 = detailkys.stream()
                                .filter(d -> "科研平台".equals(d.getDirectory()))
                                .mapToDouble(Detailky::getWorkload)
                                .sum();
                }
// 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
                List<Zprojects> zprojects1 = zprojectsService.list(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getNameid, kysummary.getName())
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getStatusid, 1)
                        .eq(Zprojects::getYearid, kysummary.getNowyear())
                        .eq(Zprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double zprojects1Point1 = 0.0;
                if (ObjectUtil.isNotEmpty(zprojects1)) {
                        // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                        zprojects1Point1 = zprojects1.stream()
                                .mapToDouble(z -> Double.parseDouble(z.getCurrentyear()))
                                .sum();
                }

                // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
                List<Zprojects> zprojects0 = zprojectsService.list(new LambdaQueryWrapper<Zprojects>()
                        .eq(Zprojects::getNameid, kysummary.getName())
                        .eq(Zprojects::getStatus, "审核通过")
                        .eq(Zprojects::getStatusid, 0)
                        .eq(Zprojects::getYearid, kysummary.getNowyear())
                        .eq(Zprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double zprojects0Point1 = 0.0;
                if (ObjectUtil.isNotEmpty(zprojects0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Zprojects project : zprojects0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getProjectname())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                zprojects0Point1 += (Double.parseDouble(project.getCurrentyear()) - allocatedPoints);

                        }
                }

                // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint1(detailkypoint1 + zprojects1Point1 + zprojects0Point1);
//------------------------------------------------------------------------------------
                // 查询该教师的所有横向项目是否划拨绩点为1的记录（未划拨）
                List<Hprojects> hprojects1 = hprojectsService.list(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getNameid, kysummary.getName())
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getStatusid, 1)
                        .eq(Hprojects::getYearid, kysummary.getNowyear())
                        .eq(Hprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double hprojects1Point2 = 0.0;
                if (ObjectUtil.isNotEmpty(hprojects1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        hprojects1Point2 = hprojects1.stream()
                                .mapToDouble(Hprojects::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Hprojects> hprojects0 = hprojectsService.list(new LambdaQueryWrapper<Hprojects>()
                        .eq(Hprojects::getNameid, kysummary.getName())
                        .eq(Hprojects::getStatus, "审核通过")
                        .eq(Hprojects::getStatusid, 0)
                        .eq(Hprojects::getYearid, kysummary.getNowyear())
                        .eq(Hprojects::getEmployeeid, kysummary.getEmployeeid())
                );

                double hprojects0Point2 = 0.0;
                if (ObjectUtil.isNotEmpty(hprojects0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Hprojects project : hprojects0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getProjectname())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                hprojects0Point2 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置横向项目绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint2(detailkypoint2 + hprojects1Point2 + hprojects0Point2);
//------------------------------------------------------------------------------------
                // 查询该教师的所有科研论文是否划拨绩点为1的记录（未划拨）
                List<Paperinfo> paperinfo1 = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getNameid, kysummary.getName())
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getStatusid, 1)
                        .eq(Paperinfo::getYearid, kysummary.getNowyear())
                        .eq(Paperinfo::getEmployeeid, kysummary.getEmployeeid())
                );

                double paperinfo1Point3 = 0.0;
                if (ObjectUtil.isNotEmpty(paperinfo1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        paperinfo1Point3 = paperinfo1.stream()
                                .mapToDouble(Paperinfo::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Paperinfo> paperinfo0 = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                        .eq(Paperinfo::getNameid, kysummary.getName())
                        .eq(Paperinfo::getStatus, "审核通过")
                        .eq(Paperinfo::getStatusid, 0)
                        .eq(Paperinfo::getYearid, kysummary.getNowyear())
                        .eq(Paperinfo::getEmployeeid, kysummary.getEmployeeid())
                );

                double paperinfo0Point3 = 0.0;
                if (ObjectUtil.isNotEmpty(paperinfo0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Paperinfo project : paperinfo0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getPaperTitle())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                paperinfo0Point3 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置科研论文绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint3(detailkypoint3 + paperinfo1Point3 + paperinfo0Point3);
//------------------------------------------------------------------------------------
                // 查询该教师的所有热点论文是否划拨绩点为1的记录（未划拨）
                List<Hcpaper> hcpaper1 = hcpaperService.list(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getNameid, kysummary.getName())
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getStatusid, 1)
                        .eq(Hcpaper::getYearid, kysummary.getNowyear())
                        .eq(Hcpaper::getEmployeeid, kysummary.getEmployeeid())
                );

                double hcpaper1Point5 = 0.0;
                if (ObjectUtil.isNotEmpty(hcpaper1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        hcpaper1Point5 = hcpaper1.stream()
                                .mapToDouble(Hcpaper::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Hcpaper> hcpaper0 = hcpaperService.list(new LambdaQueryWrapper<Hcpaper>()
                        .eq(Hcpaper::getNameid, kysummary.getName())
                        .eq(Hcpaper::getStatus, "审核通过")
                        .eq(Hcpaper::getStatusid, 0)
                        .eq(Hcpaper::getYearid, kysummary.getNowyear())
                        .eq(Hcpaper::getEmployeeid, kysummary.getEmployeeid())
                );

                double hcpaper0Point5 = 0.0;
                if (ObjectUtil.isNotEmpty(hcpaper0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Hcpaper project : hcpaper0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getTitle())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                hcpaper0Point5 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置热点论文绩点（detailkypoint4）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint5(detailkypoint5 + hcpaper1Point5 + hcpaper0Point5);
//------------------------------------------------------------------------------------
                // 查询该教师的所有科研成果是否划拨绩点为1的记录（未划拨）
                List<Achievement> achievement1 = achievementService.list(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getNameid, kysummary.getName())
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getStatusid, 1)
                        .eq(Achievement::getYearid, kysummary.getNowyear())
                        .eq(Achievement::getEmployeeid, kysummary.getEmployeeid())
                );

                double achievement1Point4 = 0.0;
                if (ObjectUtil.isNotEmpty(achievement1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        achievement1Point4 = achievement1.stream()
                                .mapToDouble(Achievement::getWorkload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Achievement> achievement0 = achievementService.list(new LambdaQueryWrapper<Achievement>()
                        .eq(Achievement::getNameid, kysummary.getName())
                        .eq(Achievement::getStatus, "审核通过")
                        .eq(Achievement::getStatusid, 0)
                        .eq(Achievement::getYearid, kysummary.getNowyear())
                        .eq(Achievement::getEmployeeid, kysummary.getEmployeeid())
                );

                double achievement0Point4 = 0.0;
                if (ObjectUtil.isNotEmpty(achievement0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Achievement project : achievement0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getName())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                achievement0Point4 += (project.getWorkload() - allocatedPoints);
                        }
                }

                // 设置科研成果绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint4(detailkypoint4 + achievement1Point4 + achievement0Point4);

//------------------------------------------------------------------------------------
// 查询该教师的所有科研平台是否划拨绩点为1的记录（未划拨）
                List<Kyplatform> kyplatform1 = kyplatformService.list(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getNameid, kysummary.getName())
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getStatusid, 1)
                        .eq(Kyplatform::getYearid, kysummary.getNowyear())
                        .eq(Kyplatform::getEmployeeid, kysummary.getEmployeeid())
                );

                double kyplatform1Point6 = 0.0;
                if (ObjectUtil.isNotEmpty(kyplatform1)) {
                        // 汇总该教师的横向项目绩点（未划拨的全部归自己）
                        kyplatform1Point6 = kyplatform1.stream()
                                .mapToDouble(Kyplatform::getWordload)
                                .sum();
                }

                // 查询该教师的所有横向项目是否划拨绩点为0的记录（已划拨）
                List<Kyplatform> kyplatform0 = kyplatformService.list(new LambdaQueryWrapper<Kyplatform>()
                        .eq(Kyplatform::getNameid, kysummary.getName())
                        .eq(Kyplatform::getStatus, "审核通过")
                        .eq(Kyplatform::getStatusid, 0)
                        .eq(Kyplatform::getYearid, kysummary.getNowyear())
                        .eq(Kyplatform::getEmployeeid, kysummary.getEmployeeid())
                );

                double kyplatform0Point6 = 0.0;
                if (ObjectUtil.isNotEmpty(kyplatform0)) {
                        // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                        for (Kyplatform project : kyplatform0) {
                                // 查询该项目划拨给其他人的绩点总和
                                List<Detailky> allocatedDetails = detailkyService.list(new LambdaQueryWrapper<Detailky>()
                                        .eq(Detailky::getBelongingname, project.getName())
                                        .eq(Detailky::getYearid, project.getYearid())
                                        .eq(Detailky::getStatus, "审核通过"));

                                double allocatedPoints = allocatedDetails.stream()
                                        .mapToDouble(Detailky::getWorkload)
                                        .sum();

                                // 项目总绩点减去划拨给他人的绩点才是留给自己的
                                kyplatform0Point6 += (project.getWordload() - allocatedPoints);
                        }
                }

                // 设置科研论文绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
                kysummary.setPoint6(detailkypoint6 + kyplatform1Point6 + kyplatform0Point6);
//------------------------------------------------------------------------------------
                // 计算总绩点
        /*double totalWorkload = kysummary.getPoint1() + kysummary.getPoint2() + kysummary.getPoint3() +
                kysummary.getPoint4() + kysummary.getPoint5() + kysummary.getPoint6();
        kysummary.setSummary(totalWorkload);*/
                double totalWorkload = 0.0;
                if (kysummary.getPoint1() != null) totalWorkload += kysummary.getPoint1();
                if (kysummary.getPoint2() != null) totalWorkload += kysummary.getPoint2();
                if (kysummary.getPoint3() != null) totalWorkload += kysummary.getPoint3();
                if (kysummary.getPoint4() != null) totalWorkload += kysummary.getPoint4();
                if (kysummary.getPoint5() != null) totalWorkload += kysummary.getPoint5();
                if (kysummary.getPoint6() != null) totalWorkload += kysummary.getPoint6();
                kysummary.setSummary(totalWorkload);



                return Result.success(kysummaryService.updateById(kysummary));
        }

        /**
         * 查询所有Kysummary
         * @return
         */
        @Operation(summary = "查询所有Kysummary")
        @GetMapping
        public Result findAll(){
                return Result.success(kysummaryService.list());
        }
        /**
         * 获取单个
         * @param id
         * @return
         */
        @Operation(summary = "获取单个")
        @GetMapping("/{id}")
        public Result findOne(@PathVariable Integer id){
                return Result.success(kysummaryService.getById(id));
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
                @RequestParam(defaultValue = "") String department,
                @RequestParam(defaultValue = "") String name,
                @RequestParam(defaultValue = "") String nowyear,
                @RequestParam(defaultValue = "1") Integer pageNum,
                @RequestParam(defaultValue = "10") Integer pageSize){

                LambdaQueryWrapper<Kysummary>queryWrapper=new LambdaQueryWrapper();
                if (StrUtil.isNotEmpty(department)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Kysummary::getDepartment,department);
                }
                if (StrUtil.isNotEmpty(name)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Kysummary::getName,name);
                }
                if (StrUtil.isNotEmpty(nowyear)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Kysummary::getNowyear,nowyear);
                }
                //教师只看自己
                if(StpUtil.hasRole("teacher")){
                        queryWrapper.eq(Kysummary::getEmployeeid,userService.getUserInfo().getUsername());
                }
                //数学系副主任
                if(StpUtil.hasRole("chair1")) {
                        queryWrapper.eq(Kysummary::getDepartment, "数学系");
                }
                //信息与计算科学系副主任
                if(StpUtil.hasRole("chair3")) {
                        queryWrapper.eq(Kysummary::getDepartment, "信息与计算科学系");
                }
                //统计与数据科学系副主任
                if(StpUtil.hasRole("chair2")) {
                        queryWrapper.eq(Kysummary::getDepartment, "统计与数据科学系");
                }

                queryWrapper.orderByDesc(Kysummary::getId);
                /*return Result.success(kysummaryService.page(new Page<>(pageNum,pageSize),queryWrapper));*/
                Page<Kysummary>page=kysummaryService.page(new Page<>(pageNum,pageSize),queryWrapper);
                List<Kysummary > records = page.getRecords();
                for (Kysummary kysummary : records) {
                        Teacherinfo teacherinfo = teacherinfoService.getById(kysummary.getName());
                        if (ObjectUtil.isNotEmpty(teacherinfo)){
                                kysummary.setTeacherinfo(teacherinfo);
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
                return Result.success(kysummaryService.removeById(id));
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
                return Result.success(kysummaryService.removeByIds(Arrays.asList(ids)));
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

                List<Kysummary> list = kysummaryService.listByIds(Arrays.asList(ids));
                // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setCharacterEncoding("utf-8");
                // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
                String fileName = URLEncoder.encode("kysummary导出数据", "UTF-8").replaceAll("\\+", "%20");
                response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
                EasyExcel.write(response.getOutputStream(), Kysummary.class).sheet("sheel1").doWrite(list);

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
                EasyExcel.read(file.getInputStream(), Kysummary.class, new PageReadListener<Kysummary>(dataList -> {
                        dataList.forEach(entity -> kysummaryService.save(entity.toBuilder().id(null).build()));
                })).sheet().doRead();
                return Result.success();
        }


/**
 * 批量同步教师信息到科研工作量汇总表
 * @return
 */
/*@Operation(summary = "批量同步教师信息")
@PostMapping("/sync/batch")
public Result syncTeacherInfoBatch() {
        try {
                // 获取所有教师信息
                List<Teacherinfo> teacherInfos = teacherinfoService.list();

                // 遍历教师信息并同步到科研工作量汇总表
                for (Teacherinfo teacherInfo : teacherInfos) {
                        // 检查是否已存在相同的记录（根据工号和年份）
                        Kysummary existingRecord = kysummaryService.getOne(new LambdaQueryWrapper<Kysummary>()
                                .eq(Kysummary::getEmployeeid, teacherInfo.getEmployeeid())
                                .eq(Kysummary::getNowyear, teacherInfo.getYearid()));

                        // 如果不存在相同记录，则创建新记录
                        if (existingRecord == null) {
                                Kysummary kysummary = new Kysummary();
                                kysummary.setName(teacherInfo.getName());
                                kysummary.setEmployeeid(teacherInfo.getEmployeeid());
                                kysummary.setDepartment(teacherInfo.getDepartment());
                                kysummary.setNowyear(teacherInfo.getYearid());
                                // 其他字段保持默认值或空值
                                kysummaryService.save(kysummary);
                        }
                }

                return Result.success("同步成功");
        } catch (Exception e) {
                return Result.error("同步失败: " + e.getMessage());
        }
}*/

        /**
         * 根据工号和年份查询科研工作量汇总记录
         * @param employeeid 工号
         * @param nowyear 年份
         * @return
         */
/*@Operation(summary = "根据工号和年份查询")
@GetMapping("/list")
public Result findByEmployeeIdAndYear(
        @RequestParam(required = false) String employeeid,
        @RequestParam(required = false) String nowyear) {

        LambdaQueryWrapper<Kysummary> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(employeeid)) {
                queryWrapper.eq(Kysummary::getEmployeeid, employeeid);
        }
        if (StrUtil.isNotEmpty(nowyear)) {
                queryWrapper.eq(Kysummary::getNowyear, nowyear);
        }

        return Result.success(kysummaryService.list(queryWrapper));
}*/

}