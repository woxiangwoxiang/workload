package com.example.authority.controller;
import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.EasyExcel;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.read.listener.PageReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.authority.common.Result;
import com.example.authority.entity.Hprojects;
import com.example.authority.entity.Zprojects;
import com.example.authority.service.UserService;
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

import com.example.authority.service.PaperinfoService;
import com.example.authority.entity.Paperinfo;



/**
 * @program: authority-2026.0.3
 * @ClassName:PaperinfoController
 * @description: PaperinfoController前端控制器
 * @author:dyy
 * @Version 3.0
 **/
@Tag(name = "科研论文 前端控制器")
    @RestController
@RequestMapping("/paperinfo")
    public class PaperinfoController {

@Resource
private PaperinfoService paperinfoService;
@Resource
private UserService userService;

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
         * 从日期字符串中提取年份（提取前4位数字）
         * @param dateStr 日期字符串
         * @return 年份
         */
        private int extractYear(String dateStr) {
                if (dateStr == null || dateStr.isEmpty()) {
                        throw new IllegalArgumentException("日期不能为空");
                }

                // 提取前4位数字
                StringBuilder yearBuilder = new StringBuilder();
                for (char c : dateStr.toCharArray()) {
                        if (Character.isDigit(c)) {
                                yearBuilder.append(c);
                                if (yearBuilder.length() == 4) {
                                        break;
                                }
                        }
                }

                if (yearBuilder.length() != 4) {
                        throw new IllegalArgumentException("无法从发表日期中判断有效年份: " + dateStr);
                }

                return Integer.parseInt(yearBuilder.toString());
        }

        /**
 * 新增
 * @param paperinfo
 * @return
 */
@Operation(summary = "新增")
@PostMapping
public Result save(@RequestBody Paperinfo paperinfo){
        paperinfo.setNameid(userService.getUserInfo().getNickname());
        paperinfo.setEmployeeid(userService.getUserInfo().getUsername());
        // 检查是否存在相同的论文记录
        List<Paperinfo> existingPapers = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                .eq(Paperinfo::getPaperTitle, paperinfo.getPaperTitle()));

        if (!existingPapers.isEmpty()) {
                Paperinfo existingPaper = existingPapers.get(0);
                return Result.error("论文题目《" + paperinfo.getPaperTitle() + "》已经由"
                        + "姓名:"+existingPaper.getNameid() + " 工号:" + existingPaper.getEmployeeid() + "提交");
        }


        // 只有在提交 Q 类期刊时才校验限制
        if (Arrays.asList("Q1", "Q2", "Q3/Q4", "过渡期Q1","过渡期Q2").contains(paperinfo.getJournalZone())) {
                // 提取聘期范围
                String[] term = paperinfo.getPeriod().split("-");
                if (term.length != 2) {
                        return Result.error("聘期格式错误，请使用“起始年-结束年”格式，例如：2024-2027");
                }

                int termStart = Integer.parseInt(term[0]);
                int termEnd = Integer.parseInt(term[1]);

                // 提取论文发表年份
                /*int currentYear = Integer.parseInt(paperinfo.getPublishDate().split("-")[0]);*/
// 修改为：
                int currentYear = extractYear(paperinfo.getPublishDate());
                // 判断是否落在当前聘期内
                if (currentYear >= termStart && currentYear <= termEnd) {
                        List<Paperinfo> qPapers = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                                .eq(Paperinfo::getAuthor, userService.getUserInfo().getNickname())
                                .in(Paperinfo::getJournalZone, Arrays.asList("Q1", "Q2", "Q3/Q4", "过渡期Q1","过渡期Q2")));

                        // 过滤出该聘期内的论文
                        List<Paperinfo> papersInTerm = qPapers.stream()
                                .filter(p -> {
                                        int year = extractYear(p.getPublishDate());
                                        return year >= termStart && year <= termEnd;
                                })
                                .toList();

                        if (papersInTerm.size() >= 4) {
                                return Result.error("您在当前聘期 (" + termStart + "-" + termEnd + ") 内 Q 类期刊论文已满 4 篇，无法提交！");
                        }
                }
        }

        return Result.success(paperinfoService.save(paperinfo));
        }
/**
* 修改
*
* @param paperinfo
* @return
*/
@Operation(summary = "修改")
@PutMapping("/{id}")
public Result update(@PathVariable Long id,@RequestBody Paperinfo paperinfo) {
        // 检查是否存在相同的论文记录
        List<Paperinfo> existingPapers = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                .eq(Paperinfo::getPaperTitle, paperinfo.getPaperTitle())
                .ne(Paperinfo::getId, paperinfo.getId()));
        if (!existingPapers.isEmpty()) {
                Paperinfo existingPaper = existingPapers.get(0);
                return Result.error("论文题目《" + paperinfo.getPaperTitle() + "》已经由"
                        + "姓名:"+existingPaper.getNameid() + " 工号:" + existingPaper.getEmployeeid() + "提交");
        }
        // 只有在提交 Q 类期刊时才校验限制
        if (Arrays.asList("Q1", "Q2", "Q3/Q4","过渡期Q1","过渡期Q2").contains(paperinfo.getJournalZone())) {
                // 提取聘期范围
                String[] term = paperinfo.getPeriod().split("-");
                if (term.length != 2) {
                        return Result.error("聘期格式错误，请使用“起始年-结束年”格式，例如：2024-2027");
                }

                int termStart = Integer.parseInt(term[0]);
                int termEnd = Integer.parseInt(term[1]);

                // 提取论文发表年份
                int currentYear = extractYear(paperinfo.getPublishDate());
                // 提取论文发表年份
                /*String[] dateParts = paperinfo.getPublishDate().split(" ")[0].split("-");
                int currentYear;
                try {
                        currentYear = Integer.parseInt(dateParts[0]);
                } catch (NumberFormatException e) {
                        return Result.error("发表日期格式错误，请使用正确的日期格式，如：2024.1 或 2024-11 或 2024-11-01");
                }*/
                // 判断是否落在当前聘期内
                if (currentYear >= termStart && currentYear <= termEnd) {
                        List<Paperinfo> qPapers = paperinfoService.list(new LambdaQueryWrapper<Paperinfo>()
                                .eq(Paperinfo::getAuthor, userService.getUserInfo().getNickname())
                                .in(Paperinfo::getJournalZone, Arrays.asList("Q1", "Q2", "Q3/Q4", "过渡期Q1","过渡期Q2"))
                                .ne(Paperinfo::getId, id)); // 排除当前修改的论文

                        // 过滤出该聘期内的论文
                        List<Paperinfo> papersInTerm = qPapers.stream()
                                .filter(p -> {
                                        int year = Integer.parseInt(p.getPublishDate().split(" ")[0].split("-")[0]);
                                        return year >= termStart && year <= termEnd;
                                })
                                .toList();

                        if (papersInTerm.size() >= 3) {
                                return Result.error("您在当前聘期 (" + termStart + "-" + termEnd + ") 内 Q 类期刊论文已满 3 篇，无法提交！");
                        }
                }
        }
        return Result.success(paperinfoService.updateById(paperinfo));
        }

/**
 * 查询所有Paperinfo
 * @return
 */
@Operation(summary = "查询所有Paperinfo")
@GetMapping
public Result findAll(){
        return Result.success(paperinfoService.list());
        }
/**
  * 获取单个
  * @param id
  * @return
  */
@Operation(summary = "获取单个")
@GetMapping("/{id}")
public Result findOne(@PathVariable Integer id){
        return Result.success(paperinfoService.getById(id));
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
        @RequestParam(defaultValue = "") String author,
        @RequestParam(defaultValue = "") String journalZone,
        @RequestParam(defaultValue = "") String status,
@RequestParam(defaultValue = "1") Integer pageNum,
@RequestParam(defaultValue = "10") Integer pageSize){

        LambdaQueryWrapper<Paperinfo>queryWrapper=new LambdaQueryWrapper();
        if (StrUtil.isNotEmpty(author)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Paperinfo::getAuthor,author);
        }
        if (StrUtil.isNotEmpty(journalZone)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.like(Paperinfo::getJournalZone,journalZone);
        }
        if (StrUtil.isNotEmpty(status)) {
            // name 不为空且不是空字符串的处理逻辑
            queryWrapper.eq(Paperinfo::getStatus,status);
        }
        //教师只看自己
        if(StpUtil.hasRole("teacher")){
                queryWrapper.or().like(Paperinfo::getAuthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Paperinfo::getCfirstAuthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Paperinfo::getFirstAuthor,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Paperinfo::getNameid,userService.getUserInfo().getNickname());
                queryWrapper.or().like(Paperinfo::getEmployeeid,userService.getUserInfo().getUsername());
        }

        queryWrapper.orderByDesc(Paperinfo::getId);
        return Result.success(paperinfoService.page(new Page<>(pageNum,pageSize),queryWrapper));

        }
/**
* 单个删除
* @param id
* @return
*/
@Operation(summary = "单个删除")
@DeleteMapping("/{id}")
public Result delete(@PathVariable Integer id){
        return Result.success(paperinfoService.removeById(id));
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
        return Result.success(paperinfoService.removeByIds(Arrays.asList(ids)));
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

        List<Paperinfo> list = paperinfoService.listByIds(Arrays.asList(ids));
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
        String fileName = URLEncoder.encode("paperinfo导出数据", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), Paperinfo.class).sheet("sheel1").doWrite(list);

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
        EasyExcel.read(file.getInputStream(), Paperinfo.class, new PageReadListener<Paperinfo>(dataList -> {
        dataList.forEach(entity -> paperinfoService.save(entity.toBuilder().id(null).build()));
        })).sheet().doRead();
        return Result.success();
        }

        }