import request from '../utils/request'

export function getReportList(data) {
  return request.post('/report/list', data)
}

export const list = getReportList

export function saveReport(data) {
  return request.post('/report/save', data)
}

export const save = saveReport

export function getReportDetail(id) {
  return request.get('/report/detail', { params: { id } })
}

export const detail = getReportDetail

export function updateReport(data) {
  return request.post('/report/update', data)
}

export const update = updateReport

export function submitReport(data) {
  return request.post('/report/submit', data)
}

export const submit = submitReport

export function withdrawReport(data) {
  return request.post('/report/withdraw', data)
}

export const withdraw = withdrawReport

export function invalidateReport(data) {
  return request.post('/report/invalidate', data)
}

export const invalidate = invalidateReport

export function deleteReport(data) {
  return request.post('/report/delete', data)
}

export const deleteById = deleteReport

export function calcReportTotal(reportId) {
  return request.get('/report/calcTotal', { params: { reportId } })
}

export const calcTotal = calcReportTotal
