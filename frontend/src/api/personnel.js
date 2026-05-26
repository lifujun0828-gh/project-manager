import request from '@/utils/request'

export const getTeamList = (params) => request({ url: '/biz/team/list', method: 'get', params })
export const listTeam = getTeamList
export const getTeam = (id) => request({ url: '/biz/team/' + id, method: 'get' })
export const addTeam = (data) => request({ url: '/biz/team', method: 'post', data })
export const updateTeam = (data) => request({ url: '/biz/team', method: 'put', data })
export const deleteTeam = (id) => request({ url: '/biz/team/' + id, method: 'delete' })

export const getWorkerList = (params) => request({ url: '/biz/worker/list', method: 'get', params })
export const listWorker = getWorkerList
export const getWorker = (id) => request({ url: '/biz/worker/' + id, method: 'get' })
export const addWorker = (data) => request({ url: '/biz/worker', method: 'post', data })
export const updateWorker = (data) => request({ url: '/biz/worker', method: 'put', data })
export const deleteWorker = (id) => request({ url: '/biz/worker/' + id, method: 'delete' })
export const getWorkersByProject = (projectId) => request({ url: '/biz/worker/byProject/' + projectId, method: 'get' })

export const getAttendanceList = (params) => request({ url: '/biz/attendance/list', method: 'get', params })
export const listAttendance = getAttendanceList
export const getAttendance = (id) => request({ url: '/biz/attendance/' + id, method: 'get' })
export const addAttendance = (data) => request({ url: '/biz/attendance', method: 'post', data })
export const updateAttendance = (data) => request({ url: '/biz/attendance', method: 'put', data })
export const deleteAttendance = (id) => request({ url: '/biz/attendance/' + id, method: 'delete' })
export const getAttendanceStats = (params) => request({ url: '/biz/attendance/stats', method: 'get', params })
