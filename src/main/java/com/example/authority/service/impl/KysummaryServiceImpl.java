package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.authority.entity.*;
import com.example.authority.mapper.KysummaryMapper;
import com.example.authority.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:KysummaryServiceImpl
 * @description: 科研工作量汇总 service实现类
 * @author:dyy
 * @Version 3.0
 **/

@Service
        public class KysummaryServiceImpl extends ServiceImpl<KysummaryMapper, Kysummary>implements KysummaryService {
        @Resource
        private DetailkyService detailkyService;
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

        @Override
        public void recalculateAllKysummary() {
                // 获取所有科研工作量记录
                List<Kysummary> kysummaryList = this.list();

                for (Kysummary kysummary : kysummaryList) {
                        // 重新计算各项绩点
                        recalculateKysummary(kysummary);
                }
        }


        public void recalculateKysummary(Kysummary kysummary) {
                // 重新计算各个分类的绩点（参考KysummaryController中的逻辑）
                // 1. 计算detailky中的各项绩点
                List<Detailky> detailkys = detailkyService.list(
                        new LambdaQueryWrapper<Detailky>()
                                .eq(Detailky::getRecipient, kysummary.getName())
                                .eq(Detailky::getStatus, "审核通过")
                                .eq(Detailky::getYearid, kysummary.getNowyear())
                                .eq(Detailky::getEmployeeid, kysummary.getEmployeeid())
                );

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
                // 更新记录
                this.updateById(kysummary);
        }
        }

