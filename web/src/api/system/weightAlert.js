import fetch from '@/utils/fetch';

// 获取未读预警列表
export function getUnreadAlerts() {
  return fetch.get('/weightAlert/unread');
}

// 获取最近预警列表
export function getRecentAlerts(limit = 50) {
  return fetch.get('/weightAlert/recent', null, { limit });
}

// 获取未读数量
export function getUnreadCount() {
  return fetch.get('/weightAlert/unreadCount');
}

// 标记已读
export function markRead(id) {
  return fetch.post('/weightAlert/' + id + '/read');
}

// 标记全部已读
export function markAllRead() {
  return fetch.post('/weightAlert/readAll');
}

export default {
  getUnreadAlerts,
  getRecentAlerts,
  getUnreadCount,
  markRead,
  markAllRead
};
