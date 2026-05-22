<template>
  <div class="login-container">
    <el-card class="login-card">
      <div class="login-title">一线体验官专项数据分析系统</div>
      <el-form
        ref="loginForm"
        :model="form"
        :rules="rules"
        label-position="top"
        @keyup.enter.native="handleLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="el-icon-user"
            clearable
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="el-icon-lock"
            show-password
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-tip">
        测试账号：zhangsan / lisi / admin，密码：123456
      </div>
    </el-card>
  </div>
</template>

<script>
import { login } from '@/api/auth'

const TOKEN_KEY = 'yxtyg_token'
const USER_KEY = 'yxtyg_user'

export default {
  name: 'Login',
  data() {
    return {
      loading: false,
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        this.doLogin()
      })
    },
    async doLogin() {
      this.loading = true
      try {
        const res = await login(this.form)
        if (res && res.code === 200) {
          const { token, realName, role } = res.data
          localStorage.setItem(TOKEN_KEY, token)
          localStorage.setItem(USER_KEY, JSON.stringify({ realName, role }))
          this.$message.success('登录成功')
          this.$router.push('/dashboard')
        } else {
          this.$message.error(res.message || '登录失败')
        }
      } catch (error) {
        console.error('登录异常：', error)
        this.$message.error('登录失败')
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5;
}
.login-card {
  width: 400px;
}
.login-title {
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 30px;
}
.login-tip {
  text-align: center;
  font-size: 12px;
  color: #909399;
  margin-top: 10px;
}
</style>
