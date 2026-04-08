import request from './request'
import { BASE_URL } from '@/config/api'

export function addJob(data) {
  return request({
    url: '/api/job',
    method: 'post',
    data
  })
}

export function getJobList() {
  const token = localStorage.getItem('token');
  return request({
    url: `${BASE_URL}/api/job/list`,
    method: 'get',
    headers: {
      token: token || ''
    }
  })
} 