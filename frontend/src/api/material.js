import request from '@/utils/request'

export const getCategoryList = (params) => request({ url: '/biz/materialCategory/list', method: 'get', params })
export const listCategory = getCategoryList
export const getCategory = (id) => request({ url: '/biz/materialCategory/' + id, method: 'get' })
export const getCategoryTree = () => request({ url: '/biz/materialCategory/tree', method: 'get' })
export const addCategory = (data) => request({ url: '/biz/materialCategory', method: 'post', data })
export const updateCategory = (data) => request({ url: '/biz/materialCategory', method: 'put', data })
export const deleteCategory = (id) => request({ url: '/biz/materialCategory/' + id, method: 'delete' })

export const getMaterialList = (params) => request({ url: '/biz/material/list', method: 'get', params })
export const listMaterial = getMaterialList
export const getMaterial = (id) => request({ url: '/biz/material/' + id, method: 'get' })
export const addMaterial = (data) => request({ url: '/biz/material', method: 'post', data })
export const updateMaterial = (data) => request({ url: '/biz/material', method: 'put', data })
export const deleteMaterial = (id) => request({ url: '/biz/material/' + id, method: 'delete' })
export const getLowStockMaterials = () => request({ url: '/biz/material/lowStock', method: 'get' })

export const getPurchaseOrderList = (params) => request({ url: '/biz/purchaseOrder/list', method: 'get', params })
export const listPurchaseOrder = getPurchaseOrderList
export const getPurchaseOrder = (id) => request({ url: '/biz/purchaseOrder/' + id, method: 'get' })
export const addPurchaseOrder = (data) => request({ url: '/biz/purchaseOrder', method: 'post', data })
export const updatePurchaseOrder = (data) => request({ url: '/biz/purchaseOrder', method: 'put', data })
export const deletePurchaseOrder = (id) => request({ url: '/biz/purchaseOrder/' + id, method: 'delete' })
export const approvePurchaseOrder = (id) => request({ url: '/biz/purchaseOrder/approve/' + id, method: 'put' })
export const rejectPurchaseOrder = (id) => request({ url: '/biz/purchaseOrder/reject/' + id, method: 'put' })

export const getInboundList = (params) => request({ url: '/biz/inbound/list', method: 'get', params })
export const listInbound = getInboundList
export const getInbound = (id) => request({ url: '/biz/inbound/' + id, method: 'get' })
export const addInbound = (data) => request({ url: '/biz/inbound', method: 'post', data })
export const updateInbound = (data) => request({ url: '/biz/inbound', method: 'put', data })
export const deleteInbound = (id) => request({ url: '/biz/inbound/' + id, method: 'delete' })

export const getOutboundList = (params) => request({ url: '/biz/outbound/list', method: 'get', params })
export const listOutbound = getOutboundList
export const getOutbound = (id) => request({ url: '/biz/outbound/' + id, method: 'get' })
export const addOutbound = (data) => request({ url: '/biz/outbound', method: 'post', data })
export const updateOutbound = (data) => request({ url: '/biz/outbound', method: 'put', data })
export const deleteOutbound = (id) => request({ url: '/biz/outbound/' + id, method: 'delete' })
