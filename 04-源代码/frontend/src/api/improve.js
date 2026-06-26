import request from './request'

export const getHistory = (params) => request.get('/improve/history', { params })
export const getGrowth = (params) => request.get('/improve/growth', { params })
export const getWeakness = () => request.get('/improve/weakness')
export const getResources = (params) => request.get('/improve/resources', { params })
