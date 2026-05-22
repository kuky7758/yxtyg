# US-03 Plan Spec：角色权限控制

## Step 1：前端权限工具函数

**文件**：`yxtyg-web/src/utils/permission.js`（新建）

实现：
- `getCurrentUser()` — 从 `localStorage.getItem('yxtyg_user')` 解析 JSON
- `hasRole(role)` — `getCurrentUser().role === role`
- `hasAnyRole(roles)` — `roles.includes(getCurrentUser().role)`
- 增加边界处理：localStorage 无数据时返回 `false`

## Step 2：路由增加角色元数据 + 守卫拦截

**文件**：`yxtyg-web/src/router/index.js`

修改：
1. 为以下路由增加 `meta.roles`：
   - `/model-config` → `['SYSTEM_ADMIN']`
   - `/agent-config` → `['SYSTEM_ADMIN']`
   - `/user-manage` → `['SYSTEM_ADMIN']`
   - `/workload/requirement` → `['DEVELOPER_ADMIN', 'SYSTEM_ADMIN']`
   - `/workload/todo` → `['PRODUCT_MANAGER', 'SYSTEM_ADMIN']`
2. `router.beforeEach` 中，在现有 token 校验之后，增加：
   - 若 `to.meta.roles` 存在，调用 `hasAnyRole(to.meta.roles)`
   - 无权限则 `next('/dashboard')` + `Vue.prototype.$message.warning('暂无权限访问该页面')`

## Step 3：App.vue 菜单动态渲染

**文件**：`yxtyg-web/src/App.vue`

修改：
1. `import { hasAnyRole } from '@/utils/permission'`
2. `computed` 中增加 `userRole()` 读取当前用户角色
3. 为每个菜单项/子菜单增加 `v-if`：
   - 数据看板、数据管理下的所有项：无限制（或 `hasAnyRole(['PRODUCT_MANAGER','DEVELOPER_ADMIN','SYSTEM_ADMIN'])`）
   - 大模型设置、智能体参数：`hasAnyRole(['SYSTEM_ADMIN'])`
   - 用户管理：`hasAnyRole(['SYSTEM_ADMIN'])`
   - 新增"工作量核定"子菜单（`index="workload"`）：
     - 需求管理：`hasAnyRole(['DEVELOPER_ADMIN','SYSTEM_ADMIN'])`
     - 我的待办：`hasAnyRole(['PRODUCT_MANAGER','SYSTEM_ADMIN'])`
     - 整个子菜单本身也需要控制：只要有一个子菜单可见，子菜单就可见

## Step 4：UserManage.vue 按钮权限

**文件**：`yxtyg-web/src/views/UserManage.vue`

修改：
1. `import { hasRole } from '@/utils/permission'`
2. "新增用户"按钮增加 `v-if="hasRole('SYSTEM_ADMIN')"`
3. 操作列各按钮增加 `v-if="hasRole('SYSTEM_ADMIN')"`（当前只有 SYSTEM_ADMIN 能进该页面，作为防御性编程）

## Step 5：编译验证

**后端**：无需改动，确认运行正常即可。

**前端**：
```bash
cd yxtyg-web
npm run serve
```
确认编译无报错。

## Step 6：联调测试

用三个测试账号分别验证：

| 账号 | 角色 | 预期可见菜单 | 预期不可见菜单 |
|------|------|-------------|--------------|
| zhangsan | PRODUCT_MANAGER | 月度看板、需求提单、评审统计、转培上报、体验官管理、工作量-我的待办 | 大模型设置、智能体参数、用户管理、工作量-需求管理 |
| lisi | DEVELOPER_ADMIN | 月度看板、需求提单、评审统计、转培上报、体验官管理、工作量-需求管理 | 大模型设置、智能体参数、用户管理、工作量-我的待办 |
| admin | SYSTEM_ADMIN | 全部 | 无 |

额外测试：
- 产品经理直接访问 `/user-manage`，应被拦截到 `/dashboard`
