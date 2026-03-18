import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/house', body);
}

export function remove(id) {
  return fetch.remove('/house', id);
}

export function batchRemove(ids) {
  return fetch.get('/house/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/house', id, body);
}

export function get(id) {
  return fetch.get('/house', id);
}

export function query(params) {
  return fetch.get('/house', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/house/exportExcel', params);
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
