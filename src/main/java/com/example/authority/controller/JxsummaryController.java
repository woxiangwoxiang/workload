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
 * @ClassName:JxsummaryController
 * @description: JxsummaryController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "教学工作量汇总 前端控制器")
@RestController
@RequestMapping("/jxsummary")
public class JxsummaryController {

        @Resource
        private JxsummaryService jxsummaryService;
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
        @Resource
        private MsworkloadService msworkloadService;

        /**
         * 新增
         * @param jxsummary
         * @return
         */
        @Operation(summary = "新增")
        @PostMapping
        public Result save(@RequestBody Jxsummary jxsummary){
                // 检查是否已存在相同工号和统计年份的其他记录
                Jxsummary existingRecord = jxsummaryService.getOne(new LambdaQueryWrapper<Jxsummary>()
                        .eq(Jxsummary::getEmployeeid, jxsummary.getEmployeeid())
                        .eq(Jxsummary::getNowyear, jxsummary.getNowyear())
                );

                if (existingRecord != null) {
                        return Result.error("您本年度教学工作量已存在记录，不能重复添加");
                }
                jxsummary.setPoint5(ObjectUtil.isNotEmpty(jxsummary.getPoint5()) ? jxsummary.getPoint5() : 0);
                List<Ugcaculate> ugcaculate = ugcaculateService.list(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Ugcaculate::getStatus, "确认无误")
                                .or().eq(Ugcaculate::getStatus, "审核通过"))
                        .eq(Ugcaculate::getYearid, jxsummary.getNowyear())
                );
                double point1 = 0.0;
                if (ObjectUtil.isNotEmpty(ugcaculate)) {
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
        /*if (ObjectUtil.isNotEmpty(ugcaculate)) {
                // 筛选课程分类为"公共课"和"专业课"的数据，以及课程分类为"实践环节"且备注包含"理论部分"的数据，并乘以0.97
                point1 = ugcaculate.stream()
                        .filter(item ->
                                ("公共课".equals(item.getCourseid()) || "专业课".equals(item.getCourseid())) ||
                                        ("实践环节".equals(item.getCourseid()) && item.getRemarks() != null && item.getRemarks().contains("理论部分"))
                        )
                        .mapToDouble(Ugcaculate::getWorkload)
                        .sum();

                // 筛选课程分类为"实践环节"且备注不包含"理论部分"的数据，直接统计不乘系数
                teachingWorkload = ugcaculate.stream()
                        .filter(item ->
                                "实践环节".equals(item.getCourseid()) &&
                                        (item.getRemarks() == null || !item.getRemarks().contains("理论部分"))
                        )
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





        /*if (ObjectUtil.isNotEmpty(jxsummary.getName())) {
                // 查询该教师的所有 detailky 记录
                List<Detailjx> detailjxs = detailjxService.list(
                        new LambdaQueryWrapper<Detailjx>()
                                .eq(Detailjx::getRecipient, jxsummary.getName())
                                .eq(Detailjx::getStatus, "审核通过")  // 先筛选审核状态
                                .eq(Detailjx::getYearid, jxsummary.getNowyear())// 筛选出指定年份的记录
                );

                // 默认设置为 0
                double point1 = 0.0;
                double point2 = 0.0;
                double point3 = 0.0;
                double point4 = 0.0;

                if (ObjectUtil.isNotEmpty(detailjxs)) {
                        point1 = detailjxs.stream()
                                .filter(d -> "本科教学工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point2 = detailjxs.stream()
                                .filter(d -> "研究生教学工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point3 = detailjxs.stream()
                                .filter(d -> "毕业设计".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point4 = detailjxs.stream()
                                .filter(d -> "导师指导工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();


                        jxsummary.setPoint1(point1);
                        jxsummary.setPoint2(point2);
                        jxsummary.setPoint3(point3);
                        jxsummary.setPoint4(point4);

                        double totalWorkload = point1 + point2 + point3 + point4;
                        jxsummary.setSummary(totalWorkload);
                }
                else {
                        jxsummary.setPoint1(point1);
                        jxsummary.setPoint2(point2);
                        jxsummary.setPoint3(point3);
                        jxsummary.setPoint4(point4);
                        double totalWorkload = point1 + point2 + point3 + point4;
                        jxsummary.setSummary(totalWorkload);
                }
            }*/
                return Result.success(jxsummaryService.save(jxsummary));
        }
        /**
         * 修改
         *
         * @param jxsummary
         * @return
         */
        @Operation(summary = "修改")
        @PutMapping("/{id}")
        public Result update(@PathVariable Long id,@RequestBody Jxsummary jxsummary) {
                // 检查是否已存在相同工号和统计年份的其他记录
                Jxsummary existingRecord = jxsummaryService.getOne(new LambdaQueryWrapper<Jxsummary>()
                        .eq(Jxsummary::getEmployeeid, jxsummary.getEmployeeid())
                        .eq(Jxsummary::getNowyear, jxsummary.getNowyear())
                        .ne(Jxsummary::getId, jxsummary.getId()) // 排除当前正在更新的记录
                );

                if (existingRecord != null) {
                        return Result.error("您本年度教学工作量已存在记录，不能重复添加");
                }
                jxsummary.setPoint5(ObjectUtil.isNotEmpty(jxsummary.getPoint5()) ? jxsummary.getPoint5() : 0);
                List<Ugcaculate> ugcaculate = ugcaculateService.list(new LambdaQueryWrapper<Ugcaculate>()
                        .eq(Ugcaculate::getEmployeeid, jxsummary.getEmployeeid())
                        .and(wrapper -> wrapper.eq(Ugcaculate::getStatus, "确认无误")
                                .or().eq(Ugcaculate::getStatus, "审核通过"))
                        .eq(Ugcaculate::getYearid, jxsummary.getNowyear())
                );
                // 公共课和专业课的教学工作量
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
        /*if (ObjectUtil.isNotEmpty(ugcaculate)) {
                // 筛选课程分类为"公共课"和"专业课"的数据，以及课程分类为"实践环节"且备注包含"理论部分"的数据，并乘以0.97
                point1 = ugcaculate.stream()
                        .filter(item ->
                                ("公共课".equals(item.getCourseid()) || "专业课".equals(item.getCourseid())) ||
                                        ("实践环节".equals(item.getCourseid()) && item.getRemarks() != null && item.getRemarks().contains("理论部分"))
                        )
                        .mapToDouble(Ugcaculate::getWorkload)
                        .sum() * 0.97;

                // 筛选课程分类为"实践环节"且备注不包含"理论部分"的数据，直接统计不乘系数
                teachingWorkload = ugcaculate.stream()
                        .filter(item ->
                                "实践环节".equals(item.getCourseid()) &&
                                        (item.getRemarks() == null || !item.getRemarks().contains("理论部分"))
                        )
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
        /*if (ObjectUtil.isNotEmpty(jxsummary.getName())) {
                // 查询该教师的所有 detailky 记录
                List<Detailjx> detailjxs = detailjxService.list(
                        new LambdaQueryWrapper<Detailjx>()
                                .eq(Detailjx::getRecipient, jxsummary.getName())
                                .eq(Detailjx::getStatus, "审核通过")  // 先筛选审核状态
                                .eq(Detailjx::getYearid, jxsummary.getNowyear())// 筛选出指定年份的记录
                );

                // 默认设置为 0
                double point1 = 0.0;
                double point2 = 0.0;
                double point3 = 0.0;
                double point4 = 0.0;

                if (ObjectUtil.isNotEmpty(detailjxs)) {
                        point1 = detailjxs.stream()
                                .filter(d -> "本科教学工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point2 = detailjxs.stream()
                                .filter(d -> "研究生教学工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point3 = detailjxs.stream()
                                .filter(d -> "毕业设计".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();

                        point4 = detailjxs.stream()
                                .filter(d -> "导师指导工作量".equals(d.getDirectory()))
                                .mapToDouble(Detailjx::getWorkload)
                                .sum();


                        jxsummary.setPoint1(point1);
                        jxsummary.setPoint2(point2);
                        jxsummary.setPoint3(point3);
                        jxsummary.setPoint4(point4);

                        double totalWorkload = point1 + point2 + point3 + point4;
                        jxsummary.setSummary(totalWorkload);
                }
                else {
                        jxsummary.setPoint1(point1);
                        jxsummary.setPoint2(point2);
                        jxsummary.setPoint3(point3);
                        jxsummary.setPoint4(point4);
                        double totalWorkload = point1 + point2 + point3 + point4;
                        jxsummary.setSummary(totalWorkload);
                }
        }*/
                return Result.success(jxsummaryService.updateById(jxsummary));
        }

        /**
         * 查询所有Jxsummary
         * @return
         */
        @Operation(summary = "查询所有Jxsummary")
        @GetMapping
        public Result findAll(){
                return Result.success(jxsummaryService.list());
        }
        /**
         * 获取单个
         * @param id
         * @return
         */
        @Operation(summary = "获取单个")
        @GetMapping("/{id}")
        public Result findOne(@PathVariable Integer id){
                return Result.success(jxsummaryService.getById(id));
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

                LambdaQueryWrapper<Jxsummary>queryWrapper=new LambdaQueryWrapper();
                if (StrUtil.isNotEmpty(department)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Jxsummary::getDepartment,department);
                }
                if (StrUtil.isNotEmpty(name)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Jxsummary::getName,name);
                }
                if (StrUtil.isNotEmpty(nowyear)) {
                        // name 不为空且不是空字符串的处理逻辑
                        queryWrapper.like(Jxsummary::getNowyear,nowyear);
                }
                //教师只看自己
                if(StpUtil.hasRole("teacher")) {
                        queryWrapper.eq(Jxsummary::getName, userService.getUserInfo().getNickname());
                }
                //数学系副主任
                if(StpUtil.hasRole("chair1")) {
                        queryWrapper.eq(Jxsummary::getDepartment, "数学系");
                }
                //信息与计算科学系副主任
                if(StpUtil.hasRole("chair3")) {
                        queryWrapper.eq(Jxsummary::getDepartment, "信息与计算科学系");
                }
                //统计与数据科学系副主任
                if(StpUtil.hasRole("chair2")) {
                        queryWrapper.eq(Jxsummary::getDepartment, "统计与数据科学系");
                }

                queryWrapper.orderByDesc(Jxsummary::getId);
                return Result.success(jxsummaryService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
        /**
         * 单个删除
         * @param id
         * @return
         */
        @Operation(summary = "单个删除")
        @DeleteMapping("/{id}")
        public Result delete(@PathVariable Integer id){
                return Result.success(jxsummaryService.removeById(id));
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
                return Result.success(jxsummaryService.removeByIds(Arrays.asList(ids)));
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

                List<Jxsummary> list = jxsummaryService.listByIds(Arrays.asList(ids));
                // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
                response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                response.setCharacterEncoding("utf-8");
                // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
                String fileName = URLEncoder.encode("jxsummary导出数据", "UTF-8").replaceAll("\\+", "%20");
                response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
                EasyExcel.write(response.getOutputStream(), Jxsummary.class).sheet("sheel1").doWrite(list);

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
                EasyExcel.read(file.getInputStream(), Jxsummary.class, new PageReadListener<Jxsummary>(dataList -> {
                        dataList.forEach(entity -> jxsummaryService.save(entity.toBuilder().id(null).build()));
                })).sheet().doRead();
                return Result.success();
        }

}