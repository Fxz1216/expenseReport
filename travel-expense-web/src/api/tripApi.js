import request from '../utils/request'

export function addTrip(data) {
  return request.post('/trip/add', data)
}

export const add = addTrip

export function updateTrip(data) {
  return request.post('/trip/update', data)
}

export const update = updateTrip

export function deleteTrip(data) {
  return request.post('/trip/delete', data)
}

export const deleteTripById = deleteTrip
export { deleteTrip as delete }
