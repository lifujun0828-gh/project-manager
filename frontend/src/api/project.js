import request from '@/utils/request'

export const getProjectList = (params) => request({ url: '/biz/project/list', method: 'get', params })
export const listProject = getProjectList
export const getProject = (id) => request({ url: '/biz/project/' + id, method: 'get' })
export const addProject = (data) => request({ url: '/biz/project', method: 'post', data })
export const updateProject = (data) => request({ url: '/biz/project', method: 'put', data })
export const deleteProject = (id) => request({ url: '/biz/project/' + id, method: 'delete' })
export const archiveProject = (id) => request({ url: '/biz/project/archive/' + id, method: 'put' })
export const disableProject = (id) => request({ url: '/biz/project/disable/' + id, method: 'put' })
export const uploadFile = (data) => request({ url: '/file/upload', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data' } })
export const exportProjects = (params) => request({ url: '/biz/project/export', method: 'get', params, responseType: 'blob' })
export const exportProject = exportProjects

export const getProjectPhases = (projectId) => request({ url: '/biz/project/phase/list/' + projectId, method: 'get' })
export const getPhase = (id) => request({ url: '/biz/project/phase/' + id, method: 'get' })
export const addPhase = (data) => request({ url: '/biz/project/phase', method: 'post', data })
export const updatePhase = (data) => request({ url: '/biz/project/phase', method: 'put', data })
export const deletePhase = (id) => request({ url: '/biz/project/phase/' + id, method: 'delete' })
