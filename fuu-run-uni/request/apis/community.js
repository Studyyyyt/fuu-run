// 引入 request 文件
import { toRaw } from 'vue';
import {request} from '@/request/request.js'

// 以下 api 为博主项目示例，实际与项目相匹配

// 获取小区
export const getCommunity = (id) => {

    return request({
        url: '/address/community/' + id,
        method: 'get'
    })
}
// 获取小区列表
export const listCommunity = (params) => {

    return request({
        url: '/address/community/list',
        method: 'get',
		params:toRaw(params)
    })
}

