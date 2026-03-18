import request from '@/utils/request'
import fetch from "@/utils/fetch";

// 查询登录日志列表
export function list(query) {
  return request({
    url: '/monitor/logininfor/list',
    method: 'get',
    params: query
  })
}

// 删除登录日志
export function delLogininfor(infoId) {
  return request({
    url: '/monitor/logininfor/' + infoId,
    method: 'delete'
  })
}

// 清空登录日志
export function cleanLogininfor() {
  return request({
    url: '/monitor/logininfor/clean',
    method: 'delete'
  })
}

export function exportExcel(params) {
  return fetch.download(process.env.VUE_APP_BASE_API + '/monitor/logininfor/exportExcel', params);
}
