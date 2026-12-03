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
import java.time.LocalDateTime;


/**
 * @program: authority-2026.0.3
 * @ClassName:JysummaryController
 * @description: JysummaryController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教研工作量汇总 前端控制器")
    @RestController
@RequestMapping("/jysummary")
    public class JysummaryController {

@Resource
private JysummaryService jysummaryService;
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
/**
 * 新增
 * @param jysummary
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Jysummary jysummary){
        // 检查是否已存在相同工号和统计年份的其他记录
        Jysummary existingRecord = jysummaryService.getOne(new LambdaQueryWrapper<Jysummary>()
                .eq(Jysummary::getEmployeeid, jysummary.getEmployeeid())
                .eq(Jysummary::getNowyear, jysummary.getNowyear())
        );

        if (existingRecord != null) {
                return Result.error("您本年度教研工作量已存在记录，不能重复添加");
        }
                // 查询该教师的所有 detailjy 记录
                List<Detailjy> detailjys = detailjyService.list(
                        new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getRecipient, jysummary.getName())
                                .eq(Detailjy::getStatus, "审核通过")  // 先筛选审核状态
                                .eq(Detailjy::getYearid, jysummary.getNowyear())// 筛选出指定年份的记录
                                .eq(Detailjy::getEmployeeid, jysummary.getEmployeeid())// 根据员工编号查询
                );
                // 默认设置为 0
                double detailjypoint1 = 0.0;
                double detailjypoint2 = 0.0;
                double detailjypoint3 = 0.0;
                double detailjypoint4 = 0.0;
                double detailjypoint5 = 0.0;
                if (ObjectUtil.isNotEmpty(detailjys)) {
                        detailjypoint1 = detailjys.stream()
                                .filter(d -> "教学类项目".equals(d.getDirectory()))
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();
                        detailjypoint2 = detailjys.stream()
                                .filter(d -> "教学论文".equals(d.getDirectory()))
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();
                        detailjypoint3 = detailjys.stream()
                                .filter(d -> "著作及教材".equals(d.getDirectory()))
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();
                        detailjypoint4 = detailjys.stream()
                                .filter(d -> "教学成果".equals(d.getDirectory()))
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();
                        detailjypoint5 = detailjys.stream()
                                .filter(d -> "教学平台".equals(d.getDirectory()))
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                }
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Teachproject> teachproject1 = teachprojectService.list(new LambdaQueryWrapper<Teachproject>()
                .eq(Teachproject::getNameid, jysummary.getName())
                .eq(Teachproject::getStatus, "审核通过")
                .eq(Teachproject::getStatusid, 1)
                .eq(Teachproject::getYearid, jysummary.getNowyear())
                .eq(Teachproject::getEmployeeid, jysummary.getEmployeeid())
        );

        double teachproject1Point1 = 0.0;
        if (ObjectUtil.isNotEmpty(teachproject1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                teachproject1Point1 = teachproject1.stream()
                        .mapToDouble(Teachproject::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Teachproject> teachproject0 = teachprojectService.list(new LambdaQueryWrapper<Teachproject>()
                .eq(Teachproject::getNameid, jysummary.getName())
                .eq(Teachproject::getStatus, "审核通过")
                .eq(Teachproject::getStatusid, 0)
                .eq(Teachproject::getYearid, jysummary.getNowyear())
                .eq(Teachproject::getEmployeeid, jysummary.getEmployeeid())
        );

        double teachproject0Point1 = 0.0;
        if (ObjectUtil.isNotEmpty(teachproject0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Teachproject project : teachproject0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        teachproject0Point1 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint1(teachproject1Point1 + teachproject0Point1 + detailjypoint1);
//------------------------------------------------------------------------------------
// 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jypaper> jypaper1 = jypaperService.list(new LambdaQueryWrapper<Jypaper>()
                .eq(Jypaper::getNameid, jysummary.getName())
                .eq(Jypaper::getStatus, "审核通过")
                .eq(Jypaper::getStatusid, 1)
                .eq(Jypaper::getYearid, jysummary.getNowyear())
                .eq(Jypaper::getEmployeeid, jysummary.getEmployeeid())
        );

        double jypaper1Point2 = 0.0;
        if (ObjectUtil.isNotEmpty(jypaper1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jypaper1Point2 = jypaper1.stream()
                        .mapToDouble(Jypaper::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jypaper> jypaper0 = jypaperService.list(new LambdaQueryWrapper<Jypaper>()
                .eq(Jypaper::getNameid, jysummary.getName())
                .eq(Jypaper::getStatus, "审核通过")
                .eq(Jypaper::getStatusid, 0)
                .eq(Jypaper::getYearid, jysummary.getNowyear())
                .eq(Jypaper::getEmployeeid, jysummary.getEmployeeid())
        );

        double jypaper0Point2 = 0.0;
        if (ObjectUtil.isNotEmpty(jypaper0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jypaper project : jypaper0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getTitle())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jypaper0Point2 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint2(jypaper1Point2 + jypaper0Point2 + detailjypoint2);
// ------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Book> book1 = bookService.list(new LambdaQueryWrapper<Book>()
                .eq(Book::getNameid, jysummary.getName())
                .eq(Book::getStatus, "审核通过")
                .eq(Book::getStatusid, 1)
                .eq(Book::getYearid, jysummary.getNowyear())
                .eq(Book::getEmployeeid, jysummary.getEmployeeid())
        );

        double book1Point3 = 0.0;
        if (ObjectUtil.isNotEmpty(book1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                book1Point3 = book1.stream()
                        .mapToDouble(Book::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Book> book0 = bookService.list(new LambdaQueryWrapper<Book>()
                .eq(Book::getNameid, jysummary.getName())
                .eq(Book::getStatus, "审核通过")
                .eq(Book::getStatusid, 0)
                .eq(Book::getYearid, jysummary.getNowyear())
                .eq(Book::getEmployeeid, jysummary.getEmployeeid())
        );

        double book0Point3 = 0.0;
        if (ObjectUtil.isNotEmpty(book0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Book project : book0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getTitle())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        book0Point3 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint3(book1Point3 + book0Point3 + detailjypoint3);
//------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jyaward> jyaward1 = jyawardService.list(new LambdaQueryWrapper<Jyaward>()
                .eq(Jyaward::getNameid, jysummary.getName())
                .eq(Jyaward::getStatus, "审核通过")
                .eq(Jyaward::getStatusid, 1)
                .eq(Jyaward::getYearid, jysummary.getNowyear())
                .eq(Jyaward::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyaward1Point4 = 0.0;
        if (ObjectUtil.isNotEmpty(jyaward1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jyaward1Point4 = jyaward1.stream()
                        .mapToDouble(Jyaward::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jyaward> jyaward0 = jyawardService.list(new LambdaQueryWrapper<Jyaward>()
                .eq(Jyaward::getNameid, jysummary.getName())
                .eq(Jyaward::getStatus, "审核通过")
                .eq(Jyaward::getStatusid, 0)
                .eq(Jyaward::getYearid, jysummary.getNowyear())
                .eq(Jyaward::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyaward0Point4 = 0.0;
        if (ObjectUtil.isNotEmpty(jyaward0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jyaward project : jyaward0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jyaward0Point4 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint4(jyaward1Point4 + jyaward0Point4 + detailjypoint4);
//------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jyplatform> jyplatform1 = jyplatformService.list(new LambdaQueryWrapper<Jyplatform>()
                .eq(Jyplatform::getNameid, jysummary.getName())
                .eq(Jyplatform::getStatus, "审核通过")
                .eq(Jyplatform::getStatusid, 1)
                .eq(Jyplatform::getYearid, jysummary.getNowyear())
                .eq(Jyplatform::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyplatform1Point5 = 0.0;
        if (ObjectUtil.isNotEmpty(jyplatform1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jyplatform1Point5 = jyplatform1.stream()
                        .mapToDouble(Jyplatform::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jyplatform> jyplatform0 = jyplatformService.list(new LambdaQueryWrapper<Jyplatform>()
                .eq(Jyplatform::getNameid, jysummary.getName())
                .eq(Jyplatform::getStatus, "审核通过")
                .eq(Jyplatform::getStatusid, 0)
                .eq(Jyplatform::getYearid, jysummary.getNowyear())
                .eq(Jyplatform::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyplatform0Point5 = 0.0;
        if (ObjectUtil.isNotEmpty(jyplatform0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jyplatform project : jyplatform0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jyplatform0Point5 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint5(jyplatform1Point5 + jyplatform0Point5 + detailjypoint5);
        double totalWorkload = 0.0;
        if (jysummary.getPoint1() != null) totalWorkload += jysummary.getPoint1();
        if (jysummary.getPoint2() != null) totalWorkload += jysummary.getPoint2();
        if (jysummary.getPoint3() != null) totalWorkload += jysummary.getPoint3();
        if (jysummary.getPoint4() != null) totalWorkload += jysummary.getPoint4();
        if (jysummary.getPoint5() != null) totalWorkload += jysummary.getPoint5();
        jysummary.setSummary(totalWorkload);





        return Result.success(jysummaryService.save(jysummary));
        }
/**
* 修改
*
* @param jysummary
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Jysummary jysummary) {
        // 检查是否已存在相同工号和统计年份的其他记录
        Jysummary existingRecord = jysummaryService.getOne(new LambdaQueryWrapper<Jysummary>()
                .eq(Jysummary::getEmployeeid, jysummary.getEmployeeid())
                .eq(Jysummary::getNowyear, jysummary.getNowyear())
                .ne(Jysummary::getId, jysummary.getId()) // 排除当前正在更新的记录
        );

        if (existingRecord != null) {
                return Result.error("您本年度教研工作量已存在记录，不能重复添加");
        }
        // 查询该教师的所有 detailjy 记录
        List<Detailjy> detailjys = detailjyService.list(
                new LambdaQueryWrapper<Detailjy>()
                        .eq(Detailjy::getRecipient, jysummary.getName())
                        .eq(Detailjy::getStatus, "审核通过")  // 先筛选审核状态
                        .eq(Detailjy::getYearid, jysummary.getNowyear())// 筛选出指定年份的记录
                        .eq(Detailjy::getEmployeeid, jysummary.getEmployeeid())// 根据员工编号查询
        );
        // 默认设置为 0
        double detailjypoint1 = 0.0;
        double detailjypoint2 = 0.0;
        double detailjypoint3 = 0.0;
        double detailjypoint4 = 0.0;
        double detailjypoint5 = 0.0;
        if (ObjectUtil.isNotEmpty(detailjys)) {
                detailjypoint1 = detailjys.stream()
                        .filter(d -> "教学类项目".equals(d.getDirectory()))
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                detailjypoint2 = detailjys.stream()
                        .filter(d -> "教学论文".equals(d.getDirectory()))
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                detailjypoint3 = detailjys.stream()
                        .filter(d -> "著作及教材".equals(d.getDirectory()))
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                detailjypoint4 = detailjys.stream()
                        .filter(d -> "教学成果".equals(d.getDirectory()))
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();
                detailjypoint5 = detailjys.stream()
                        .filter(d -> "教学平台".equals(d.getDirectory()))
                        .mapToDouble(Detailjy::getWorkload)
                        .sum();

        }
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Teachproject> teachproject1 = teachprojectService.list(new LambdaQueryWrapper<Teachproject>()
                .eq(Teachproject::getNameid, jysummary.getName())
                .eq(Teachproject::getStatus, "审核通过")
                .eq(Teachproject::getStatusid, 1)
                .eq(Teachproject::getYearid, jysummary.getNowyear())
                .eq(Teachproject::getEmployeeid, jysummary.getEmployeeid())
        );

        double teachproject1Point1 = 0.0;
        if (ObjectUtil.isNotEmpty(teachproject1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                teachproject1Point1 = teachproject1.stream()
                        .mapToDouble(Teachproject::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Teachproject> teachproject0 = teachprojectService.list(new LambdaQueryWrapper<Teachproject>()
                .eq(Teachproject::getNameid, jysummary.getName())
                .eq(Teachproject::getStatus, "审核通过")
                .eq(Teachproject::getStatusid, 0)
                .eq(Teachproject::getYearid, jysummary.getNowyear())
                .eq(Teachproject::getEmployeeid, jysummary.getEmployeeid())
        );

        double teachproject0Point1 = 0.0;
        if (ObjectUtil.isNotEmpty(teachproject0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Teachproject project : teachproject0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        teachproject0Point1 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint1(teachproject1Point1 + teachproject0Point1 + detailjypoint1);
//------------------------------------------------------------------------------------
// 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jypaper> jypaper1 = jypaperService.list(new LambdaQueryWrapper<Jypaper>()
                .eq(Jypaper::getNameid, jysummary.getName())
                .eq(Jypaper::getStatus, "审核通过")
                .eq(Jypaper::getStatusid, 1)
                .eq(Jypaper::getYearid, jysummary.getNowyear())
                .eq(Jypaper::getEmployeeid, jysummary.getEmployeeid())
        );

        double jypaper1Point2 = 0.0;
        if (ObjectUtil.isNotEmpty(jypaper1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jypaper1Point2 = jypaper1.stream()
                        .mapToDouble(Jypaper::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jypaper> jypaper0 = jypaperService.list(new LambdaQueryWrapper<Jypaper>()
                .eq(Jypaper::getNameid, jysummary.getName())
                .eq(Jypaper::getStatus, "审核通过")
                .eq(Jypaper::getStatusid, 0)
                .eq(Jypaper::getYearid, jysummary.getNowyear())
                .eq(Jypaper::getEmployeeid, jysummary.getEmployeeid())
        );

        double jypaper0Point2 = 0.0;
        if (ObjectUtil.isNotEmpty(jypaper0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jypaper project : jypaper0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getTitle())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jypaper0Point2 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint2）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint2(jypaper1Point2 + jypaper0Point2 + detailjypoint2);
// ------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Book> book1 = bookService.list(new LambdaQueryWrapper<Book>()
                .eq(Book::getNameid, jysummary.getName())
                .eq(Book::getStatus, "审核通过")
                .eq(Book::getStatusid, 1)
                .eq(Book::getYearid, jysummary.getNowyear())
                .eq(Book::getEmployeeid, jysummary.getEmployeeid())
        );

        double book1Point3 = 0.0;
        if (ObjectUtil.isNotEmpty(book1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                book1Point3 = book1.stream()
                        .mapToDouble(Book::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Book> book0 = bookService.list(new LambdaQueryWrapper<Book>()
                .eq(Book::getNameid, jysummary.getName())
                .eq(Book::getStatus, "审核通过")
                .eq(Book::getStatusid, 0)
                .eq(Book::getYearid, jysummary.getNowyear())
                .eq(Book::getEmployeeid, jysummary.getEmployeeid())
        );

        double book0Point3 = 0.0;
        if (ObjectUtil.isNotEmpty(book0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Book project : book0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getTitle())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        book0Point3 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint3(book1Point3 + book0Point3 + detailjypoint3);
//------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jyaward> jyaward1 = jyawardService.list(new LambdaQueryWrapper<Jyaward>()
                .eq(Jyaward::getNameid, jysummary.getName())
                .eq(Jyaward::getStatus, "审核通过")
                .eq(Jyaward::getStatusid, 1)
                .eq(Jyaward::getYearid, jysummary.getNowyear())
                .eq(Jyaward::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyaward1Point4 = 0.0;
        if (ObjectUtil.isNotEmpty(jyaward1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jyaward1Point4 = jyaward1.stream()
                        .mapToDouble(Jyaward::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jyaward> jyaward0 = jyawardService.list(new LambdaQueryWrapper<Jyaward>()
                .eq(Jyaward::getNameid, jysummary.getName())
                .eq(Jyaward::getStatus, "审核通过")
                .eq(Jyaward::getStatusid, 0)
                .eq(Jyaward::getYearid, jysummary.getNowyear())
                .eq(Jyaward::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyaward0Point4 = 0.0;
        if (ObjectUtil.isNotEmpty(jyaward0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jyaward project : jyaward0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jyaward0Point4 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint4(jyaward1Point4 + jyaward0Point4 + detailjypoint4);
//------------------------------------------------------------------------------------
        // 查询该教师的所有纵向项目是否划拨绩点为1的记录（未划拨）
        List<Jyplatform> jyplatform1 = jyplatformService.list(new LambdaQueryWrapper<Jyplatform>()
                .eq(Jyplatform::getNameid, jysummary.getName())
                .eq(Jyplatform::getStatus, "审核通过")
                .eq(Jyplatform::getStatusid, 1)
                .eq(Jyplatform::getYearid, jysummary.getNowyear())
                .eq(Jyplatform::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyplatform1Point5 = 0.0;
        if (ObjectUtil.isNotEmpty(jyplatform1)) {
                // 汇总该教师的纵向项目绩点（未划拨的全部归自己）
                jyplatform1Point5 = jyplatform1.stream()
                        .mapToDouble(Jyplatform::getWorkload)
                        .sum();
        }

        // 查询该教师的所有纵向项目是否划拨绩点为0的记录（已划拨）
        List<Jyplatform> jyplatform0 = jyplatformService.list(new LambdaQueryWrapper<Jyplatform>()
                .eq(Jyplatform::getNameid, jysummary.getName())
                .eq(Jyplatform::getStatus, "审核通过")
                .eq(Jyplatform::getStatusid, 0)
                .eq(Jyplatform::getYearid, jysummary.getNowyear())
                .eq(Jyplatform::getEmployeeid, jysummary.getEmployeeid())
        );

        double jyplatform0Point5 = 0.0;
        if (ObjectUtil.isNotEmpty(jyplatform0)) {
                // 对于已划拨的项目，需要查询该项目划拨给他人绩点总和
                for (Jyplatform project : jyplatform0) {
                        // 查询该项目划拨给其他人的绩点总和
                        List<Detailjy> allocatedDetails = detailjyService.list(new LambdaQueryWrapper<Detailjy>()
                                .eq(Detailjy::getBelongingname, project.getName())
                                .eq(Detailjy::getYearid, project.getYearid())
                                .eq(Detailjy::getStatus, "审核通过"));

                        double allocatedPoints = allocatedDetails.stream()
                                .mapToDouble(Detailjy::getWorkload)
                                .sum();

                        // 项目总绩点减去划拨给他人的绩点才是留给自己的
                        jyplatform0Point5 += (project.getWorkload() - allocatedPoints);

                }
        }

        // 设置纵向项目绩点（detailkypoint1）为未划拨项目绩点 + 已划拨项目剩余绩点+他人划拨给自己的
        jysummary.setPoint5(jyplatform1Point5 + jyplatform0Point5 + detailjypoint5);
        double totalWorkload = 0.0;
        if (jysummary.getPoint1() != null) totalWorkload += jysummary.getPoint1();
        if (jysummary.getPoint2() != null) totalWorkload += jysummary.getPoint2();
        if (jysummary.getPoint3() != null) totalWorkload += jysummary.getPoint3();
        if (jysummary.getPoint4() != null) totalWorkload += jysummary.getPoint4();
        if (jysummary.getPoint5() != null) totalWorkload += jysummary.getPoint5();
        jysummary.setSummary(totalWorkload);
        return Result.success(jysummaryService.updateById(jysummary));
        }

/**
 * 查询所有Jysummary
 * @return
 */
@Operation(summary = "查询所有Jysummary")
@GetMapping
public Result findAll(){
        return Result.success(jysummaryService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(jysummaryService.getById(id));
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

        LambdaQueryWrapper<Jysummary>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(department)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jysummary::getDepartment,department);
        }
        if (StrUtil.isNotEmpty(name)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jysummary::getName,name);
        }
        if (StrUtil.isNotEmpty(nowyear)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Jysummary::getNowyear,nowyear);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")){
                queryWrapper.eq(Jysummary::getEmployeeid,userService.getUserInfo().getUsername());
        }
        //数学系副主任
        if(StpUtil.hasRole("chair1")) {
                queryWrapper.eq(Jysummary::getDepartment, "数学系");
        }
        //信息与计算科学系副主任
        if(StpUtil.hasRole("chair3")) {
                queryWrapper.eq(Jysummary::getDepartment, "信息与计算科学系");
        }
        //统计与数据科学系副主任
        if(StpUtil.hasRole("chair2")) {
                queryWrapper.eq(Jysummary::getDepartment, "统计与数据科学系");
        }

        queryWrapper.orderByDesc(Jysummary::getId);
        return Result.success(jysummaryService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(jysummaryService.removeById(id));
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
        return Result.success(jysummaryService.removeByIds(Arrays.asList(ids)));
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

        List<Jysummary> list = jysummaryService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("jysummary导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Jysummary.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Jysummary.class, new PageReadListener<Jysummary>(dataList -> {
        dataList.forEach(entity -> jysummaryService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }