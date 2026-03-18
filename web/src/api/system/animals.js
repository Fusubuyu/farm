import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/animals', body);
}

export function remove(id) {
  return fetch.remove('/animals', id);
}

export function batchRemove(ids) {
  return fetch.get('/animals/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/animals', id, body);
}

export function get(id) {
  return fetch.get('/animals', id);
}

export function query(params) {
  return fetch.get('/animals', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/animals/exportExcel', params);
}

export function addWeightRecord(id, weight) {
  return fetch.post('/animals/' + id + '/weight', { weight: weight });
}

export function getWeightChart(id) {
  return fetch.get('/animals/' + id + '/weightChart');
}

export function getWeightRecords(id) {
  return fetch.get('/animals/' + id + '/weightRecords');
}

export default {
  create,
  remove,
  batchRemove,
  update,
  get,
  query,
  exportExcel,
  addWeightRecord,
  getWeightChart,
  getWeightRecords
};
