package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.authority.entity.*;
import com.example.authority.mapper.TeacherinfoMapper;
import com.example.authority.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:TeacherinfoServiceImpl
 * @description: 教师信息 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
        public class TeacherinfoServiceImpl extends ServiceImpl<TeacherinfoMapper, Teacherinfo>implements TeacherinfoService {
        @Resource
        private KysummaryService kysummaryService;
        @Resource
        private JysummaryService jysummaryService;
        @Resource
        private JxsummaryService jxsummaryService;
        @Resource
        private MsworkloadService msworkloadService;
        @Resource
        private FeeinfoService feeinfoService;
        @Override
        public void recalculateAllWorkload() {
                // 获取所有教研工作量记录
                List<Teacherinfo> teacherinfoList = this.list();

                for (Teacherinfo teacherinfo : teacherinfoList) {
                        // 重新计算各项绩点
                        recalculateWorkload(teacherinfo);
                }
        }
        public void recalculateWorkload(Teacherinfo teacherinfo) {
                //把其它系统汇总的绩点填充到教师信息中
                if (ObjectUtil.isNotEmpty(teacherinfo.getName())) {
                        // 查询该教师的所有 kysummaryService 记录
                        List<Kysummary> kysummary = kysummaryService.list(new LambdaQueryWrapper<Kysummary>()
                                .eq(Kysummary::getEmployeeid, teacherinfo.getEmployeeid())
                                .eq(Kysummary::getNowyear, teacherinfo.getYearid())
                        );
                        // 查询该教师的所有 jysummaryService 记录
                        List<Jysummary> jysummary = jysummaryService.list(new LambdaQueryWrapper<Jysummary>()
                                .eq(Jysummary::getEmployeeid, teacherinfo.getEmployeeid())
                                .eq(Jysummary::getNowyear, teacherinfo.getYearid())
                        );

                        double pointkysummary = 0;
                        if (ObjectUtil.isNotEmpty(kysummary)) {
                                pointkysummary = kysummary.get(0).getSummary();
                        }
                        double pointjysummary = 0;
                        if (ObjectUtil.isNotEmpty(jysummary)) {
                                pointjysummary = jysummary.get(0).getSummary();
                        }

                        teacherinfo.setResearchpoints(pointkysummary + pointjysummary);
                        // 查询该教师的所有 msworkloadService 记录
                        List<Msworkload> msworkload = msworkloadService.list(new LambdaQueryWrapper<Msworkload>()
                                .eq(Msworkload::getEmployeeid, teacherinfo.getEmployeeid())
                                .eq(Msworkload::getYearid, teacherinfo.getYearid())
                        );
                        double pointmsworkload = 0;
                        if (ObjectUtil.isNotEmpty(msworkload)) {
                                pointmsworkload = msworkload.get(0).getWorkload();
                        }
                        teacherinfo.setMspoints(pointmsworkload);
                        // 查询该教师的所有 feeinfoService 记录
                        List<Feeinfo> feeinfo = feeinfoService.list(new LambdaQueryWrapper<Feeinfo>()
                                .eq(Feeinfo::getEmployeeid, teacherinfo.getEmployeeid())
                                .eq(Feeinfo::getYearid, teacherinfo.getYearid())
                        );
                        double pointfeeinfo = 0;
                        if (ObjectUtil.isNotEmpty(feeinfo)) {
                                pointfeeinfo = feeinfo.get(0).getMoney();
                        }
                        teacherinfo.setCompensation(pointfeeinfo);

                        // 查询该教师的所有 jxsummaryService 记录
                        List<Jxsummary> jxsummary = jxsummaryService.list(new LambdaQueryWrapper<Jxsummary>()
                                .eq(Jxsummary::getEmployeeid, teacherinfo.getEmployeeid())
                                .eq(Jxsummary::getNowyear, teacherinfo.getYearid())
                        );

                        double pointjxsummary = 0;
                        if (ObjectUtil.isNotEmpty(jxsummary)) {
                                pointjxsummary = jxsummary.get(0).getSummary();
                        }
                        teacherinfo.setTeachingpoints(pointjxsummary);
                        //合计超工作量绩点 = (教学工作量基准 + 研究工作量基准 + 管理服务工作量基准) - (年度教学绩点 + 年度研究绩点 + 年度管理服务绩点)
                        teacherinfo.setExcesspoints(teacherinfo.getTeachingpoints() + teacherinfo.getResearchpoints() + teacherinfo.getMspoints()
                                - teacherinfo.getTeachingstandard() - teacherinfo.getResearchstandard() - teacherinfo.getMsstandard());
                        this.updateById(teacherinfo);
                }

        }

        }
