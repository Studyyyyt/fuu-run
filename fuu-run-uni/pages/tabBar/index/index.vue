<template>
	 <nut-navbar  :fixed="true" :placeholder="true">
	    <template #left>
			<div @click="goToSelectCommunity" style="display: flex; align-items: center; width: 120px; overflow: hidden;color: black;">
			  <span style="font-size: 16px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis;">
				{{ currCommunity.name }}
			  </span>
			  <nut-icon name="triangle-down" size="12"/>
			</div>
	    </template>
		<template #content>
		  <div class="h-full">
			  <image style="width: 18px;height: 18px;vertical-align: sub;" :src="decodeURIComponent('/static/weather/'+weather.weather+'.png')"></image>
			  <span>{{ ' ' + weather.temperature + '°'}}</span>
		  </div>
		</template>
	  </nut-navbar>

	  <nut-swiper height="200" :init-page="0" :pagination-visible="true" pagination-color="#426543" auto-play="3000">
		   <nut-swiper-item v-for="item in list" :key="item">
			  <image style="width: 100%; height: 200px;" :src="item" mode="aspectFill" />
			</nut-swiper-item>
		</nut-swiper>

	<!-- 极简下单入口 -->
	<view class="quick-order-box">
		<view class="quick-order-btn" @click="toCreateOrder">
			<view class="quick-order-icon-wrap">
				<nut-icon name="order" size="48" custom-color="#fff" class="quick-order-icon-inner"></nut-icon>
			</view>
			<text class="quick-order-text">立即下单</text>
			<text class="quick-order-sub">家政保洁 · 维修服务 · 代办服务</text>
		</view>
	</view>

	<!-- 下单流程 -->
	<view class="flow-section">
		<view class="section-title">下单流程</view>
		<view class="flow-steps">
			<view class="flow-step">
				<view class="step-circle">1</view>
				<text class="step-label">选择服务</text>
			</view>
			<view class="step-line"></view>
			<view class="flow-step">
				<view class="step-circle">2</view>
				<text class="step-label">填写需求</text>
			</view>
			<view class="step-line"></view>
			<view class="flow-step">
				<view class="step-circle">3</view>
				<text class="step-label">等待接单</text>
			</view>
		</view>
	</view>

	<!-- 服务保障 -->
	<view class="guarantee-section">
		<view class="section-title">服务保障</view>
		<view class="guarantee-grid">
			<view class="guarantee-item">
				<view class="guarantee-icon" style="background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);">
					<text class="icon-text">⚡</text>
				</view>
				<text class="guarantee-text">快速响应</text>
			</view>
			<view class="guarantee-item">
				<view class="guarantee-icon" style="background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);">
					<text class="icon-text">🛡️</text>
				</view>
				<text class="guarantee-text">安全靠谱</text>
			</view>
			<view class="guarantee-item">
				<view class="guarantee-icon" style="background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);">
					<text class="icon-text">💰</text>
				</view>
				<text class="guarantee-text">价格透明</text>
			</view>
			<view class="guarantee-item">
				<view class="guarantee-icon" style="background: linear-gradient(135deg, #fccb90 0%, #d57eeb 100%);">
					<text class="icon-text">📞</text>
				</view>
				<text class="guarantee-text">全程服务</text>
			</view>
		</view>
	</view>

	<!-- 底部占位，防止内容被 TabBar 遮挡 -->
	<view style="height: 30px;"></view>

  <nut-toast></nut-toast>
   <nut-notify></nut-notify>

	<!-- 绑定手机号弹窗 -->
	<nut-dialog
		title="绑定手机号"
		v-model:visible="showBindPhoneDialog"
		no-ok-btn
		no-cancel-btn
		:close-on-click-overlay="false"
	>
		<view style="text-align: center; padding: 10px 0;">
			<text style="font-size: 14px; color: #666; display: block; margin-bottom: 20px;">为了保障您的账户安全和正常使用下单功能，请绑定手机号</text>
			<button
				open-type="getPhoneNumber"
				@getphonenumber="getPhoneNumber"
				style="background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%); color: #fff; border: none; border-radius: 22px; font-size: 15px; padding: 10px 40px; line-height: 1.5;"
			>授权绑定手机号</button>
		</view>
	</nut-dialog>

</template>
<script>
	import { getWeatherByAdcode } from "@/request/apis/amap.js"
	import { getCarousel, getInfo } from "@/request/apis/login.js"
	import { getBindPhone } from "@/request/apis/user.js"
	import { toRaw } from "vue";
	export default {
		data() {
			return {
				list:[
            'http://static.singoval.com/karrecy-fuu-run/2025/03/06/bab257d740f14abbbcd1e605a131cce1png',
            'http://static.singoval.com/karrecy-fuu-run/2025/03/06/aa76e46925d64c8480a354545148d153jpg',
          ],
				weather: {
					weather:'无数据',
					temperature:'~'
				},
				title: 'Hello',
				currCommunity: {
					name:'选择小区'
				},
				orderServers:[],
				activeServiceTab: 0,
				serviceTabs: [
					{
						name: '服务',
						icon: '/static/index/qu.jpg',
						category: '2',
						entrances: [
							{ text: '帮取', icon: '/static/index/qu.jpg', serviceType: 0 },
							{ text: '帮送', icon: '/static/index/song.jpg', serviceType: 0 },
							{ text: '帮买', icon: '/static/index/mai.jpg', serviceType: 1 },
							{ text: '万能', icon: '/static/index/wan.jpg', serviceType: 2 },
						]
					},
					{
						name: '家政',
						icon: '/static/index/mai.jpg',
						category: '0',
						entrances: [
							{ text: '保洁预约', icon: '/static/index/wan.jpg', serviceType: 2 },
							{ text: '家政取送', icon: '/static/index/qu.jpg', serviceType: 0 },
							{ text: '家政采购', icon: '/static/index/mai.jpg', serviceType: 1 },
							{ text: '万能家政', icon: '/static/index/wan.jpg', serviceType: 2 },
						]
					},
					{
						name: '维修',
						icon: '/static/index/wan.jpg',
						category: '1',
						entrances: [
							{ text: '上门维修', icon: '/static/index/wan.jpg', serviceType: 2 },
							{ text: '配件取送', icon: '/static/index/qu.jpg', serviceType: 0 },
							{ text: '材料采购', icon: '/static/index/mai.jpg', serviceType: 1 },
							{ text: '万能维修', icon: '/static/index/wan.jpg', serviceType: 2 },
						]
					}
				],
				showBindPhoneDialog: false
			}
		},
		computed: {
			currentEntrances() {
				const tab = this.serviceTabs[this.activeServiceTab];
				return tab.entrances.map(item => ({
					...item,
					category: tab.category
				}));
			}
		},
		watch:{
			"$store.state.appLaunch": function(val, oldval) {
					console.log(val,oldval);
					if(val) {
						this.initCommunity()
					}
			}
		},
		mounted() {
			console.log("mounted");
			this.initCommunity()

		},
		onLoad() {
			console.log("index onLoad");
			getCarousel().then(res => {
				this.list = res.data
			})
			const checkOperationStatus = setInterval(() => {
			  if (this.$store.state.appLaunch) {
				  this.initCommunity()
				  this.initWeather()
				clearInterval(checkOperationStatus);
				console.log('首页的js文件中的代码执行');
			  }
			}, 100); // 每100毫秒检查一次状态变化

		},
		onShow() {
			// 检测是否需要绑定手机号（延迟执行，等待 App.vue 异步登录完成）
			setTimeout(() => {
				if (this.$store.state.needBindPhone) {
					this.showBindPhoneDialog = true;
				}
			}, 500);
		},
		methods: {
			switchServiceTab(index) {
				this.activeServiceTab = index;
				// TODO: 根据服务类型切换展示内容
				console.log('切换服务类型:', this.serviceTabs[index].name);
			},
			toLogin() {
				uni.navigateTo({
					url:'/pages/API/login/login'
				})
			},
			toChat() {

				uni.navigateTo({
					url:"/pages/API/chat/chat"
				})
			},
			toDetail() {
				uni.navigateTo({
					url:"/pages/API/order/detail/detail"
				})
			},
			test() {
				const SUBSCRIBE_ID = 'nFzHoJjaKP8W6jdiFZkXsX6Z2A1u6O1F7wGrNAUpBlY' // 模板ID
				let that = this;
				    if (wx.requestSubscribeMessage) {
				      wx.requestSubscribeMessage({
				        tmplIds: [SUBSCRIBE_ID],
				        success(res) {
				          if (res[SUBSCRIBE_ID] === 'accept') {
				            // 用户主动点击同意...do something
				          } else if (res[SUBSCRIBE_ID] === 'reject') {
				            // 用户主动点击拒绝...do something
				          } else {
				            wx.showToast({
				              title: '授权订阅消息有误',
				              icon: 'none'
				            })
				          }
				        },
				        fail(res) {
				          // 20004:用户关闭了主开关，无法进行订阅,引导开启
				          if (res.errCode == 20004) {
				          	// 显示引导设置弹窗
				            that.setData({
				              isShowSetModel: true
				            })
				          }else{
				          	// 其他错误信息码，对应文档找出原因
				            wx.showModal({
				              title: '提示',
				              content: res.errMsg,
				              showCancel: false
				            })
				          }
				        }
				      });
				    } else {
				      wx.showModal({
				        title: '提示',
				        content: '请更新您微信版本，来获取订阅消息功能',
				        showCancel: false
				      })
				    }
			},
			toCreateOrder() {
				uni.navigateTo({
					url: '/pages/API/order/create/create'
				});
			},
			toCreateOrderWithParams(category, serviceType) {
				uni.navigateTo({
					url: `/pages/API/order/create/create?category=${category}&serviceType=${serviceType}`
				});
			},
			toOrderSubmit(){
				// uni.navigateTo({
				// 	url:"/pages/API/order/qusong/qusong"
				// })
				// uni.navigateTo({
				// 	url:"/pages/API/order/bangmai/bangmai"
				// })
				uni.navigateTo({
					url:"/pages/API/order/wanneng/wanneng"
				})
				// uni.navigateTo({
				// 	url:"/pages/API/order/test/test"
				// })
			},
			initCommunity(){
				let currCommunity = this.$store.state.currCommunity;
				console.log(currCommunity);
				if(currCommunity == null) {

				}
				else {
					this.loadCommunityByStore();
				}
			},
			initWeather() {
				console.log('initWeather');
				let temp = this.$store.state.weather || null;
				if(temp !== null && temp != '') {
					this.weather = temp
				}else {
					let community = this.$store.state.currCommunity
					console.log(community);
					if(community !== null && community != '') {
						console.log(222);
						getWeatherByAdcode(community.adcode).then(res => {
							console.log(res);
							this.$store.commit('setWeather',res.data)
							this.weather = res.data
						})
					}
				}
				console.log(this.weather);
			},

			loadCommunityByStore(){
				this.currCommunity = toRaw(this.$store.state.currCommunity);
				console.log(this.currCommunity);
			},


			goToSelectCommunity(){
				uni.navigateTo({
					url:"/pages/API/community/select/select"
				})
			},
			getPhoneNumber(e) {
				console.log(e);
				let code = null
				if(e.detail == undefined) code = e
				else code = e.detail.code
				getBindPhone({phoneCode:code}).then(res => {
					console.log(res);
					this.showBindPhoneDialog = false;
					this.$store.commit('setNeedBindPhone', false);
					// 刷新用户信息
					getInfo().then(infoRes => {
						this.$store.commit('login', infoRes.data.user);
					})
					uni.showToast({
						title: '绑定成功',
						icon: 'success'
					})
				}).catch(err => {
					console.error(err);
					uni.showToast({
						title: err || '绑定失败',
						icon: 'none'
					})
				})
			}
		},

	}
</script>
<style>
.nut-icon {
  vertical-align: middle;
}

.ellipsisc {
  display: inline-block;
  width: 120px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.gridIcon {
  width: 40px;
  height: 40px;
}

/* 添加页面背景色 */
page {
  background-color: #f7f8fa;
  min-height: 100vh;
}

/* 导航栏样式优化 */
:deep(.nut-navbar) {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 1px 10px rgba(0, 0, 0, 0.05);
}

/* 天气信息样式 */
.h-full {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #666;
}

/* 轮播图容器样式 */
.nut-swiper {
  margin: 15px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

/* 服务分类 Tab 样式 */
.service-tabs {
  display: flex;
  justify-content: space-around;
  margin: 15px;
  padding: 12px 0;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.service-tab {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 20px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.service-tab.active {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
}

.service-tab.active .tab-text {
  color: #fff;
}

.tab-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  margin-bottom: 6px;
}

.tab-text {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

/* 立即下单大按钮 */
.quick-order-box {
  margin: 20px 15px;
  padding: 20px;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(161, 140, 209, 0.3);
}

.quick-order-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.quick-order-icon-wrap {
  width: 56px;
  height: 56px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-order-icon-inner {
  color: #fff !important;
}

.quick-order-text {
  font-size: 20px;
  font-weight: bold;
  color: #fff;
  letter-spacing: 2px;
}

.quick-order-sub {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  margin-top: 6px;
}

/* 下单流程区域 */
.flow-section {
  margin: 15px;
  padding: 18px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 18px;
  padding-left: 8px;
  border-left: 4px solid #a18cd1;
}

.flow-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.flow-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  color: #fff;
  font-size: 14px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.step-label {
  font-size: 13px;
  color: #666;
}

.step-line {
  width: 30px;
  height: 2px;
  background: linear-gradient(90deg, #a18cd1 0%, #fbc2eb 100%);
  border-radius: 1px;
  margin-bottom: 20px;
}

/* 服务保障区域 */
.guarantee-section {
  margin: 15px;
  padding: 18px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.guarantee-grid {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.guarantee-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 0;
}

.guarantee-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-text {
  font-size: 20px;
}

.guarantee-text {
  font-size: 12px;
  color: #666;
}

/* 服务分类区域 */
.service-category-section {
  margin: 15px;
  padding: 18px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.category-tabs {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 18px;
}

.category-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px 0;
  border-radius: 12px;
  background: #f7f8f9;
  transition: all 0.3s ease;
}

.category-tab.active {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  box-shadow: 0 4px 12px rgba(161, 140, 209, 0.3);
}

.category-tab.active .tab-name {
  color: #fff;
}

.tab-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  object-fit: cover;
}

.tab-name {
  font-size: 13px;
  color: #666;
  font-weight: 500;
  transition: color 0.3s ease;
}

.entrance-grid {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.entrance-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 14px 0;
  border-radius: 12px;
  background: #f7f8f9;
  transition: all 0.3s ease;
}

.entrance-item:active {
  transform: scale(0.95);
  background: #eef0f2;
}

.entrance-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  object-fit: cover;
}

.entrance-text {
  font-size: 12px;
  color: #333;
  font-weight: 500;
}
</style>

<style lang="scss">
.nut-swiper-item {
  line-height: 200px;

  image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

/* 网格菜单样式优化 */
.nut-grid {
  margin: 15px;
  background: #fff;
  border-radius: 12px;
  padding: 15px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.nut-grid-item {
  position: relative;
  transition: all 0.3s ease;

  &:active {
    transform: scale(0.95);
  }

  &__text {
    font-size: 15px !important;
    font-weight: 500 !important;
    color: #333;
    margin-top: 8px;
  }
}

.nut-icon__img {
  width: 55px !important;
  height: 55px !important;
  border-radius: 12px !important;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.12);
  }
}

/* 选择小区按钮样式 */
:deep(.nut-navbar) {
  .left {
    div {
      background: rgba(0, 0, 0, 0.03);
      padding: 6px 12px;
      border-radius: 20px;
      transition: all 0.3s ease;

      &:active {
        background: rgba(0, 0, 0, 0.06);
      }

      span {
        color: #333;
        font-weight: 500;
      }
    }
  }
}
</style>
/* <style>
	.nut-icon{
		vertical-align: middle;
	}
	.ellipsisc {
		  display: inline-block;
		  width: 120px; /* 设置容器宽度 */
		  white-space: nowrap;
		  overflow: hidden;
		  text-overflow: ellipsis;
		}
	.gridIcon {
		width: 40px;
		height: 40px;
	}
</style> */
// <style lang="scss">

//   .nut-swiper-item {
//     line-height: 200px;
//     image {
//       width: 100%;
//       height: 100%;
//     }
//   }
//   .nut-grid-item__text {
// 	  font-size: medium !important;
// 	  font-weight: bold !important;
//   }
//   .nut-icon__img {
// 	  width: 50px !important;
// 	  height: 50px !important;
// 	  border-radius: 5px;
//   }
// </style>
