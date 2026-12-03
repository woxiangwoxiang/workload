package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.authority.entity.*;
import com.example.authority.mapper.JysummaryMapper;
import com.example.authority.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:JysummaryServiceImpl
 * @description: 教研工作量汇总 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
        public class JysummaryServiceImpl extends ServiceImpl<JysummaryMapper, Jysummary>implements JysummaryService {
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
        @Override
        public void recalculateAllJysummary() {
                // 获取所有教研工作量记录
                List<Jysummary> jysummaryList = this.list();

                for (Jysummary jysummary : jysummaryList) {
                        // 重新计算各项绩点
                        recalculateJysummary(jysummary);
                }
        }


        public void recalculateJysummary(Jysummary jysummary) {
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
                // 获取当前用户信息
                // 更新记录
                this.updateById(jysummary);
        }
        }
