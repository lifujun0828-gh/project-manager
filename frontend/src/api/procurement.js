import request from '@/utils/request'

// ==================== Bidding ====================
export function listBidding(params) {
  return request({ url: '/biz/bidding/list', method: 'get', params })
}
export function getBidding(id) {
  return request({ url: '/biz/bidding/' + id, method: 'get' })
}
export function saveBidding(data) {
  return request({ url: '/biz/bidding', method: 'post', data })
}
export function updateBidding(data) {
  return request({ url: '/biz/bidding', method: 'put', data })
}
export function deleteBidding(id) {
  return request({ url: '/biz/bidding/' + id, method: 'delete' })
}

// ==================== EquipmentInspection ====================
export function listEquipmentInspection(params) {
  return request({ url: '/biz/equipment-inspection/list', method: 'get', params })
}
export function getEquipmentInspection(id) {
  return request({ url: '/biz/equipment-inspection/' + id, method: 'get' })
}
export function saveEquipmentInspection(data) {
  return request({ url: '/biz/equipment-inspection', method: 'post', data })
}
export function updateEquipmentInspection(data) {
  return request({ url: '/biz/equipment-inspection', method: 'put', data })
}
export function deleteEquipmentInspection(id) {
  return request({ url: '/biz/equipment-inspection/' + id, method: 'delete' })
}

// ==================== ComponentRegister ====================
export function listComponentRegister(params) {
  return request({ url: '/biz/component-register/list', method: 'get', params })
}
export function getComponentRegister(id) {
  return request({ url: '/biz/component-register/' + id, method: 'get' })
}
export function saveComponentRegister(data) {
  return request({ url: '/biz/component-register', method: 'post', data })
}
export function updateComponentRegister(data) {
  return request({ url: '/biz/component-register', method: 'put', data })
}
export function deleteComponentRegister(id) {
  return request({ url: '/biz/component-register/' + id, method: 'delete' })
}
