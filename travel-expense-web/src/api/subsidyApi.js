import request from '../utils/request'

export function getSubsidyList(reportId) {
  return request.get('/subsidy/list', { params: { reportId } })
}

export function getSubsidyCalendarList(tripId) {
  return request.get('/subsidy/calendar/list', { params: { tripId } })
}
