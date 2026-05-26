import request from '@/utils/request'

// ==================== RiskRegister ====================
export function listRiskRegister(params) {
  return request({ url: '/biz/risk-register/list', method: 'get', params })
}
export function getRiskRegister(id) {
  return request({ url: '/biz/risk-register/' + id, method: 'get' })
}
export function saveRiskRegister(data) {
  return request({ url: '/biz/risk-register', method: 'post', data })
}
export function updateRiskRegister(data) {
  return request({ url: '/biz/risk-register', method: 'put', data })
}
export function deleteRiskRegister(id) {
  return request({ url: '/biz/risk-register/' + id, method: 'delete' })
}

// ==================== ChangeOrder ====================
export function listChangeOrder(params) {
  return request({ url: '/biz/change-order/list', method: 'get', params })
}
export function getChangeOrder(id) {
  return request({ url: '/biz/change-order/' + id, method: 'get' })
}
export function saveChangeOrder(data) {
  return request({ url: '/biz/change-order', method: 'post', data })
}
export function updateChangeOrder(data) {
  return request({ url: '/biz/change-order', method: 'put', data })
}
export function deleteChangeOrder(id) {
  return request({ url: '/biz/change-order/' + id, method: 'delete' })
}
