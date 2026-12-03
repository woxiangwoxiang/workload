package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.authority.common.Result;
import com.example.authority.entity.*;
import com.example.authority.mapper.JxsummaryMapper;
import com.example.authority.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:JxsummaryServiceImpl
 * @description: 教学工作量汇总 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
public class JxsummaryServiceImpl extends ServiceImpl<JxsummaryMapper, Jxsummary>implements JxsummaryService {
        @Resource
        private BsService bsService;
        @Resource
        private PostgraduateService postgraduateService;
        @Resource
        private UgcaculateService ugcaculateService;
        @Resource
        private PgworkloadService pgworkloadService;
        @Resource
        private MsworkloadService msworkloadService;
        @Override
        public void recalculateAllJxsummary() {
                // 获取所有科研工作量记录
                List<Jxsummary> jxsummaryList = this.list();

                for (Jxsummary jxsummary : jxsummaryList) {
                        // 重新计算各项绩点
                        recalculateJxsummary(jxsummary);
                }
        }
        public void recalculateJxsummary(Jxsummary jxsummary) {
                // 重新计算各个分类的绩点（参考jxsummaryController中的逻辑）
                jxsummary.setPoint5(ObjectUtil.isNotEmpty(jxsummary.getPoint5()) ? jxsummary.getPoint5() : 0);
                List<Ugcaculate> ugcaculate = ugcaculateService.list(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Ugcaculate::getStatus, "确认无误")
                                .or().eq(Ugcaculate::getStatus, "审核通过"))
                        .eq(Ugcaculate::getYearid, jxsummary.getNowyear())
                );
                double point1 = 0.0;
                if (ObjectUtil.isNotEmpty(ugcaculate)) {
                        //把bs绩点汇总加起来
                        point1 = ugcaculate.stream()
                                .mapToDouble(Ugcaculate::getWorkload)
                                .sum();

                }
                /*if (ObjectUtil.isNotEmpty(ugcaculate)) {
                        // 筛选课程分类为"公共课"和"专业课"的数据，并乘以0.97
                        point1  = ugcaculate.stream()
                                .filter(item -> "公共课".equals(item.getCourseid()) || "专业课".equals(item.getCourseid()))
                                .mapToDouble(Ugcaculate::getWorkload)
                                .sum() * 0.97;
                        // 现在point1等于教学工作量（公共课+专业课）*0.97 + 实践环节工作量
                        teachingWorkload = ugcaculate.stream()
                                .filter(item -> "实践环节".equals(item.getCourseid())) // 这里假设监考的课程分类为"监考"，请根据实际数据结构调整
                                .mapToDouble(Ugcaculate::getWorkload)
                                .sum();
                }*/


                List<Postgraduate> postgraduate = postgraduateService.list(new LambdaQueryWrapper<Postgraduate>()
                        .eq(Postgraduate::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Postgraduate::getStatus, "确认无误")
                                .or().eq(Postgraduate::getStatus, "审核通过"))
                        .eq(Postgraduate::getYearid, jxsummary.getNowyear())
                );
                double point2 = 0.0;
                if (ObjectUtil.isNotEmpty(postgraduate)) {
                        //把bs绩点汇总加起来
                        point2 = postgraduate.stream()
                                .mapToDouble(Postgraduate::getWorkload)
                                .sum();
                }
                List<Bs> bs = bsService.list(new LambdaQueryWrapper<Bs>()
                        .eq(Bs::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Bs::getStatus, "确认无误")
                                .or().eq(Bs::getStatus, "审核通过"))
                        .eq(Bs::getYearid, jxsummary.getNowyear())
                );
                double point3 = 0.0;
                if (ObjectUtil.isNotEmpty(bs)) {
                        //把bs绩点汇总加起来
                        point3 = bs.stream()
                                .mapToDouble(Bs::getWorkload)
                                .sum();

                }
                List<Pgworkload> pgworkload = pgworkloadService.list(new LambdaQueryWrapper<Pgworkload>()
                        .eq(Pgworkload::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Pgworkload::getStatus, "确认无误")
                                .or().eq(Pgworkload::getStatus, "审核通过"))
                        .eq(Pgworkload::getYearid, jxsummary.getNowyear())
                );
                double point4 = 0.0;
                if (ObjectUtil.isNotEmpty(pgworkload)) {
                        //把bs绩点汇总加起来
                        point4 = pgworkload.stream()
                                .mapToDouble(Pgworkload::getWorkload)
                                .sum();

                }
                //查询该教师当前年度管理服务绩点
                List<Msworkload> msworkload = msworkloadService.list(new LambdaQueryWrapper<Msworkload>()
                        .eq(Msworkload::getEmployeeid, jxsummary.getEmployeeid())
                        .eq(Msworkload::getYearid, jxsummary.getNowyear())
                );
                double point6 = 0.0;//新教师助教绩点
                if (ObjectUtil.isNotEmpty(msworkload)) {
                        point6 = msworkload.stream()
                                .mapToDouble(Msworkload::getPoint1)
                                .sum();
                }
                double summary =0.0;
                summary = point1 + point2 + point3 + point4 + point6 + jxsummary.getPoint5();
                jxsummary.setPoint1(point1);
                jxsummary.setPoint2(point2);
                jxsummary.setPoint3(point3);
                jxsummary.setPoint4(point4);
                jxsummary.setSummary(summary);
                // 更新记录
                this.updateById(jxsummary);
        }


}

