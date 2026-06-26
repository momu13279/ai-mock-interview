import request from './request'

export const getReport = (reportId) => request.get(`/report/${reportId}`)
