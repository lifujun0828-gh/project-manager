import request from '@/utils/request'

export const getInspectionList = (params) => request({ url: '/biz/inspection/list', method: 'get', params })
export const listInspection = getInspectionList
export const getInspection = (id) => request({ url: '/biz/inspection/' + id, method: 'get' })
export const addInspection = (data) => request({ url: '/biz/inspection', method: 'post', data })
export const updateInspection = (data) => request({ url: '/biz/inspection', method: 'put', data })
export const deleteInspection = (id) => request({ url: '/biz/inspection/' + id, method: 'delete' })

export const getIssueList = (params) => request({ url: '/biz/safetyIssue/list', method: 'get', params })
export const listSafetyIssue = getIssueList
export const getSafetyIssue = (id) => request({ url: '/biz/safetyIssue/' + id, method: 'get' })
export const addIssue = (data) => request({ url: '/biz/safetyIssue', method: 'post', data })
export const updateIssue = (data) => request({ url: '/biz/safetyIssue', method: 'put', data })
export const deleteIssue = (id) => request({ url: '/biz/safetyIssue/' + id, method: 'delete' })
export const closeIssue = (id) => request({ url: '/biz/safetyIssue/close/' + id, method: 'put' })
export const getIssueStats = (projectId) => request({ url: '/biz/safetyIssue/stats/' + projectId, method: 'get' })

export const getRectificationList = (params) => request({ url: '/biz/rectification/list', method: 'get', params })
export const listRectification = getRectificationList
export const getRectification = (id) => request({ url: '/biz/rectification/' + id, method: 'get' })
export const addRectification = (data) => request({ url: '/biz/rectification', method: 'post', data })
export const updateRectification = (data) => request({ url: '/biz/rectification', method: 'put', data })
export const deleteRectification = (id) => request({ url: '/biz/rectification/' + id, method: 'delete' })
export const reviewRectification = (id, data) => request({ url: '/biz/rectification/review/' + id, method: 'put', data })
