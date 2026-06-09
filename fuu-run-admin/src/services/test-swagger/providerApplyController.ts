// @ts-ignore
/* eslint-disable */
import { request } from 'umi';

/** 处理申请 处理申请 PUT /system/providerApply/edit */
export async function edit(body: API.ProviderApply, options?: { [key: string]: any }) {
  return request<API.RVoid>('/dev/system/providerApply/edit', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 服务者申请分页查询 服务者申请分页查询 GET /system/providerApply/list */
export async function list(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.list1Params,
  options?: { [key: string]: any },
) {
  return request<API.TableDataInfoProviderApply>('/dev/system/providerApply/list', {
    method: 'GET',
    params: {
      ...params,
      providerApply: undefined,
      ...params['providerApply'],
      pageQuery: undefined,
      ...params['pageQuery'],
    },
    ...(options || {}),
  });
}

/** 查询自己的申请进度 查询自己的申请进度 GET /system/providerApply/process */
export async function process(options?: { [key: string]: any }) {
  return request<API.RListProviderApply>('/dev/system/providerApply/process', {
    method: 'GET',
    ...(options || {}),
  });
}

/** 服务者申请 服务者申请 POST /system/providerApply/submit */
export async function submit(body: API.ProviderApply, options?: { [key: string]: any }) {
  return request<API.RVoid>('/dev/system/providerApply/submit', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
