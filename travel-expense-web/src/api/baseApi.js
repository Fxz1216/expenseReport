import request from '../utils/request'

export function getCompanyList(params) {
  return request.get('/base/company', { params })
}

export function getDepartmentList(params) {
  return request.get('/base/department', { params })
}

export function getEmployeeList(params) {
  return request.get('/base/employee', { params })
}

export function getCityList(params) {
  return request.get('/base/city', { params })
}

export function getBusinessTypeTree() {
  return request.get('/base/businessType/tree')
}
