# US-06 Design Spec：产品经理填写最终工作量

## 背景

US-03 已完成角色权限控制，产品经理登录后可在侧边栏看到"工作量核定 → 我的待办"。当前后端已有需求实体和待办查询接口，但缺少"提交最终工作量"的更新能力；前端页面已有列表展示，但"填写工作量"按钮为占位逻辑。

## 目标

产品经理在"我的待办"页面查看本人负责的待填写需求，填写最终核定工作量后提交，系统自动计算核减工作量并更新需求状态为"已填写"。

## 技术方案

### 1. 后端

**新增接口**：`PUT /api/workload/requirement/{id}/submit`

请求体：`{ "finalWorkload": 5.5 }`

业务逻辑：
1. 根据 `id` 查询需求，校验存在且 `deleted = 0`
2. 校验当前状态为 `0`（待填写），若已填写/已核定则拒绝重复提交
3. 校验 `finalWorkload >= 0`
4. 自动计算 `reducedWorkload = estimatedWorkload - finalWorkload`
5. 更新字段：`finalWorkload`, `reducedWorkload`, `status = 1`, `updateTime = now`
6. 返回成功

### 2. 前端

**WorkloadTodo.vue 改造**：
1. 在表格下方增加 `el-dialog` 弹窗，用于填写最终工作量
2. 弹窗内展示需求基本信息（需求名称、归属系统、初核工作量、初核金额）——只读
3. 输入框：`finalWorkload`，必填，数值类型，最小值 0
4. 提交按钮调用新增 API，成功后关闭弹窗、刷新列表、提示成功
5. 列表中待填写需求显示"填写工作量"按钮；已填写/已核定需求不显示（后端 `todo` 接口只返回 `status=0`，天然过滤）

## 数据模型

沿用现有 `requirement` 表：

| 字段 | 说明 |
|------|------|
| `estimated_workload` | 初核工作量（人天） |
| `estimated_amount` | 初核金额（元） |
| `final_workload` | 最终核定工作量（人天） |
| `reduced_workload` | 核减工作量（人天）= 初核 - 最终 |
| `status` | 0-待填写，1-已填写，2-已核定 |

## 验收标准

1. 产品经理登录后，"我的待办"列表只显示 `status=0` 且 `product_manager=本人` 的需求
2. 点击"填写工作量"弹窗，可输入最终工作量
3. 提交后，`status` 变为 `1`，`reduced_workload` 自动计算并入库
4. 提交成功的需求不再出现在待办列表
5. 对非待填写状态的需求重复提交，后端返回错误提示
