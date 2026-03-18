import fetch from '@/utils/fetch';

// 获取所有生长阶段配置
export function list() {
  return fetch.get('/growthStageConfig');
}

// 新增配置
export function add(body) {
  return fetch.post('/growthStageConfig', body);
}

// 修改配置
export function update(body) {
  return fetch.put('/growthStageConfig', body.id, body);
}

// 删除配置
export function remove(id) {
  return fetch.remove('/growthStageConfig', id);
}

// 获取单条配置
export function get(id) {
  return fetch.get('/growthStageConfig', id);
}

export default {
  list,
  add,
  update,
  remove,
  get
};
