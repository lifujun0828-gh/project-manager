import request from '@/utils/request'

// ==================== DesignDrawing ====================
export function listDesignDrawing(params) {
  return request({ url: '/biz/design-drawing/list', method: 'get', params })
}
export function getDesignDrawing(id) {
  return request({ url: '/biz/design-drawing/' + id, method: 'get' })
}
export function saveDesignDrawing(data) {
  return request({ url: '/biz/design-drawing', method: 'post', data })
}
export function updateDesignDrawing(data) {
  return request({ url: '/biz/design-drawing', method: 'put', data })
}
export function deleteDesignDrawing(id) {
  return request({ url: '/biz/design-drawing/' + id, method: 'delete' })
}

// ==================== TechnicalSpec ====================
export function listTechnicalSpec(params) {
  return request({ url: '/biz/technical-spec/list', method: 'get', params })
}
export function getTechnicalSpec(id) {
  return request({ url: '/biz/technical-spec/' + id, method: 'get' })
}
export function saveTechnicalSpec(data) {
  return request({ url: '/biz/technical-spec', method: 'post', data })
}
export function updateTechnicalSpec(data) {
  return request({ url: '/biz/technical-spec', method: 'put', data })
}
export function deleteTechnicalSpec(id) {
  return request({ url: '/biz/technical-spec/' + id, method: 'delete' })
}
