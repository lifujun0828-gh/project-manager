import request from '@/utils/request'

export function listGridTest(params) {
  return request({ url: '/biz/grid-test/list', method: 'get', params })
}
export function getGridTest(id) {
  return request({ url: '/biz/grid-test/' + id, method: 'get' })
}
export function saveGridTest(data) {
  return request({ url: '/biz/grid-test', method: 'post', data })
}
export function updateGridTest(data) {
  return request({ url: '/biz/grid-test', method: 'put', data })
}
export function deleteGridTest(id) {
  return request({ url: '/biz/grid-test/' + id, method: 'delete' })
}
