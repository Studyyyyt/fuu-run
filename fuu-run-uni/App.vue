<!-- 注意这里的 lang="scss"，并且没有 scoped -->
<style lang="scss">
	@import "nutui-uniapp/styles/index.scss";

</style>
<script>
	import {checkLogin,xcxLogin,getInfo,login} from "@/request/apis/login.js";
	import {getCommunity} from "@/request/apis/community.js";

	export default {

		onLaunch: function() {
			console.log('App Launch')
			login.call(this)

		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		},
		methods: {
			checkCommunity() {
				let community = uni.getStorageSync("currentCommunity")
				if(community == null || community == undefined || community == '') {
					uni.navigateTo({
						url:"/pages/API/community/select/select"
					})
				}
				else {
					getCommunity(community.id).then(res => {
						console.log(res);
						this.$store.commit('setCommunity', res.data);

						uni.setStorageSync("currentCommunity",res.data)
					})
				}
				this.$store.commit('setAppLaunch', true);

			},
			async login(){
				let isLogined = await checkLogin();
				console.log(isLogined);
				if(!isLogined.data) {
					uni.showLoading({
						title:"登陆中...",
						duration:2000
					});
					let code = await this.getCode();
					let loginRes = await xcxLogin({"xcxCode":code});
					let token = loginRes.data.token
					uni.setStorageSync("token",token)
				}
				let info = await getInfo();
				console.log(info);
				this.$store.commit('login', info.data.user);
				this.$store.commit('setConfig', info.data.config);
				// 检测是否需要绑定手机号
				let userWx = info.data.user && info.data.user.userWx;
				if (userWx && (!userWx.phone || userWx.phone === '')) {
					this.$store.commit('setNeedBindPhone', true);
					console.log('用户未绑定手机号，需要引导绑定');
				} else {
					this.$store.commit('setNeedBindPhone', false);
				}
				this.checkCommunity()
			},
			async getCode() {
				const code = await getLoginCode();
				return code;
			}


		},

	}
	const getLoginCode = () => {
	  return new Promise((resolve, reject) => {
	    uni.login({
	      success: (res) => {
	        if (res.code) {
	          resolve(res.code);  // 返回 code
	        } else {
	          reject('获取 code 失败');
	        }
	      },
	      fail: (err) => {
	        reject('登录失败: ' + err.errMsg);  // 错误处理
	      },
	    });
	  });
	};
</script>


