package com.jscm.yxtyg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jscm.yxtyg.dto.WorkloadRequirementDTO;
import com.jscm.yxtyg.entity.WorkloadRequirement;
import com.jscm.yxtyg.mapper.WorkloadRequirementMapper;
import com.jscm.yxtyg.service.WorkloadRequirementService;
import com.jscm.yxtyg.vo.WorkloadRequirementVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作量核定需求服务实现类
 */
@Slf4j
@Service
public class WorkloadRequirementServiceImpl extends ServiceImpl<WorkloadRequirementMapper, WorkloadRequirement> implements WorkloadRequirementService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(WorkloadRequirementDTO dto) {
        log.info("新增需求，名称：{}，产品经理：{}", dto.getRequirementName(), dto.getProductManager());

        WorkloadRequirement entity = new WorkloadRequirement();
        BeanUtils.copyProperties(dto, entity);
        entity.setStatus(0);

        this.save(entity);
        log.info("新增需求成功，ID：{}", entity.getId());
        return entity.getId();
    }

    @Override
    public List<WorkloadRequirementVO> queryList() {
        log.debug("查询需求列表");

        LambdaQueryWrapper<WorkloadRequirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(WorkloadRequirement::getCreateTime);

        List<WorkloadRequirement> entityList = this.list(wrapper);
        List<WorkloadRequirementVO> voList = new ArrayList<>();

        for (WorkloadRequirement entity : entityList) {
            voList.add(entityToVO(entity));
        }

        log.info("查询需求列表完成，共{}条记录", voList.size());
        return voList;
    }

    @Override
    public List<WorkloadRequirementVO> queryTodoList(String productManager) {
        log.info("查询产品经理[{}]的待办列表", productManager);

        LambdaQueryWrapper<WorkloadRequirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkloadRequirement::getStatus, 0)
                .eq(WorkloadRequirement::getProductManager, productManager)
                .orderByDesc(WorkloadRequirement::getCreateTime);

        List<WorkloadRequirement> entityList = this.list(wrapper);
        List<WorkloadRequirementVO> voList = new ArrayList<>();

        for (WorkloadRequirement entity : entityList) {
            voList.add(entityToVO(entity));
        }

        log.info("查询产品经理[{}]待办列表完成，共{}条记录", productManager, voList.size());
        return voList;
    }

    /**
     * Entity 转 VO（复用）
     */
    private WorkloadRequirementVO entityToVO(WorkloadRequirement entity) {
        WorkloadRequirementVO vo = new WorkloadRequirementVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setStatusText(convertStatusToText(entity.getStatus()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFinalWorkload(Long id, java.math.BigDecimal finalWorkload, String currentUserName) {
        log.info("提交最终工作量，id={}，finalWorkload={}，操作人={}", id, finalWorkload, currentUserName);

        WorkloadRequirement entity = this.getById(id);
        if (entity == null) {
            throw new RuntimeException("需求不存在");
        }
        if (!entity.getProductManager().equals(currentUserName)) {
            throw new RuntimeException("无权操作该需求");
        }
        if (entity.getStatus() != 0) {
            throw new RuntimeException("需求状态不为待填写");
        }
        if (finalWorkload == null || finalWorkload.compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new RuntimeException("最终工作量不能为负数");
        }

        entity.setFinalWorkload(finalWorkload);
        entity.setReducedWorkload(entity.getEstimatedWorkload().subtract(finalWorkload));
        entity.setStatus(1);

        this.updateById(entity);
        log.info("提交最终工作量成功，id={}", id);
    }

    /**
     * 状态码转中文描述
     */
    private String convertStatusToText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待填写";
            case 1:
                return "已填写";
            case 2:
                return "已核定";
            default:
                return "未知";
        }
    }
}
