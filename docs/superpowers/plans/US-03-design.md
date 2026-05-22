# US-03 Design Spec：角色权限控制

## 背景

US-01 已实现用户登录，US-02 已实现用户管理 CRUD。当前系统所有登录用户都能看到完整菜单和访问所有页面，需要进行基于角色的权限控制。

## 角色定义

沿用 `sys_user` 表的 `role` 字段：

| 角色编码 | 角色名称 |
|---------|---------|
| `PRODUCT_MANAGER` | 产品经理 |
| `DEVELOPER_ADMIN` | 开发管理员 |
| `SYSTEM_ADMIN` | 系统管理员 |

## 权限矩阵

| 菜单/页面 | 产品经理 | 开发管理员 | 系统管理员 |
|-----------|---------|-----------|-----------|
| 月度看板 | ✓ | ✓ | ✓ |
| 需求提单 | ✓ | ✓ | ✓ |
| 评审统计 | ✓ | ✓ | ✓ |
| 转培上报 | ✓ | ✓ | ✓ |
| 体验官管理 | ✓ | ✓ | ✓ |
| 大模型设置 | ✗ | ✗ | ✓ |
| 智能体参数 | ✗ | ✗ | ✓ |
| 用户管理 | ✗ | ✗ | ✓ |
| 工作量-需求管理 | ✗ | ✓ | ✓ |
| 工作量-我的待办 | ✓ | ✗ | ✓ |

## 技术方案

### 1. 后端（已具备，无需改动）

- `AuthInterceptor` 从 Token 解析 `UserInfoVO`（含 `role`）存入 request attribute
- `GET /api/auth/info` 已可返回当前用户信息
- Token + Redis 认证机制已支持

### 2. 前端

**a. 权限工具函数**（`src/utils/permission.js`）
- `getCurrentUser()`：从 `localStorage` 读取 `{ realName, role }`
- `hasRole(role)`：精确匹配当前用户角色
- `hasAnyRole(roles[])`：当前用户角色是否在允许列表中

**b. 路由权限控制**（`src/router/index.js`）
- 为受控路由增加 `meta.roles: ['SYSTEM_ADMIN']` 等配置
- `router.beforeEach` 中：若目标路由有 `meta.roles`，调用 `hasAnyRole` 校验，无权限则重定向到 `/dashboard` 并提示

**c. 菜单权限控制**（`src/App.vue`）
- 引入 `hasAnyRole`
- 用 `v-if` 控制每个 `<el-menu-item>` 和 `<el-submenu>` 的显示
- 新增"工作量核定"菜单组，包含"需求管理"和"我的待办"
- 大模型设置、智能体参数、用户管理 仅 `SYSTEM_ADMIN` 可见
- 工作量-需求管理 仅 `DEVELOPER_ADMIN`、`SYSTEM_ADMIN` 可见
- 工作量-我的待办 仅 `PRODUCT_MANAGER`、`SYSTEM_ADMIN` 可见

**d. 按钮权限控制**（示例：UserManage.vue）
- "新增用户"按钮：`v-if="hasRole('SYSTEM_ADMIN')"`
- 操作列按钮同理控制

## 验收标准

1. 产品经理登录后，侧边栏不显示"大模型设置"、"智能体参数"、"用户管理"、"工作量-需求管理"
2. 开发管理员登录后，侧边栏不显示"大模型设置"、"智能体参数"、"用户管理"、"工作量-我的待办"
3. 系统管理员登录后，显示所有菜单
4. 直接输入无权限页面的 URL，路由守卫拦截并跳转到看板页
5. 用户管理页面的"新增"、"编辑"、"删除"等按钮仅系统管理员可见（系统管理员才能进该页面，二次防护）
