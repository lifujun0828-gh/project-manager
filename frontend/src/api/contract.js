import request from '@/utils/request'

export const getContractList = (params) => request({ url: '/biz/contract/list', method: 'get', params })
export const listContract = getContractList
export const getContract = (id) => request({ url: '/biz/contract/' + id, method: 'get' })
export const addContract = (data) => request({ url: '/biz/contract', method: 'post', data })
export const updateContract = (data) => request({ url: '/biz/contract', method: 'put', data })
export const deleteContract = (id) => request({ url: '/biz/contract/' + id, method: 'delete' })

export const getPaymentList = (params) => request({ url: '/biz/contractPayment/list', method: 'get', params })
export const listContractPayment = getPaymentList
export const getContractPayment = (id) => request({ url: '/biz/contractPayment/' + id, method: 'get' })
export const addPayment = (data) => request({ url: '/biz/contractPayment', method: 'post', data })
export const updatePayment = (data) => request({ url: '/biz/contractPayment', method: 'put', data })
export const deletePayment = (id) => request({ url: '/biz/contractPayment/' + id, method: 'delete' })
