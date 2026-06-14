import {
	tansParams
} from '@/utils/utils.js';
import {checkLogin,xcxLogin,getInfo,login} from "@/request/apis/login.js";

// 全局请求封装
// 域名与协议通过环境变量注入，默认用于本地开发（微信开发者工具模拟器）
// 生产构建前请在 .env.production 中配置真实域名
const apiDomain = import.meta.env.VITE_API_DOMAIN || 'localhost:8081'
const apiProtocol = import.meta.env.VITE_API_PROTOCOL || 'http'
const base_url = `${apiProtocol}://${apiDomain}`

const wsDomain = import.meta.env.VITE_WS_DOMAIN || 'localhost:4400'
const wsProtocol = import.meta.env.VITE_WS_PROTOCOL || 'ws'
const ws_url = `${wsProtocol}://${wsDomain}/ws`

// 示例：
// 本地开发：VITE_API_DOMAIN=localhost:8081，VITE_API_PROTOCOL=http
// 真机调试/生产：VITE_API_DOMAIN=your-domain.com，VITE_API_PROTOCOL=https
// WebSocket 同理：wss://your-domain.com/ws
export const upload_url = base_url + '/system/oss/upload'
export { ws_url }

function uploadFile1(filePath, formData) {
	return new Promise((resolve, reject) => {
		let header = {
			'Content-Type': 'multipart/form-data'
		}
		let token = uni.getStorageSync('token')
		if (token) {
			header['Authorization'] = 'Bearer ' + token
		}
		uni.uploadFile({
			url: base_url + '/system/oss/upload',
			filePath: filePath,
			name: 'file',
			header: header, // 设置请求的 header

			formData: formData, // HTTP 请求中其他额外的 form data
			success: function(res) {
				if (res.statusCode == 200) {
					var json = res.data ? JSON.parse(res.data) : {};
					if (json.code == 200) {
						uni.hideLoading();
						resolve(json);
					} else {
						uni.showToast({
							title: res.data.msg,
							icon: 'none',
							duration: 1000
						})
						reject(json);
					}

				} else if (res.statusCode == 401) {
					uni.removeStorageSync("token");
					uni.reLaunch({
						url:'/pages/tabBar/index/index'
					});
					reject(res);
				} else {
					uni.showToast({
						title: res.data.msg,
						icon: 'none',
						duration: 1000
					})
					reject(res.data);
				}
			},
			fail: function(err) {
				let msg = '网络请求失败，请检查网络';
				if (err && err.errMsg) {
					if (err.errMsg.indexOf('timeout') >= 0 || err.errMsg.indexOf('超时') >= 0) {
						msg = '请求超时，请检查网络后重试';
					} else if (err.errMsg.indexOf('fail') >= 0) {
						if (err.errMsg.indexOf('ssl') >= 0 || err.errMsg.indexOf('SSL') >= 0) {
							msg = '安全连接失败，请检查网络或稍后重试';
						} else if (err.errMsg.indexOf('disconnect') >= 0 || err.errMsg.indexOf('connection') >= 0) {
							msg = '服务器连接失败，请检查网络后重试';
						} else {
							msg = '网络连接失败，请检查网络后重试';
						}
					}
				}
				uni.showToast({
					title: msg,
					icon: 'none',
					duration: 2500
				})
				reject({ msg: msg, origin: err })
			}
		})
	});
}

// 需要修改token，和根据实际修改请求头
function request1(params) {
	let url = params.url;
	let method = params.method || "get";
	let data = params.data || {};
	let param = params.params
	if (method === "get" && param) {
		url = url + "?" + tansParams(param)
	}

	let header = {
		'Content-Type': 'application/json',
		...params.header,
	};

	// 获取本地token
	if (uni.getStorageSync("token")) {
		header['Authorization'] = 'Bearer ' + uni.getStorageSync("token");
	}

	return new Promise((resolve, reject) => {
		if(params.showLoading == true) {
			uni.showLoading({
				title: "加载中..."
			})
		}

		uni.request({
			url: base_url + url,
			method: method,
			header: header,
			data: data,
			success(response) {

				const res = response.data
				// 根据返回的状态码做出对应的操作
				if (res.code == 200) {

					resolve(res);
				} else {
					switch (res.code) {
						case 401:

							// 清除旧token，跳转首页重新登录
							uni.removeStorageSync("token");
							uni.reLaunch({
								url:'/pages/tabBar/index/index'
							});
							break;
						case 404:
							uni.showToast({
								title: '请求地址不存在...',
								duration: 2000,
							})
							break;
						case 500:

							uni.showToast({
								title: res.msg || '服务器繁忙，请稍后重试',
								icon: 'none',
								duration: 2500
							});
							reject(res.msg || '服务器繁忙，请稍后重试');
							break
						default:
							uni.showToast({
								title: res.msg || '请求异常',
								duration: 2000,
								icon: "none"
							})
							reject(res.msg || '请求异常');
							break;
					}
				}
			},
			fail(err) {

				let msg = '网络请求失败，请检查网络';
				if (err && err.errMsg) {
					if (err.errMsg.indexOf('timeout') >= 0 || err.errMsg.indexOf('超时') >= 0) {
						msg = '请求超时，请检查网络后重试';
					} else if (err.errMsg.indexOf('fail') >= 0) {
						if (err.errMsg.indexOf('ssl') >= 0 || err.errMsg.indexOf('SSL') >= 0) {
							msg = '安全连接失败，请检查网络或稍后重试';
						} else if (err.errMsg.indexOf('disconnect') >= 0 || err.errMsg.indexOf('connection') >= 0) {
							msg = '服务器连接失败，请检查网络后重试';
						} else {
							msg = '网络连接失败，请检查网络后重试';
						}
					}
				}
				uni.showToast({ title: msg, icon: 'none', duration: 2500 });
				reject({ msg: msg, origin: err });
			},
			complete() {
				uni.hideLoading();
			}
		});
	});
};


export const request = request1

export const uploadFile = uploadFile1
// module.exports = {
// 	request:request,
// 	uploadFile:uploadFile
// }
