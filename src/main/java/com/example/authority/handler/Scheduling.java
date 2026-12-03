package com.example.authority.handler;

import com.example.authority.service.*;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class Scheduling {

    @Resource
    private KysummaryService kysummaryService;
    @Resource
    private JxsummaryService jxsummaryService;
    @Resource
    private JysummaryService jysummaryService;
    @Resource
    private TeacherinfoService teacherinfoService;
    @Resource
    private FeeinfoService feeinfoService;
    @Resource
    private MsworkloadService msworkloadService;

    /*@Scheduled(cron = "0 0 0 * * ?")*/

    @Scheduled(cron = "0 */10 8-18 * 12,1 ?")
    public void updateKysummaryDaily() {
        System.out.println("开始执行科研工作量汇总定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新科研工作量汇总
            kysummaryService.recalculateAllKysummary();
            System.out.println("科研工作量汇总更新完成: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("科研工作量汇总更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @Scheduled(cron = "0 */10 8-18 * 12,1 ?")
    public void updateJxsummaryDaily() {
        System.out.println("开始执行教学工作量汇总定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新科研工作量汇总
            jxsummaryService.recalculateAllJxsummary();
            System.out.println("教学工作量汇总更新完成: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("教学工作量汇总更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @Scheduled(cron = "0 */10 8-18 * 12,1 ?")
    public void updateJysummaryDaily() {
        System.out.println("开始执行教研工作量汇总定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新科研工作量汇总
            jysummaryService.recalculateAllJysummary();
            System.out.println("教研工作量汇总更新完成: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("教研工作量汇总更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @Scheduled(cron = "0 */10 8-18 * 12,1 ?")
    public void updateFeeinfoDaily() {
        System.out.println("开始执行酬金信息定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新费用信息
            feeinfoService.recalculateAllFeeinfo();
            System.out.println("酬金信息更新完成: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("酬金信息更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Scheduled(cron = "0 */10 8-18 * 12,1 ?")
    public void updateMsworkloadDaily() {
        System.out.println("开始执行管理服务绩点定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新管理服务绩点
            msworkloadService.recalculateAllMsworkload();
            System.out.println("管理服务绩点更新完成: " + java.time.LocalDateTime.now());
        }
        catch (Exception e) {
            System.err.println("管理服务绩点更新失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @Scheduled(cron = "0 */15 8-18 * 12,1 ?")
    public void updateTeacherinfoDaily() {
        System.out.println("开始执行教师信息定时更新任务: " + java.time.LocalDateTime.now());
        try {
            // 调用服务方法重新计算和更新教师信息
            teacherinfoService.recalculateAllWorkload();
            System.out.println("教师信息更新完成: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("教师信息更新失败: " + e.getMessage());
            e.printStackTrace();
    }
}
}
