// @ts-ignore
/* eslint-disable */
import { request } from 'umi';

/** 根据小区ID获取小区 根据小区ID获取小区 GET /address/community/${param0} */
export async function get1(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.get1Params,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.RCommunity>(`/dev/address/community/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** 新增小区 新增小区 POST /address/community/add */
export async function addAgent1(body: API.Community, options?: { [key: string]: any }) {
  return request<API.RVoid>('/dev/address/community/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 修改小区 修改小区 PUT /address/community/edit */
export async function editAgent1(body: API.Community, options?: { [key: string]: any }) {
  return request<API.RVoid>('/dev/address/community/edit', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** 小区分页查询 小区分页查询 GET /address/community/list */
export async function list5(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.list7Params,
  options?: { [key: string]: any },
) {
  return request<API.TableDataInfoCommunity>('/dev/address/community/list', {
    method: 'GET',
    params: {
      ...params,
      community: undefined,
      ...params['community'],
      pageQuery: undefined,
      ...params['pageQuery'],
    },
    ...(options || {}),
  });
}
