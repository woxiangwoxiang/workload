package com.example.authority.service;

import com.example.authority.entity.Feeinfo;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * @program: authority-2026.0.3
 * @ClassName: FeeinfoService
 * @description: 酬金信息 service
 * @author:dyy
 * @Version 3.0
 **/

public interface FeeinfoService extends IService<Feeinfo> {
        /**
         * 重新计算所有工作量汇总记录
         */
        void recalculateAllFeeinfo ();
        }
