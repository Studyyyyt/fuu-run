// 引入 request 文件
import { toRaw } from 'vue';
import {request} from '@/request/request.js'

// 以下 api 为博主项目示例，实际与项目相匹配

// 服务者申请
export const providerSubmit = (params) => {
    return request({
        url: '/system/providerApply/submit',
        method: 'post',
        data: params
    })
}


// 获取申请进度
export const getApplyProcess = () => {
    return request({
        url: '/system/providerApply/process',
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

