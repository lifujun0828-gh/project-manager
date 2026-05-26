import request from '@/utils/request'

export function getDashboardStats() {
  return request({ url: '/dashboard/stats', method: 'get' })
}

export function getProjectStatusChart() {
  return request({ url: '/dashboard/progressChart', method: 'get' })
}

export function getProjectTypeChart() {
  return request({ url: '/dashboard/projectTypeChart', method: 'get' })
}

export function getCostTrendChart(params) {
  return request({ url: '/dashboard/costTrend', method: 'get', params })
}

export function getLatestNotices() {
  return request({ url: '/dashboard/latestNotices', method: 'get' })
}

export function getUpcomingProjects() {
  return request({ url: '/dashboard/upcomingProjects', method: 'get' })
}
