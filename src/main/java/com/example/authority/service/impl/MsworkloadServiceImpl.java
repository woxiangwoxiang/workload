package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.example.authority.entity.Feeinfo;
import com.example.authority.entity.Msworkload;
import com.example.authority.mapper.MsworkloadMapper;
import com.example.authority.service.MsworkloadService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:MsworkloadServiceImpl
 * @description: 管理服务绩点 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
        public class MsworkloadServiceImpl extends ServiceImpl<MsworkloadMapper, Msworkload>implements MsworkloadService {
        @Override
        public void recalculateAllMsworkload () {
                // 获取所有教研工作量记录
                List<Msworkload> msworkloadList = this.list();

                for (Msworkload msworkload : msworkloadList) {
                        // 重新计算各项绩点
                        recalculateFeeinfo(msworkload);
                }
        }
        public void recalculateFeeinfo(Msworkload msworkload) {
                msworkload.setPoint1(ObjectUtil.isNotEmpty(msworkload.getPoint1()) ? msworkload.getPoint1() : 0);
                msworkload.setPoint2(ObjectUtil.isNotEmpty(msworkload.getPoint2()) ? msworkload.getPoint2() : 0);
                msworkload.setPoint3(ObjectUtil.isNotEmpty(msworkload.getPoint3()) ? msworkload.getPoint3() : 0);
                msworkload.setPoint4(ObjectUtil.isNotEmpty(msworkload.getPoint4()) ? msworkload.getPoint4() : 0);
                msworkload.setPoint5(ObjectUtil.isNotEmpty(msworkload.getPoint5()) ? msworkload.getPoint5() : 0);
                msworkload.setPoint6(ObjectUtil.isNotEmpty(msworkload.getPoint6()) ? msworkload.getPoint6() : 0);
                msworkload.setPoint7(ObjectUtil.isNotEmpty(msworkload.getPoint7()) ? msworkload.getPoint7() : 0);
                msworkload.setPoint8(ObjectUtil.isNotEmpty(msworkload.getPoint8()) ? msworkload.getPoint8() : 0);
                msworkload.setWorkload(ObjectUtil.isNotEmpty(msworkload.getWorkload()) ? msworkload.getWorkload() : 0);
                msworkload.setWorkload(msworkload.getPoint2()+msworkload.getPoint3()+msworkload.getPoint4()+msworkload.getPoint5()+msworkload.getPoint6()+msworkload.getPoint7()+msworkload.getPoint8());
                this.updateById(msworkload);
        }
        }
