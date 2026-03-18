import fetch from '@/utils/fetch';

export function create(body) {
  return fetch.post('/classify', body);
}

export function remove(id) {
  return fetch.remove('/classify', id);
}

export function batchRemove(ids) {
  return fetch.get('/classify/batchDelete', ids);
}

export function update(id, body) {
  return fetch.put('/classify', id, body);
}

export function get(id) {
  return fetch.get('/classify', id);
}

export function query(params) {
  return fetch.get('/classify', null, params);
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/classify/exportExcel', params);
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
