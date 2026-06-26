import request from './request'

export const getQuestionBanks = (positionId) => {
  return request.get('/question-bank/list', { params: { positionId } })
}

export const getQuestionBankDetail = (bankId) => {
  return request.get(`/question-bank/${bankId}`)
}

export const createQuestionBank = (data) => {
  return request.post('/question-bank/create', data)
}

export const deleteQuestionBank = (bankId) => {
  return request.delete(`/question-bank/${bankId}`)
}
