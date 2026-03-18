import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/fodderRecord', body);
}

export function remove(id) {
  return fetch.remove('/fodderRecord', id);
}

export function batchRemove(ids) {
  return fetch.get('/fodderRecord/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/fodderRecord', id, body);
}

export function get(id) {
  return fetch.get('/fodderRecord', id);
}

export function query(params) {
  return fetch.get('/fodderRecord', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/fodderRecord/exportExcel', params);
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
