import request from './request'

export const getPositionList = () => request.get('/position/list')
export const getPositionDetail = (id) => request.get(`/position/${id}`)
