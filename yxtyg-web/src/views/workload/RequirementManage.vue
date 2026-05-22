<template>
  <div class="page-container">
    <!-- 录入表单 -->
    <el-card class="form-card">
      <div slot="header">
        <span>需求录入</span>
      </div>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px" size="small">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="需求名称" prop="requirementName">
              <el-input v-model="form.requirementName" placeholder="请输入需求名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品经理" prop="productManager">
              <el-input v-model="form.productManager" placeholder="请输入产品经理姓名" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="归属系统" prop="systemName">
              <el-input v-model="form.systemName" placeholder="请输入归属系统" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="初核工作量" prop="estimatedWorkload">
              <el-input-number
                v-model="form.estimatedWorkload"
                :min="0.01"
                :precision="2"
                style="width: 100%"
                placeholder="单位：人天"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="初核金额" prop="estimatedAmount">
              <el-input-number
                v-model="form.estimatedAmount"
                :min="0"
                :precision="2"
                style="width: 100%"
                placeholder="单位：元"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="需求描述" prop="requirementDesc">
          <el-input
            v-model="form.requirementDesc"
            type="textarea"
            :rows="3"
            placeholder="请输入需求描述"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-check" @click="handleSave">保存</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 需求列表 -->
    <el-card class="table-card">
      <div slot="header">
        <span>需求列表</span>
      </div>
      <el-table :data="tableData" border stripe v-loading="loading" size="small">
        <el-table-column prop="requirementName" label="需求名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="productManager" label="产品经理" width="100" />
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
        <el-table-column prop="statusText" label="状态" width="90" align="center">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.statusText === '待填写'" type="warning" size="mini">{{ scope.row.statusText }}</el-tag>
            <el-tag v-else-if="scope.row.statusText === '已填写'" type="success" size="mini">{{ scope.row.statusText }}</el-tag>
            <el-tag v-else type="info" size="mini">{{ scope.row.statusText }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { addRequirement, getRequirementList } from '@/api/workload'

export default {
  name: 'RequirementManage',
  data() {
    return {
      loading: false,
      tableData: [],
      form: {
        requirementName: '',
        requirementDesc: '',
        productManager: '',
        systemName: '',
        estimatedWorkload: undefined,
        estimatedAmount: undefined
      },
      rules: {
        requirementName: [
          { required: true, message: '请输入需求名称', trigger: 'blur' },
          { max: 200, message: '长度不超过200个字符', trigger: 'blur' }
        ],
        requirementDesc: [
          { required: true, message: '请输入需求描述', trigger: 'blur' },
          { max: 2000, message: '长度不超过2000个字符', trigger: 'blur' }
        ],
        productManager: [
          { required: true, message: '请输入产品经理', trigger: 'blur' },
          { max: 50, message: '长度不超过50个字符', trigger: 'blur' }
        ],
        systemName: [
          { required: true, message: '请输入归属系统', trigger: 'blur' },
          { max: 100, message: '长度不超过100个字符', trigger: 'blur' }
        ],
        estimatedWorkload: [
          { required: true, message: '请输入初核工作量', trigger: 'change' },
          { type: 'number', min: 0.01, message: '必须大于0', trigger: 'change' }
        ],
        estimatedAmount: [
          { required: true, message: '请输入初核金额', trigger: 'change' },
          { type: 'number', min: 0, message: '不能为负数', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.refreshList()
  },
  methods: {
    // 保存需求
    handleSave() {
      this.$refs.form.validate(async valid => {
        if (!valid) return

        try {
          const res = await addRequirement(this.form)
          if (res && res.code === 200) {
            this.$message.success('保存成功')
            this.handleReset()
            this.refreshList()
          }
        } catch (error) {
          console.error('保存失败：', error)
        }
      })
    },
    // 重置表单
    handleReset() {
      this.$refs.form.resetFields()
    },
    // 刷新列表
    async refreshList() {
      this.loading = true
      try {
        const res = await getRequirementList()
        if (res && res.code === 200) {
          this.tableData = res.data || []
        }
      } catch (error) {
        console.error('加载列表失败：', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.form-card {
  margin-bottom: 20px;
}
</style>
