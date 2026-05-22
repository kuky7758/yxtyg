package com.jscm.yxtyg.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jscm.yxtyg.common.Result;
import com.jscm.yxtyg.dto.WorkloadRequirementDTO;
import com.jscm.yxtyg.dto.WorkloadSubmitDTO;
import com.jscm.yxtyg.entity.WorkloadRequirement;
import com.jscm.yxtyg.service.WorkloadRequirementService;
import com.jscm.yxtyg.vo.UserInfoVO;
import com.jscm.yxtyg.vo.WorkloadRequirementVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 工作量核定需求控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/workload/requirement")
public class WorkloadRequirementController {

    @Autowired
    private WorkloadRequirementService workloadRequirementService;

    /**
     * 新增需求
     */
    @PostMapping
    public Result<Long> add(@Valid @RequestBody WorkloadRequirementDTO dto) {
        log.info("收到新增需求请求：{}");
        Long id = workloadRequirementService.add(dto);
        return Result.success("保存成功", id);
    }

    /**
     * 查询需求列表
     */
    @GetMapping("/list")
    public Result<List<WorkloadRequirementVO>> list() {
        log.info("收到查询需求列表请求");
        List<WorkloadRequirementVO> voList = workloadRequirementService.queryList();
        return Result.success(voList);
    }

    /**
     * 查询产品经理待办列表（status=0）
     */
    @GetMapping("/todo")
    public Result<List<WorkloadRequirementVO>> todo(@RequestParam String productManager) {
        log.info("收到查询待办列表请求，产品经理：{}", productManager);
        List<WorkloadRequirementVO> voList = workloadRequirementService.queryTodoList(productManager);
        return Result.success(voList);
    }

    /**
     * 提交最终工作量
     */
    @PutMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id, @Valid @RequestBody WorkloadSubmitDTO dto, HttpServletRequest request) {
        log.info("收到提交最终工作量请求，id={}，finalWorkload={}", id, dto.getFinalWorkload());
        UserInfoVO currentUser = (UserInfoVO) request.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.error(401, "未登录");
        }
        workloadRequirementService.submitFinalWorkload(id, dto.getFinalWorkload(), currentUser.getRealName());
        return Result.success("提交成功", null);
    }

    /**
     * 获取所有产品经理名称（去重）
     */
    @GetMapping("/product-managers")
    public Result<List<String>> productManagers() {
        log.info("收到获取产品经理列表请求");
        List<Object> objList = workloadRequirementService.listObjs(
                new QueryWrapper<WorkloadRequirement>()
                        .select("distinct product_manager")
                        .eq("deleted", 0)
        );
        List<String> nameList = objList.stream()
                .map(Object::toString)
                .filter(name -> name != null && !name.isEmpty())
                .collect(Collectors.toList());
        return Result.success(nameList);
    }
}
