package com.example.authority.handler;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.util.SaResult;
import com.example.authority.common.Result;
import com.example.authority.exception.EmailException;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import cn.hutool.core.io.IORuntimeException;

/**
 * @program: authority-2026.0.33
 * @ClassName:GlobalExceptionHandler
 * @description: 全局异常拦截
 * @author:dyy
 * @Version 3.0
 **/
@RestControllerAdvice
@Hidden
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(SaTokenException.class)
    public SaResult handlerSaTokenException(SaTokenException e) {

        if (e.getCode() >= 11041 && e.getCode() <= 11051) {
            SaHolder.getResponse().setStatus(HttpStatus.FORBIDDEN.value());
            return SaResult.error("暂无权限！");
        }

        // 更多 code 码判断 ...
        SaHolder.getResponse().setStatus(e.getCode());
        // 默认的提示
        return SaResult.error(e.getMessage());
    }

    @ExceptionHandler(IORuntimeException.class)
    public void handlerIORuntimeException(IORuntimeException e) {
        log.error("文件找不到");
    }

    @ExceptionHandler(EmailException.class)
    public Result handlerEmailException(EmailException e) {
        log.error(e.getMessage());
        return Result.error(e.getMessage());

    }

    @ExceptionHandler(RuntimeException.class)
    public Result handlerRuntimeException(RuntimeException e) {
        log.error(e.getMessage());
        e.printStackTrace();
        SaHolder.getResponse().setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(NullPointerException.class)
    public Result handleNullPointerException(NullPointerException e) {
        log.error(e.getMessage(), e);
        SaHolder.getResponse().setStatus(HttpStatus.BAD_REQUEST.value());

        // 检查是否为特定的酬金信息空值异常
        if (e.getMessage() != null && e.getMessage().contains("com.example.authority.entity.Feeinfo.getMoney()")) {
            return Result.error("存在数据为空的酬金信息，无法进行统计");
        }
        else if (e.getMessage() != null && e.getMessage().contains("com.example.authority.entity.Msworkload.getWorkload()")) {
            return Result.error("存在数据为空的管理服务绩点信息，无法进行统计");
        }
        else if (e.getMessage() != null && e.getMessage().contains("com.example.authority.entity.Kysummary.getSummary()")) {
            return Result.error("存在数据为空的科研工作量信息，无法进行统计");
        }
        else if (e.getMessage() != null && e.getMessage().contains("com.example.authority.entity.Jysummary.getSummary()")) {
            return Result.error("存在数据为空的教研工作量信息，无法进行统计");
        }
        else if (e.getMessage() != null && e.getMessage().contains("com.example.authority.entity.Jxsummary.getSummary()")) {
            return Result.error("存在数据为空的教学工作量信息，无法进行统计");
        }


        // 其他空指针异常使用默认处理
        return Result.error("操作失败: " + e.getMessage());
    }



}