<template>
  <div class="page-container">
    <!-- 用户信息栏 -->
    <el-card class="header-card">
      <div class="user-bar">
        <span class="label">当前用户：</span>
        <el-tag type="success" size="small">{{ currentUser.realName }}</el-tag>
        <el-tag type="info" size="small" style="margin-left: 8px">{{ roleText }}</el-tag>
        <el-button type="text" size="small" style="margin-left: 16px" @click="handleLogout">退出登录</el-button>
      </div>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-number">{{ tableData.length }}</div>
          <div class="stat-label">待填写需求</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待办列表 -->
    <el-card class="table-card" style="margin-top: 20px">
      <div slot="header">
        <span>我的待办</span>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" size="small">
        <el-table-column prop="requirementName" label="需求名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="systemName" label="归属系统" width="120" />
        <el-table-column prop="estimatedWorkload" label="初核工作量" width="110" align="right">
          <template slot-scope="scope">
            {{ scope.row.estimatedWorkload }} 人天
          </template>
        </el-table-column>
        <el-table-column prop="estimatedAmount" label="初核金额" width="110" align="right">
          <template slot-scope="scope">
            {{ scope.row.estimatedAmount }} 元
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="110" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleFill(scope.row)">填写工作量</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && tableData.length === 0" description="暂无待填写需求" />
    </el-card>

    <!-- 填写工作量弹窗 -->
    <el-dialog title="填写最终工作量" :visible.sync="dialogVisible" width="500px" :close-on-click-modal="false">
      <el-form ref="submitForm" :model="submitForm" :rules="rules" label-width="120px" size="small">
        <el-form-item label="需求名称">
          <el-input :value="currentRow ? currentRow.requirementName : ''" disabled />
        </el-form-item>
        <el-form-item label="归属系统">
          <el-input :value="currentRow ? currentRow.systemName : ''" disabled />
        </el-form-item>
        <el-form-item label="初核工作量">
          <el-input :value="currentRow ? currentRow.estimatedWorkload + ' 人天' : ''" disabled />
        </el-form-item>
        <el-form-item label="初核金额">
          <el-input :value="currentRow ? currentRow.estimatedAmount + ' 元' : ''" disabled />
        </el-form-item>
        <el-form-item label="最终工作量" prop="finalWorkload">
          <el-input-number v-model="submitForm.finalWorkload" :min="0" :precision="1" style="width: 200px" />
          <span style="margin-left: 8px; color: #909399">人天</span>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" size="small" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getTodoList, submitFinalWorkload } from '@/api/workload'
import { getUserInfo, logout } from '@/api/auth'

const TOKEN_KEY = 'yxtyg_token'
const USER_KEY = 'yxtyg_user'

export default {
  name: 'WorkloadTodo',
  data() {
    return {
      loading: false,
      currentUser: {
        realName: '',
        role: ''
      },
      tableData: [],
      dialogVisible: false,
      submitLoading: false,
      currentRow: null,
      submitForm: {
        finalWorkload: undefined
      },
      rules: {
        finalWorkload: [
          { required: true, message: '请输入最终工作量', trigger: 'blur' },
          { type: 'number', min: 0, message: '最终工作量不能为负数', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    roleText() {
      const map = {
        'PRODUCT_MANAGER': '产品经理',
        'DEVELOPER_ADMIN': '开发管理员',
        'SYSTEM_ADMIN': '系统管理员'
      }
      return map[this.currentUser.role] || this.currentUser.role
    }
  },
  created() {
    this.loadUserInfo()
  },
  methods: {
    // 加载当前用户信息
    async loadUserInfo() {
      try {
        const res = await getUserInfo()
        if (res && res.code === 200) {
          this.currentUser = {
            realName: res.data.realName,
            role: res.data.role
          }
          // 更新本地缓存
          localStorage.setItem(USER_KEY, JSON.stringify(this.currentUser))
          this.refreshList()
        }
      } catch (error) {
        console.error('加载用户信息失败：', error)
      }
    },
    // 刷新待办列表
    async refreshList() {
      if (!this.currentUser.realName) return
      this.loading = true
      try {
        const res = await getTodoList(this.currentUser.realName)
        if (res && res.code === 200) {
          this.tableData = res.data || []
        }
      } catch (error) {
        console.error('加载待办列表失败：', error)
      } finally {
        this.loading = false
      }
    },
    // 填写工作量
    handleFill(row) {
      this.currentRow = row
      this.submitForm = { finalWorkload: undefined }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.submitForm && this.$refs.submitForm.clearValidate()
      })
    },
    // 提交最终工作量
    handleSubmit() {
      this.$refs.submitForm.validate(async valid => {
        if (!valid) return
        this.submitLoading = true
        try {
          const res = await submitFinalWorkload(this.currentRow.id, {
            finalWorkload: this.submitForm.finalWorkload
          })
          if (res && res.code === 200) {
            this.$message.success('提交成功')
            this.dialogVisible = false
            this.refreshList()
          } else {
            this.$message.error(res.message || '提交失败')
          }
        } catch (error) {
          console.error('提交失败：', error)
          this.$message.error(error.response?.data?.message || '提交失败')
        } finally {
          this.submitLoading = false
        }
      })
    },
    // 退出登录
    async handleLogout() {
      try {
        await logout()
      } catch (e) {
        // 忽略接口错误
      }
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      this.$message.success('已退出登录')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.header-card {
  margin-bottom: 0;
}
.user-bar {
  display: flex;
  align-items: center;
}
.user-bar .label {
  margin-right: 10px;
  font-size: 14px;
  color: #606266;
}
.stat-card {
  text-align: center;
}
.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  line-height: 1.2;
}
.stat-label {
  margin-top: 8px;
  font-size: 14px;
  color: #909399;
}
</style>
