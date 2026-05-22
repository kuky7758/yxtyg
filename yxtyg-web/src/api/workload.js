import request from '@/utils/request'

// 新增需求
export function addRequirement(data) {
  return request({
    url: '/workload/requirement',
    method: 'post',
    data
  })
}

// 查询需求列表
export function getRequirementList() {
  return request({
    url: '/workload/requirement/list',
    method: 'get'
  })
}

// 查询产品经理待办列表
export function getTodoList(productManager) {
  return request({
    url: '/workload/requirement/todo',
    method: 'get',
    params: { productManager }
  })
}

// 获取所有产品经理名称
export function getProductManagers() {
  return request({
    url: '/workload/requirement/product-managers',
    method: 'get'
  })
}

// 提交最终工作量
export function submitFinalWorkload(id, data) {
  return request({
    url: `/workload/requirement/${id}/submit`,
    method: 'put',
    data
  })
}
