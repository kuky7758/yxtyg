<template>
  <div class="page-container">
    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline size="small">
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="用户名/真实姓名" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="queryForm.role" placeholder="全部角色" clearable style="width: 150px">
            <el-option label="产品经理" value="PRODUCT_MANAGER" />
            <el-option label="开发管理员" value="DEVELOPER_ADMIN" />
            <el-option label="系统管理员" value="SYSTEM_ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
          <el-button v-if="hasRole('SYSTEM_ADMIN')" type="success" icon="el-icon-plus" @click="handleAdd">新增用户</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" style="margin-top: 16px">
      <el-table :data="tableData" border stripe v-loading="loading" size="small">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="roleText" label="角色" width="120" />
        <el-table-column prop="statusText" label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 1" type="success" size="mini">启用</el-tag>
            <el-tag v-else type="danger" size="mini">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template slot-scope="scope">
            <el-button v-if="hasRole('SYSTEM_ADMIN')" type="text" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              v-if="hasRole('SYSTEM_ADMIN')"
              type="text"
              size="small"
              :class="scope.row.status === 1 ? 'text-danger' : 'text-success'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button v-if="hasRole('SYSTEM_ADMIN')" type="text" size="small" @click="handleResetPwd(scope.row)">重置密码</el-button>
            <el-button v-if="hasRole('SYSTEM_ADMIN')" type="text" size="small" class="text-danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        style="margin-top: 16px; text-align: right"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50]"
        :page-size="pagination.size"
        layout="total, sizes, prev, pager, next"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px" :close-on-click-modal="false">
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" size="small">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="isEdit" placeholder="3-20位字母、数字或下划线" clearable />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password clearable />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" clearable />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="产品经理" value="PRODUCT_MANAGER" />
            <el-option label="开发管理员" value="DEVELOPER_ADMIN" />
            <el-option label="系统管理员" value="SYSTEM_ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitLoading" @click="handleSubmit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getUserList, saveUser, updateUser, deleteUser, resetPassword } from '@/api/auth'
import { hasRole } from '@/utils/permission'

export default {
  name: 'UserManage',
  data() {
    return {
      loading: false,
      tableData: [],
      queryForm: {
        keyword: '',
        role: ''
      },
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新增用户',
      isEdit: false,
      editId: null,
      submitLoading: false,
      form: {
        username: '',
        password: '',
        realName: '',
        role: '',
        status: 1
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { pattern: /^[a-zA-Z0-9_]{3,20}$/, message: '用户名只能是3-20位字母、数字或下划线', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        realName: [
          { required: true, message: '请输入真实姓名', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择角色', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.refreshList()
  },
  methods: {
    hasRole,
    // 刷新列表
    async refreshList() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.size,
          keyword: this.queryForm.keyword || undefined,
          role: this.queryForm.role || undefined
        }
        const res = await getUserList(params)
        if (res && res.code === 200) {
          this.tableData = res.data.records || []
          this.pagination.total = res.data.total || 0
        }
      } catch (error) {
        console.error('加载用户列表失败：', error)
      } finally {
        this.loading = false
      }
    },
    // 查询
    handleSearch() {
      this.pagination.page = 1
      this.refreshList()
    },
    // 重置查询
    handleReset() {
      this.queryForm = { keyword: '', role: '' }
      this.pagination.page = 1
      this.refreshList()
    },
    // 新增
    handleAdd() {
      this.isEdit = false
      this.editId = null
      this.dialogTitle = '新增用户'
      this.form = {
        username: '',
        password: '',
        realName: '',
        role: '',
        status: 1
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    // 编辑
    handleEdit(row) {
      this.isEdit = true
      this.editId = row.id
      this.dialogTitle = '编辑用户'
      this.form = {
        username: row.username,
        password: '',
        realName: row.realName,
        role: row.role,
        status: row.status
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    // 提交
    handleSubmit() {
      this.$refs.form.validate(async valid => {
        if (!valid) return
        this.submitLoading = true
        try {
          let res
          if (this.isEdit) {
            const { realName, role, status } = this.form
            res = await updateUser(this.editId, { realName, role, status })
          } else {
            res = await saveUser(this.form)
          }
          if (res && res.code === 200) {
            this.$message.success(this.isEdit ? '编辑成功' : '新增成功')
            this.dialogVisible = false
            this.refreshList()
          }
        } catch (error) {
          console.error('保存失败：', error)
        } finally {
          this.submitLoading = false
        }
      })
    },
    // 禁用/启用
    handleToggleStatus(row) {
      const action = row.status === 1 ? '禁用' : '启用'
      this.$confirm(`确定要${action}用户「${row.realName}」吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await updateUser(row.id, {
            realName: row.realName,
            role: row.role,
            status: row.status === 1 ? 0 : 1
          })
          if (res && res.code === 200) {
            this.$message.success(`${action}成功`)
            this.refreshList()
          }
        } catch (error) {
          console.error(`${action}失败：`, error)
        }
      }).catch(() => {})
    },
    // 重置密码
    handleResetPwd(row) {
      this.$confirm(`确定要重置用户「${row.realName}」的密码为 123456 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await resetPassword(row.id)
          if (res && res.code === 200) {
            this.$message.success('密码已重置为 123456')
          }
        } catch (error) {
          console.error('重置密码失败：', error)
        }
      }).catch(() => {})
    },
    // 删除
    handleDelete(row) {
      this.$confirm(`确定要删除用户「${row.realName}」吗？此操作不可恢复。`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      }).then(async () => {
        try {
          const res = await deleteUser(row.id)
          if (res && res.code === 200) {
            this.$message.success('删除成功')
            this.refreshList()
          }
        } catch (error) {
          console.error('删除失败：', error)
        }
      }).catch(() => {})
    },
    // 分页大小变化
    handleSizeChange(val) {
      this.pagination.size = val
      this.pagination.page = 1
      this.refreshList()
    },
    // 页码变化
    handlePageChange(val) {
      this.pagination.page = val
      this.refreshList()
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.search-card {
  margin-bottom: 0;
}
.text-danger {
  color: #f56c6c;
}
.text-success {
  color: #67c23a;
}
</style>
