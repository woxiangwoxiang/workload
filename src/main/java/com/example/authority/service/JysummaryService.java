package com.example.authority.service;

import com.example.authority.entity.Jysummary;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * @program: authority-2026.0.3
 * @ClassName: JysummaryService
 * @description: 教研工作量汇总 service
 * @author:dyy
 * @Version 3.0
 **/

public interface JysummaryService extends IService<Jysummary> {
        /**
         * 重新计算所有科研工作量汇总记录
         */
        void recalculateAllJysummary();
        }
