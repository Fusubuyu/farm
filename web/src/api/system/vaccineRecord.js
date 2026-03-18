import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/vaccineRecord', body);
}

export function remove(id) {
  return fetch.remove('/vaccineRecord', id);
}

export function batchRemove(ids) {
  return fetch.get('/vaccineRecord/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/vaccineRecord', id, body);
}

export function get(id) {
  return fetch.get('/vaccineRecord', id);
}

export function query(params) {
  return fetch.get('/vaccineRecord', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/vaccineRecord/exportExcel', params);
}


export default {
  create,
  remove,
  batchRemove,
  update,
  get,
  query,
  exportExcel
};
