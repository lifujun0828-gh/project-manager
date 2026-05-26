import request from '@/utils/request'

// ==================== DeviceMonitor ====================
export function listDeviceMonitor(params) {
  return request({ url: '/biz/device-monitor/list', method: 'get', params })
}
export function getDeviceMonitor(id) {
  return request({ url: '/biz/device-monitor/' + id, method: 'get' })
}
export function saveDeviceMonitor(data) {
  return request({ url: '/biz/device-monitor', method: 'post', data })
}
export function updateDeviceMonitor(data) {
  return request({ url: '/biz/device-monitor', method: 'put', data })
}
export function deleteDeviceMonitor(id) {
  return request({ url: '/biz/device-monitor/' + id, method: 'delete' })
}

// ==================== WorkTicket ====================
export function listWorkTicket(params) {
  return request({ url: '/biz/work-ticket/list', method: 'get', params })
}
export function getWorkTicket(id) {
  return request({ url: '/biz/work-ticket/' + id, method: 'get' })
}
export function saveWorkTicket(data) {
  return request({ url: '/biz/work-ticket', method: 'post', data })
}
export function updateWorkTicket(data) {
  return request({ url: '/biz/work-ticket', method: 'put', data })
}
export function deleteWorkTicket(id) {
  return request({ url: '/biz/work-ticket/' + id, method: 'delete' })
}
