# US-06 Plan Spec：产品经理填写最终工作量

## Step 1：后端提交接口

**文件**：`WorkloadRequirementController.java`

新增 `PUT /api/workload/requirement/{id}/submit` 方法，接收 `finalWorkload`，调用 Service 处理。

**文件**：`WorkloadRequirementService.java` / `WorkloadRequirementServiceImpl.java`

新增 `submitFinalWorkload(Long id, BigDecimal finalWorkload)` 方法，实现业务逻辑：
- 查询并校验需求存在、状态为待填写
- 校验 `finalWorkload >= 0`
- 计算 `reducedWorkload = estimatedWorkload - finalWorkload`
- 更新 `finalWorkload`, `reducedWorkload`, `status = 1`

## Step 2：前端 API 封装

**文件**：`yxtyg-web/src/api/workload.js`

新增 `submitFinalWorkload(id, finalWorkload)` 方法：
```js
export function submitFinalWorkload(id, data) {
  return request({
    url: `/workload/requirement/${id}/submit`,
    method: 'put',
    data
  })
}
```

## Step 3：前端我的待办页面改造

**文件**：`yxtyg-web/src/views/workload/WorkloadTodo.vue`

修改内容：
1. `import { submitFinalWorkload } from '@/api/workload'`
2. `data()` 中增加 `dialogVisible: false`, `currentRow: null`, `submitForm: { finalWorkload: '' }`, `submitLoading: false`, `rules`
3. 模板中增加 `el-dialog`：
   - 标题：填写最终工作量
   - 只读信息：需求名称、归属系统、初核工作量、初核金额
   - 输入项：最终工作量（`el-input-number`，最小值 0，精度 1 位小数）
   - 底部：取消 + 提交按钮
4. `handleFill(row)` 方法：打开弹窗，回填当前行数据
5. `handleSubmit()` 方法：校验 → 调用 API → 成功则关闭弹窗、刷新列表、提示成功

## Step 4：后端编译验证

```bash
cd yxtyg-admin
mvn clean compile -DskipTests
```
确认编译通过。

## Step 5：联调测试

测试步骤：
1. 用 admin（系统管理员）或开发管理员账号调用 `POST /workload/requirement` 新增一条需求，`productManager` 设为 `张三`，`status` 默认为 `0`
2. 用 `zhangsan` 账号登录，进入"我的待办"
3. 确认列表显示该需求
4. 点击"填写工作量"，输入最终工作量（例如 `3.5`）
5. 提交，提示成功
6. 列表自动刷新，该需求消失（因为 status 已变为 1）
7. 后端数据库验证：`final_workload=3.5`，`reduced_workload=初核-3.5`，`status=1`

## Step 6：边界测试

- 重复提交同一条需求：后端应提示"需求状态不为待填写"
- 输入负数最终工作量：前端表单校验 + 后端校验
- 非本人负责的需求：待办接口天然按 `productManager` 过滤
