package com.example.authority.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.example.authority.entity.Feeinfo;
import com.example.authority.entity.Teacherinfo;
import com.example.authority.mapper.FeeinfoMapper;
import com.example.authority.service.FeeinfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @program: authority-2026.0.3
 * @ClassName:FeeinfoServiceImpl
 * @description: 酬金信息 service实现类
 * @author:dyy
 * @Version 3.0
 **/
@Service
        public class FeeinfoServiceImpl extends ServiceImpl<FeeinfoMapper, Feeinfo>implements FeeinfoService {

        @Override
        public void recalculateAllFeeinfo() {
                // 获取所有教研工作量记录
                List<Feeinfo> feeinfoList = this.list();

                for (Feeinfo feeinfo : feeinfoList) {
                        // 重新计算各项绩点
                        recalculateFeeinfo(feeinfo);
                }
        }
        public void recalculateFeeinfo(Feeinfo feeinfo) {
                //计算每一列酬金的和到年度合计酬金
                //如果有数据未填写，则设置该列为0
                feeinfo.setQuality1(ObjectUtil.isNotEmpty(feeinfo.getQuality1()) ? feeinfo.getQuality1() : 0);
                feeinfo.setQuality2(ObjectUtil.isNotEmpty(feeinfo.getQuality2()) ? feeinfo.getQuality2() : 0);
                feeinfo.setInterviewfee(ObjectUtil.isNotEmpty(feeinfo.getInterviewfee()) ? feeinfo.getInterviewfee() : 0);
                feeinfo.setSupervisionfee(ObjectUtil.isNotEmpty(feeinfo.getSupervisionfee()) ? feeinfo.getSupervisionfee() : 0);
                feeinfo.setPartyfee(ObjectUtil.isNotEmpty(feeinfo.getPartyfee()) ? feeinfo.getPartyfee() : 0);
                feeinfo.setTeacherfee(ObjectUtil.isNotEmpty(feeinfo.getTeacherfee()) ? feeinfo.getTeacherfee() : 0);
                feeinfo.setOtherfee1(ObjectUtil.isNotEmpty(feeinfo.getOtherfee1()) ? feeinfo.getOtherfee1() : 0);
                feeinfo.setOtherfee2(ObjectUtil.isNotEmpty(feeinfo.getOtherfee2()) ? feeinfo.getOtherfee2() : 0);
                feeinfo.setOtherfee3(ObjectUtil.isNotEmpty(feeinfo.getOtherfee3()) ? feeinfo.getOtherfee3() : 0);
                feeinfo.setMoney(feeinfo.getQuality1() + feeinfo.getQuality2() + feeinfo.getInterviewfee() + feeinfo.getSupervisionfee() + feeinfo.getPartyfee() + feeinfo.getTeacherfee() + feeinfo.getOtherfee1() + feeinfo.getOtherfee2() + feeinfo.getOtherfee3());
                this.updateById(feeinfo);
        }
        }
