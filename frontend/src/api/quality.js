import request from '@/utils/request'

export function listQualityAcceptance(params) {
  return request({ url: '/biz/quality-acceptance/list', method: 'get', params })
}
export function getQualityAcceptance(id) {
  return request({ url: '/biz/quality-acceptance/' + id, method: 'get' })
}
export function saveQualityAcceptance(data) {
  return request({ url: '/biz/quality-acceptance', method: 'post', data })
}
export function updateQualityAcceptance(data) {
  return request({ url: '/biz/quality-acceptance', method: 'put', data })
}
export function deleteQualityAcceptance(id) {
  return request({ url: '/biz/quality-acceptance/' + id, method: 'delete' })
}
