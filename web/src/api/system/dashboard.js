import fetch from '@/utils/fetch';

export function dataGrid() {
  return fetch.get('/statistics/dataGrid');
}

export function accountGrid() {
  return fetch.get('/statistics/accountGrid');
}

export function groupQuery(startTime, endTime) {
  const params = {"startTime": startTime, "endTime": endTime}
  return fetch.get('/statistics/groupQuery', null, params);
}

export function weightAlerts() {
  return fetch.get('/statistics/weightAlerts');
}

export default {
  dataGrid,
  accountGrid,
  groupQuery,
  weightAlerts
};
