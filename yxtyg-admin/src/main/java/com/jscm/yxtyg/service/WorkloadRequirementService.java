package com.jscm.yxtyg.service;

import com.jscm.yxtyg.dto.WorkloadRequirementDTO;
import com.jscm.yxtyg.entity.WorkloadRequirement;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jscm.yxtyg.vo.WorkloadRequirementVO;

import java.util.List;

/**
 * 工作量核定需求服务接口
 */
public interface WorkloadRequirementService extends IService<WorkloadRequirement> {

    /**
     * 新增需求
     * @param dto 需求信息
     * @return 需求ID
     */
    Long add(WorkloadRequirementDTO dto);

    /**
     * 查询所有未删除的需求列表
     * @return VO列表
     */
    List<WorkloadRequirementVO> queryList();

    /**
     * 查询指定产品经理的待办列表（status=0）
     * @param productManager 产品经理姓名
     * @return VO列表
     */
    List<WorkloadRequirementVO> queryTodoList(String productManager);

    /**
     * 提交最终工作量
     * @param id 需求ID
     * @param finalWorkload 最终核定工作量
     * @param currentUserName 当前操作人姓名
     */
    void submitFinalWorkload(Long id, java.math.BigDecimal finalWorkload, String currentUserName);
}
