import request from './request'

export const createInterview = (data) => request.post('/interview/create', data)
export const submitAnswer = (interviewId, data, config = {}) => request.post(`/interview/${interviewId}/answer`, data, config)
export const submitAudioAnswer = (interviewId, formData) => request.post(`/interview/${interviewId}/answer/audio`, formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
export const getMessages = (interviewId) => request.get(`/interview/${interviewId}/messages`)
export const finishInterview = (interviewId) => request.post(`/interview/${interviewId}/finish`)
export const getInterviewStatus = (interviewId) => request.get(`/interview/${interviewId}/status`)
