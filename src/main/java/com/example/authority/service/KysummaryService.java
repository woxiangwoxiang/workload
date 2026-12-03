package com.example.authority.service;

import com.example.authority.entity.Kysummary;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * @program: authority-2026.0.3
 * @ClassName: KysummaryService
 * @description: 科研工作量汇总 service
 * @author:dyy
 * @Version 3.0
 **/

public interface KysummaryService extends IService<Kysummary> {
        /**
         * 重新计算所有科研工作量汇总记录
         */
        void recalculateAllKysummary();

        }
