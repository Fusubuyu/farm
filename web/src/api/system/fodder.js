import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/fodder', body);
}

export function remove(id) {
  return fetch.remove('/fodder', id);
}

export function batchRemove(ids) {
  return fetch.get('/fodder/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/fodder', id, body);
}

export function get(id) {
  return fetch.get('/fodder', id);
}

export function query(params) {
  return fetch.get('/fodder', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/fodder/exportExcel', params);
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
