import request from '@/utils/request'

export const getBudgetList = (params) => request({ url: '/biz/budget/list', method: 'get', params })
export const listBudget = getBudgetList
export const getBudget = (id) => request({ url: '/biz/budget/' + id, method: 'get' })
export const addBudget = (data) => request({ url: '/biz/budget', method: 'post', data })
export const updateBudget = (data) => request({ url: '/biz/budget', method: 'put', data })
export const deleteBudget = (id) => request({ url: '/biz/budget/' + id, method: 'delete' })
export const getBudgetStats = (projectId) => request({ url: '/biz/budget/summary/' + projectId, method: 'get' })
export const getBudgetSummary = (projectId) => request({ url: '/biz/budget/summary/' + projectId, method: 'get' })

export const getExpenseList = (params) => request({ url: '/biz/expense/list', method: 'get', params })
export const listExpense = getExpenseList
export const getExpense = (id) => request({ url: '/biz/expense/' + id, method: 'get' })
export const addExpense = (data) => request({ url: '/biz/expense', method: 'post', data })
export const updateExpense = (data) => request({ url: '/biz/expense', method: 'put', data })
export const deleteExpense = (id) => request({ url: '/biz/expense/' + id, method: 'delete' })
export const getExpenseStats = (params) => request({ url: '/biz/expense/stats', method: 'get', params })

export const getIncomeList = (params) => request({ url: '/biz/income/list', method: 'get', params })
export const listIncome = getIncomeList
export const getIncome = (id) => request({ url: '/biz/income/' + id, method: 'get' })
export const addIncome = (data) => request({ url: '/biz/income', method: 'post', data })
export const updateIncome = (data) => request({ url: '/biz/income', method: 'put', data })
export const deleteIncome = (id) => request({ url: '/biz/income/' + id, method: 'delete' })
