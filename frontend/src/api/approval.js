import request from '@/utils/request'

export const getFlowList = (params) => request({ url: '/biz/approvalFlow/list', method: 'get', params })
export const listFlow = getFlowList
export const getFlow = (id) => request({ url: '/biz/approvalFlow/' + id, method: 'get' })
export const addFlow = (data) => request({ url: '/biz/approvalFlow', method: 'post', data })
export const updateFlow = (data) => request({ url: '/biz/approvalFlow', method: 'put', data })
export const deleteFlow = (id) => request({ url: '/biz/approvalFlow/' + id, method: 'delete' })

export const getFlowNodes = (flowId) => request({ url: '/biz/approvalFlow/nodes/' + flowId, method: 'get' })
export const addFlowNode = (data) => request({ url: '/biz/approvalFlow/node', method: 'post', data })
export const updateFlowNode = (data) => request({ url: '/biz/approvalFlow/node', method: 'put', data })
export const deleteFlowNode = (id) => request({ url: '/biz/approvalFlow/node/' + id, method: 'delete' })

export const getApprovalNodes = (flowId) => request({ url: '/biz/approval/nodes/' + flowId, method: 'get' })
export const getTodoList = (params) => request({ url: '/biz/approval/todo', method: 'get', params })
export const getDoneList = (params) => request({ url: '/biz/approval/done', method: 'get', params })
export const getMyApprovals = (params) => request({ url: '/biz/approval/my', method: 'get', params })
export const getApproval = (id) => request({ url: '/biz/approval/' + id, method: 'get' })
export const addApproval = (data) => request({ url: '/biz/approval', method: 'post', data })
export const updateApproval = (data) => request({ url: '/biz/approval', method: 'put', data })
export const deleteApproval = (id) => request({ url: '/biz/approval/' + id, method: 'delete' })
export const approveApproval = (id, data) => request({ url: '/biz/approval/approve/' + id, method: 'post', data })
