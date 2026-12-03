package com.example.authority.service;

import com.example.authority.entity.Msworkload;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * @program: authority-2026.0.3
 * @ClassName: MsworkloadService
 * @description: 管理服务绩点 service
 * @author:dyy
 * @Version 3.0
 **/

public interface MsworkloadService extends IService<Msworkload> {
        /**
         * 重新计算所有工作量汇总记录
         */
        void recalculateAllMsworkload ();
        }
