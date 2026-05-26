import request from '@/utils/request'

// ==================== ProjectApproval ====================
export function listProjectApproval(params) {
  return request({ url: '/biz/project-approval/list', method: 'get', params })
}
export function getProjectApproval(id) {
  return request({ url: '/biz/project-approval/' + id, method: 'get' })
}
export function saveProjectApproval(data) {
  return request({ url: '/biz/project-approval', method: 'post', data })
}
export function updateProjectApproval(data) {
  return request({ url: '/biz/project-approval', method: 'put', data })
}
export function deleteProjectApproval(id) {
  return request({ url: '/biz/project-approval/' + id, method: 'delete' })
}

// ==================== GridConnection ====================
export function listGridConnection(params) {
  return request({ url: '/biz/grid-connection/list', method: 'get', params })
}
export function getGridConnection(id) {
  return request({ url: '/biz/grid-connection/' + id, method: 'get' })
}
export function saveGridConnection(data) {
  return request({ url: '/biz/grid-connection', method: 'post', data })
}
export function updateGridConnection(data) {
  return request({ url: '/biz/grid-connection', method: 'put', data })
}
export function deleteGridConnection(id) {
  return request({ url: '/biz/grid-connection/' + id, method: 'delete' })
}

// ==================== StationArea ====================
export function listStationArea(params) {
  return request({ url: '/biz/station-area/list', method: 'get', params })
}
export function getStationArea(id) {
  return request({ url: '/biz/station-area/' + id, method: 'get' })
}
export function saveStationArea(data) {
  return request({ url: '/biz/station-area', method: 'post', data })
}
export function updateStationArea(data) {
  return request({ url: '/biz/station-area', method: 'put', data })
}
export function deleteStationArea(id) {
  return request({ url: '/biz/station-area/' + id, method: 'delete' })
}

// ==================== WbsTask ====================
export function listWbsTask(params) {
  return request({ url: '/biz/wbs-task/list', method: 'get', params })
}
export function getWbsTask(id) {
  return request({ url: '/biz/wbs-task/' + id, method: 'get' })
}
export function saveWbsTask(data) {
  return request({ url: '/biz/wbs-task', method: 'post', data })
}
export function updateWbsTask(data) {
  return request({ url: '/biz/wbs-task', method: 'put', data })
}
export function deleteWbsTask(id) {
  return request({ url: '/biz/wbs-task/' + id, method: 'delete' })
}

// ==================== Milestone ====================
export function listMilestone(params) {
  return request({ url: '/biz/milestone/list', method: 'get', params })
}
export function getMilestone(id) {
  return request({ url: '/biz/milestone/' + id, method: 'get' })
}
export function saveMilestone(data) {
  return request({ url: '/biz/milestone', method: 'post', data })
}
export function updateMilestone(data) {
  return request({ url: '/biz/milestone', method: 'put', data })
}
export function deleteMilestone(id) {
  return request({ url: '/biz/milestone/' + id, method: 'delete' })
}

// ==================== ConstructionLog ====================
export function listConstructionLog(params) {
  return request({ url: '/biz/construction-log/list', method: 'get', params })
}
export function getConstructionLog(id) {
  return request({ url: '/biz/construction-log/' + id, method: 'get' })
}
export function saveConstructionLog(data) {
  return request({ url: '/biz/construction-log', method: 'post', data })
}
export function updateConstructionLog(data) {
  return request({ url: '/biz/construction-log', method: 'put', data })
}
export function deleteConstructionLog(id) {
  return request({ url: '/biz/construction-log/' + id, method: 'delete' })
}
