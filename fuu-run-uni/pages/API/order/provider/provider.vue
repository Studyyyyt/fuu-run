<template>
	<view class="page-container">
		<!-- 顶部状态栏 -->
		<view class="status-header" :class="statusClass">
			<view class="status-icon">
				<image v-if="order.orderMain.status == 1" src="/static/order/status-waiting.png" mode="aspectFit" />
				<image v-else-if="order.orderMain.status == 2" src="/static/order/status-ready.png" mode="aspectFit" />
				<image v-else-if="order.orderMain.status == 3" src="/static/order/status-delivering.png" mode="aspectFit" />
				<image v-else-if="order.orderMain.status == 4" src="/static/order/status-delivered.png" mode="aspectFit" />
				<image v-else-if="order.orderMain.status == 10" src="/static/order/status-done.png" mode="aspectFit" />
				<image v-else src="/static/order/status-cancel.png" mode="aspectFit" />
			</view>
			<view class="status-info">
				<text class="status-title">{{ order.orderMain.statusText }}</text>
				<text class="status-desc">{{ statusDesc }}</text>
			</view>
			<!-- 倒计时 -->
			<view v-if="order.orderMain.status == 1" class="countdown-box">
				<nut-countdown @on-end="countdownHandleEnd" format="mm:ss" :end-time="countdownEnd" :start-time="countdownStart" />
			</view>
		</view>

		<!-- 收益卡片 -->
		<view class="reward-card" v-if="order.orderMain.status >= 1 && order.orderMain.status != 5 && order.orderMain.status != 11">
			<view class="reward-main">
				<text class="reward-label">预计服务费</text>
				<text class="reward-value">￥{{ order.moneyReward }}</text>
			</view>
			<view class="reward-detail">
				<text>订单金额 ￥{{ order.orderMain.totalAmount }}</text>
				<text class="reward-split">|</text>
				<text>平台抽成 {{ currCommunity ? currCommunity.profitPlat : '0' }}%</text>
			</view>
		</view>

		<!-- 用户信息卡片 -->
		<view class="user-card" v-if="order.orderMain.providerId != null && !skeletonLoading">
			<image class="user-avatar" :src="order.avatarUser" mode="aspectFill" />
			<view class="user-info">
				<text class="user-name">{{ order.nicknameUser }}</text>
				<text class="user-tag">下单用户</text>
			</view>
			<view class="user-actions">
				<view class="action-btn" @click="toChat">
					<image src="/static/icons/消息.png" mode="aspectFit" />
					<text>发消息</text>
				</view>
				<view class="action-btn" @click="getPhone">
					<image src="/static/icons/电话.png" mode="aspectFit" />
					<text>打电话</text>
				</view>
			</view>
		</view>

		<!-- 地址信息 -->
		<view class="address-card">
			<view class="address-item" v-if="order.orderMain.startAddress">
				<view class="address-dot start"></view>
				<view class="address-content" @click="openLocation(order.orderMain.startAddress)">
					<text class="address-title">{{ order.orderMain.startAddress.title }}</text>
					<text class="address-detail">{{ order.orderMain.startAddress.detail }}</text>
					<text class="address-contact">{{ order.orderMain.startAddress.name }} {{ order.orderMain.startAddress.phone }}</text>
				</view>
				<image class="address-nav" src="/static/icons/导航.png" mode="aspectFit" @click="openLocation(order.orderMain.startAddress)" />
			</view>
			<view class="address-divider" v-if="order.orderMain.startAddress && order.orderMain.endAddress">
				<view class="divider-line"></view>
				<image class="divider-arrow" src="/static/icons/向下.png" mode="aspectFit" />
			</view>
			<view class="address-item" v-if="order.orderMain.endAddress">
				<view class="address-dot end"></view>
				<view class="address-content" @click="openLocation(order.orderMain.endAddress)">
					<text class="address-title">{{ order.orderMain.endAddress.title }}</text>
					<text class="address-detail">{{ order.orderMain.endAddress.detail }}</text>
					<text class="address-contact">{{ order.orderMain.endAddress.name }} {{ order.orderMain.endAddress.phone }}</text>
				</view>
				<image class="address-nav" src="/static/icons/导航.png" mode="aspectFit" @click="openLocation(order.orderMain.endAddress)" />
			</view>
			<!-- 就近购买 -->
			<view class="address-item" v-if="order.orderMain.startAddress == null && order.orderMain.serviceType == 1">
				<view class="address-dot start"></view>
				<view class="address-content">
					<text class="address-title">就近购买</text>
					<text class="address-detail">用户选择就近购买，无需指定取货地址</text>
				</view>
			</view>
		</view>

		<!-- 订单详情 -->
		<view class="detail-card">
			<view class="detail-title">订单详情</view>
			<view class="detail-row">
				<text class="detail-label">服务类型</text>
				<text class="detail-value">{{ order.orderMain.typeText }}</text>
			</view>
			<view class="detail-row" v-if="order.orderMain.isTimed == 1">
				<text class="detail-label">指定时间</text>
				<text class="detail-value highlight">{{ order.orderMain.specifiedTime }}</text>
			</view>
			<view class="detail-row" v-if="order.orderMain.isTimed == 0">
				<text class="detail-label">配送要求</text>
				<text class="detail-value">尽快配送</text>
			</view>
			<view class="detail-row" v-if="order.orderMain.weight">
				<text class="detail-label">物品重量</text>
				<text class="detail-value">{{ order.orderMain.weight }}</text>
			</view>
			<view class="detail-row">
				<text class="detail-label">订单编号</text>
				<view class="detail-value copy-box" @click="copyOrderId(order.orderMain.id)">
					<text>{{ order.orderMain.id }}</text>
					<image src="/static/icons/复制.png" mode="aspectFit" />
				</view>
			</view>
			<view class="detail-row">
				<text class="detail-label">下单时间</text>
				<text class="detail-value">{{ order.orderMain.createTime }}</text>
			</view>
			<!-- 备注 -->
			<view class="detail-remark" v-if="order.orderMain.detail">
				<text class="remark-label">备注</text>
				<text class="remark-content">{{ order.orderMain.detail }}</text>
			</view>
			<!-- 附件 -->
			<view class="detail-attachments" v-if="order.attachImages.length > 0 || order.attachFiles.length > 0">
				<view class="attach-row" v-if="order.attachImages.length > 0" @click="showImagePopup = true">
					<image src="/static/icons/图片.png" mode="aspectFit" />
					<text>附加图片 {{ order.attachImages.length }} 张</text>
					<nut-icon name="right" size="12" />
				</view>
				<view class="attach-row" v-if="order.attachFiles.length > 0" @click="showFilePopup = true">
					<image src="/static/icons/文件.png" mode="aspectFit" />
					<text>附加文件 {{ order.attachFiles.length }} 个</text>
					<nut-icon name="right" size="12" />
				</view>
			</view>
		</view>

		<!-- 时间线（简化版） -->
		<view class="timeline-card" @click="showOrderProgressPopup = true" v-if="orderSteps.length > 0">
			<view class="timeline-header">
				<text>订单跟踪</text>
				<nut-icon name="right" size="12" />
			</view>
			<view class="timeline-preview">
				<view class="timeline-step">
					<view class="timeline-dot active"></view>
					<view class="timeline-content">
						<text class="timeline-status">{{ orderSteps[0].description }}</text>
						<text class="timeline-time">{{ formatTime(orderSteps[0].time) }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 底部安全区域占位 -->
		<view style="height: 120px;"></view>

		<!-- 底部操作栏 -->
		<view class="bottom-action-bar" v-if="showActionBar">
			<!-- 待接单 -->
			<template v-if="order.orderMain.status == 1">
				<view class="action-btn-large primary" @click="acceptOrderBefore">
					<image src="/static/icons/接单.png" mode="aspectFit" />
					<text>立即接单</text>
				</view>
			</template>
			<!-- 待配送 -->
			<template v-if="order.orderMain.status == 2">
				<view class="action-btn-large primary" @click="beginDelivery">
					<image src="/static/icons/配送订单.png" mode="aspectFit" />
					<text>开始配送</text>
				</view>
				<view class="action-btn-large secondary" @click="cancelBefore">
					<text>取消订单</text>
				</view>
			</template>
			<!-- 配送中 -->
			<template v-if="order.orderMain.status == 3">
				<view class="action-btn-large success" @click="showCompletionPopup = true">
					<image src="/static/icons/完成订单.png" mode="aspectFit" />
					<text>完成配送</text>
				</view>
				<view class="action-btn-large secondary" @click="cancelBefore">
					<text>取消订单</text>
				</view>
			</template>
			<!-- 已送达 -->
			<template v-if="order.orderMain.status == 4">
				<view class="action-btn-large primary" @click="showCompletionImagePopup = true">
					<image src="/static/icons/查看订单.png" mode="aspectFit" />
					<text>查看凭证</text>
				</view>
			</template>
			<!-- 已完成 -->
			<template v-if="order.orderMain.status == 10">
				<view class="action-btn-large primary" @click="showCompletionImagePopup = true">
					<image src="/static/icons/查看订单.png" mode="aspectFit" />
					<text>查看凭证</text>
				</view>
			</template>
			<!-- 已申诉 -->
			<template v-if="order.orderMain.status == 11">
				<view class="action-btn-large warning" @click="showActionProcess">
					<image src="/static/icons/查看申诉.png" mode="aspectFit" />
					<text>查看申诉</text>
				</view>
			</template>
		</view>
	</view>

	<!-- 弹窗和原有逻辑保持不变 -->
	<nut-dialog title="确定接单？" v-model:visible="visibleAcceptDialog" @cancel="visibleAcceptDialog = false;rememberProviderItems = 0" @ok="acceptSubmit" ok-text="接单">
		<template #default>
			<nut-checkbox v-model="agreeProviderItems">是否同意<span @click="toAgreement" style="color: blue;">《服务者服务协议》</span></nut-checkbox>
			<view style="margin-top: 4px;">
				<nut-checkbox v-model="rememberProviderItems">记住我的选择不再显示</nut-checkbox>
			</view>
		</template>
	</nut-dialog>

	<nut-dialog title="确定取消订单？" v-model:visible="visibleCancelDialog" @cancel="visibleCancelDialog = false" @ok="cancelSubmit">
		<template #default>
			<span v-show="cancelBeforeText != ''">{{ cancelBeforeText }}</span>
			<nut-input v-model="cancelForm.cancelReason" type="text" placeholder="填写取消原因" max-length="10" show-word-limit />
		</template>
	</nut-dialog>

	<!-- 图片弹窗 -->
	<nut-popup v-model:visible="showImagePopup" position="bottom" safe-area-inset-bottom>
		<view class="popup-header">
			<text>附加图片</text>
			<nut-icon name="close" @click="showImagePopup = false" />
		</view>
		<view class="popup-content">
			<view class="image-grid">
				<image v-for="(item, index) in order.attachImages" :key="index" @click="previewImage(index)" :src="item.fileUrl" mode="aspectFill" />
			</view>
		</view>
	</nut-popup>

	<!-- 文件弹窗 -->
	<nut-popup v-model:visible="showFilePopup" position="bottom" safe-area-inset-bottom>
		<view class="popup-header">
			<text>附加文件</text>
			<nut-icon name="close" @click="showFilePopup = false" />
		</view>
		<view class="popup-content">
			<view class="file-list">
				<view v-for="(item, index) in order.attachFiles" :key="index" @click="viewFile(item)" class="file-item">
					<image :src="'/static/fileicon/' + item.icon" mode="aspectFit" />
					<view class="file-info">
						<text class="file-name">{{ item.fileName }}</text>
						<text class="file-size">{{ item.fileSize }}</text>
					</view>
					<nut-icon name="right" size="12" />
				</view>
			</view>
		</view>
	</nut-popup>

	<!-- 完成订单弹窗 -->
	<nut-popup v-model:visible="showCompletionPopup" position="bottom" safe-area-inset-bottom>
		<view class="popup-header">
			<text>上传完成凭证</text>
			<text class="popup-subtitle">上限{{ config.completionImagesLimit }}张</text>
			<nut-icon name="close" @click="showCompletionPopup = false" />
		</view>
		<view class="popup-content">
			<nut-uploader v-model:file-list="defaultImageList" :media-type="['image']" @file-item-click="imageClick" @success="uploadSuccess" @delete="uploadDelete"
				@oversize="oversize" :headers="headers" :data="uploaderData" :maximize="5242880" name="file" :maximum="config.completionImagesLimit"
				:url="uploadUrl" />
			<nut-button :loading="btnCompleteLoading" @click="completeOrder" block type="info">确认完成</nut-button>
		</view>
	</nut-popup>

	<!-- 查看凭证弹窗 -->
	<nut-popup v-model:visible="showCompletionImagePopup" position="bottom" safe-area-inset-bottom>
		<view class="popup-header">
			<text>完成凭证</text>
			<nut-icon name="close" @click="showCompletionImagePopup = false" />
		</view>
		<view class="popup-content">
			<nut-uploader v-model:file-list="defaultCompletionImageList" :media-type="['image']" @file-item-click="imageClick" :is-deletable="false"
				name="file" :maximum="defaultCompletionImageList.length" />
			<nut-uploader v-if="order.orderMain.status == 4" v-model:file-list="defaultSuppleImageList" :media-type="['image']" @file-item-click="imageClick" @success="uploadSuccess" @delete="uploadDelete"
				@oversize="oversize" :headers="headers" :data="uploaderData" :maximize="5242880" name="file" :maximum="config.completionImagesLimit - defaultCompletionImageList.length"
				:url="uploadUrl" />
			<nut-button v-if="order.orderMain.status == 4" :disabled="config.completionImagesLimit - defaultCompletionImageList.length <= 0" :loading="btnUpdateImagesLoading" @click="updateImages" block type="info">
				补充凭证
				<text v-if="config.completionImagesLimit - defaultCompletionImageList.length > 0">({{ defaultSuppleImageList.length }}/{{ config.completionImagesLimit - defaultCompletionImageList.length }})</text>
				<text v-else>(已达上限)</text>
			</nut-button>
		</view>
	</nut-popup>

	<!-- 订单跟踪弹窗 -->
	<nut-popup v-model:visible="showOrderProgressPopup" position="bottom" safe-area-inset-bottom>
		<view class="popup-header">
			<text>订单跟踪</text>
			<nut-icon name="close" @click="showOrderProgressPopup = false" />
		</view>
		<view class="popup-content">
			<view class="tracking-list">
				<view v-for="(step, index) in orderSteps" :key="index" class="tracking-item" :class="{ 'tracking-active': index == 0, 'tracking-inactive': index > 0 }">
					<view class="tracking-dot">
						<view v-if="index == 0" class="dot-active"></view>
						<view v-else class="dot-inactive"></view>
					</view>
					<view class="tracking-line" v-if="index < orderSteps.length - 1"></view>
					<view class="tracking-content">
						<text class="tracking-status">{{ step.description }}</text>
						<text class="tracking-time">{{ formatTime(step.time) }}</text>
					</view>
				</view>
			</view>
		</view>
	</nut-popup>

	<!-- 申诉记录弹窗 -->
	<nut-action-sheet v-model:visible="visible1" title="申诉记录">
		<view class="popup-content">
			<scroll-view style="height: 60vh;" scroll-y="true">
				<view v-for="(item, index) in appealList" :key="index" class="appeal-item">
					<view class="appeal-header">
						<text class="appeal-status" :class="'status-' + item.orderAppeal.appealStatus">
							{{ item.orderAppeal.appealStatus == 1 ? '已通过' : item.orderAppeal.appealStatus == 0 ? '已驳回' : '审核中' }}
						</text>
						<text class="appeal-time">{{ item.orderAppeal.appealTime }}</text>
					</view>
					<view class="appeal-body">
						<view class="appeal-row">
							<text class="appeal-label">申诉理由</text>
							<text class="appeal-value">{{ item.orderAppeal.appealReason }}</text>
						</view>
						<view class="appeal-images" v-if="item.imageUrls && item.imageUrls.length > 0">
							<image v-for="(img, idx) in item.imageUrls" :key="idx" @click="previewAppealedImage(index, idx)" :src="img" mode="aspectFill" />
						</view>
						<view class="appeal-row">
							<text class="appeal-label">更新时间</text>
							<text class="appeal-value">{{ item.orderAppeal.updateTime }}</text>
						</view>
						<view class="appeal-remark" v-if="item.orderAppeal.remarks">
							<text>备注：{{ item.orderAppeal.remarks }}</text>
						</view>
					</view>
				</view>
			</scroll-view>
		</view>
	</nut-action-sheet>

	<nut-notify></nut-notify>
</template>

<script>
	import dayjs from 'dayjs';
	import relativeTime from 'dayjs/plugin/relativeTime';
	import 'dayjs/locale/zh-cn';
	dayjs.extend(relativeTime);
	dayjs.locale('zh-cn');
	import {
		getCancelBefore, getAppealOrder, getDetailOrderUser, getAccept, postCancelOrder, getBeginDelivery, postCompleteOrder, postUpdateImages, getPhoneOrder
	} from '@/request/apis/order.js'
	import {
		useNotify
	} from 'nutui-uniapp/composables';
	import {
		upload_url
	} from '@/request/request.js'

	export default {
		setup() {
			const notify = useNotify();
			const showPrimary = (message) => {
				notify.primary(message);
			};
			const showSuccess = (message) => {
				notify.success(message);
			};
			const showDanger = (message) => {
				notify.danger(message);
			};
			const showWarning = (message) => {
				notify.warning(message);
			};
			const hideNotify = () => {
				notify.hide();
			};
			return {
				showPrimary,
				showSuccess,
				showDanger,
				showWarning,
				hideNotify
			};
		},
		data() {
			return {
				showOrderProgressPopup: false,
				visible1: false,
				appealList: [],
				config: {},
				showImagePopup: false,
				showFilePopup: false,
				showCompletionPopup: false,
				showCompletionImagePopup: false,
				btnCompleteLoading: false,
				btnUpdateImagesLoading: false,
				headers: {
					Authorization: 'Bearer ' + uni.getStorageSync("token"),
					'Content-Type': 'multipart/form-data',
				},
				ossList: [],
				uploadUrl: upload_url,
				uploaderData: {
					type: 3,
					name: ''
				},
				defaultImageList: [],
				defaultCompletionImageList: [],
				defaultSuppleImageList: [],
				agreeProviderItems: 0,
				rememberProviderItems: 0,
				skeletonLoading: true,
				cancelForm: {
					orderId: null,
					cancelReason: null
				},
				visibleCancelDialog: false,
				visibleAcceptDialog: false,
				userInfo: {
					userWx: {}
				},
				order: {
					attachFiles: [],
					attachImages: [],
					completionImages: [],
					avatarProvider: null,
					nicknameProvider: null,
					orderMain: {
						startAddress: null,
						endAddress: null,
					},
					orderPayment: {},
					progress: {},
				},
				countdownStart: Date.now(),
				countdownEnd: Date.now() + 10 * 1000,
				cancelBeforeText: '',
				orderSteps: [],
				currCommunity: null,
			}
		},
		computed: {
			statusClass() {
				const status = this.order.orderMain.status;
				if (status == 1) return 'status-waiting';
				if (status == 2) return 'status-ready';
				if (status == 3) return 'status-delivering';
				if (status == 4) return 'status-delivered';
				if (status == 10) return 'status-done';
				return 'status-cancel';
			},
			statusDesc() {
				const status = this.order.orderMain.status;
				if (status == 1) return '订单即将自动取消，请及时处理';
				if (status == 2) return this.order.orderMain.isTimed == 1 ? `指定 ${this.order.orderMain.specifiedTime} 配送` : '用户要求尽快配送';
				if (status == 3) return '请按时完成配送';
				if (status == 4) return '等待用户确认送达';
				if (status == 10) return '订单已完成，辛苦了';
				if (status == 5) return '订单已取消';
				if (status == 11) return '订单已关闭';
				return '';
			},
			showActionBar() {
				const status = this.order.orderMain.status;
				return [1, 2, 3, 4, 10, 11].includes(status);
			}
		},
		onLoad(options) {
			this.skeletonLoading = true;
			const checkOperationStatus = setInterval(() => {
				if (this.$store.state.appLaunch) {
					this.initData();
					this.getDetail(options.orderId);
					clearInterval(checkOperationStatus);
				}
			}, 100);
		},
		onPullDownRefresh() {
			this.getDetail(this.order.orderMain.id);
		},
		methods: {
			toAgreement() {
				uni.navigateTo({
					url: "/pages/API/user/setting/agreement/agreement"
				});
			},
			openLocation(address) {
				uni.openLocation({
					latitude: parseFloat(address.lat),
					longitude: parseFloat(address.lon),
					name: address.title,
					address: address.detail,
					scale: 18,
				});
			},
			cancelBefore() {
				getCancelBefore(this.order.orderMain.id).then(res => {
					this.cancelBeforeText = res.data;
					this.visibleCancelDialog = true;
				});
			},
			toChat() {
				const SUBSCRIBE_ID = 'nFzHoJjaKP8W6jdiFZkXsX6Z2A1u6O1F7wGrNAUpBlY';
				let that = this;
				if (wx.requestSubscribeMessage) {
					wx.requestSubscribeMessage({
						tmplIds: [SUBSCRIBE_ID],
						complete() {
							uni.navigateTo({
								url: "/pages/API/chat/chat?orderId=" + that.order.orderMain.id
							});
						}
					});
				} else {
					uni.navigateTo({
						url: "/pages/API/chat/chat?orderId=" + that.order.orderMain.id
					});
				}
			},
			viewFile(item) {
				uni.downloadFile({
					url: item.fileUrl,
					success: function(res) {
						uni.openDocument({
							filePath: res.tempFilePath,
							showMenu: true,
						});
					},
					fail(err) {
						uni.showToast({
							title: '下载失败',
							icon: 'none',
							duration: 3000
						});
					}
				});
			},
			previewImage(index) {
				let imageList = this.order.attachImages.map(item => item.fileUrl);
				uni.previewImage({
					current: index,
					urls: imageList
				});
			},
			previewAppealedImage(index, index1) {
				let images = this.appealList[index].imageUrls;
				uni.previewImage({
					current: index1,
					urls: images
				});
			},
			showActionProcess() {
				uni.showLoading();
				getAppealOrder(this.order.orderMain.id).then(res => {
					this.appealList = res.data;
					this.visible1 = true;
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					uni.hideLoading();
				});
			},
			getPhone() {
				uni.showLoading();
				getPhoneOrder(this.order.orderMain.id).then(res => {
					uni.makePhoneCall({
						phoneNumber: res.data.phone
					});
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					uni.hideLoading();
				});
			},
			updateImages() {
				this.btnUpdateImagesLoading = true;
				if (this.ossList.length == 0) {
					this.showWarning("凭证不可为空");
					this.btnUpdateImagesLoading = false;
					return;
				}
				let form = {
					orderId: this.order.orderMain.id,
					completionImages: this.ossList
				};
				postUpdateImages(form).then(res => {
					this.showCompletionImagePopup = false;
					this.showSuccess("补充成功");
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					this.btnUpdateImagesLoading = false;
					this.getDetail(this.order.orderMain.id);
				});
			},
			completeOrder() {
				if (this.ossList.length == 0) {
					this.showWarning("请先上传凭证");
					return;
				}
				let form = {
					orderId: this.order.orderMain.id,
					completionImages: this.ossList
				};
				this.btnCompleteLoading = true;
				postCompleteOrder(form).then(res => {
					this.showCompletionPopup = false;
					this.showSuccess("已提交完成");
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					this.btnCompleteLoading = false;
					this.getDetail(this.order.orderMain.id);
				});
			},
			imageClick(file) {
				file = file.fileItem;
				let imgsArray = [];
				imgsArray[0] = file.url;
				uni.previewImage({
					current: 0,
					urls: imgsArray
				});
			},
			oversize(files) {
				this.showWarning('文件大小超出5MB');
			},
			uploadDelete(e) {
				let index = e.index;
				this.ossList.splice(index, 1);
			},
			uploadSuccess(e) {
				let data = e.data.data;
				data = JSON.parse(data);
				let ossId = data.data.ossId;
				this.ossList.push(ossId);
			},
			beginDelivery() {
				uni.showLoading();
				getBeginDelivery(this.order.orderMain.id).then(res => {
					this.showSuccess("订单配送中");
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					uni.hideLoading();
					this.getDetail(this.order.orderMain.id);
				});
			},
			copyOrderId(id) {
				uni.setClipboardData({
					data: id,
					success: function() {
						uni.showToast({
							title: '复制成功',
							icon: 'none'
						});
					}
				});
			},
			acceptSubmit() {
				if (this.agreeProviderItems == 0) {
					this.showWarning("请先同意服务协议");
					this.rememberProviderItems = 0;
					return;
				}
				uni.setStorageSync("rememberProviderItems", this.rememberProviderItems);
				uni.setStorageSync("agreeProviderItems", this.agreeProviderItems);
				getAccept(this.order.orderMain.id).then(res => {
					this.showSuccess("接单成功");
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					this.getDetail(this.order.orderMain.id);
				});
			},
			acceptOrderBefore() {
				if (this.rememberProviderItems == 1) {
					this.acceptSubmit();
				} else {
					this.visibleAcceptDialog = true;
				}
			},
			initData() {
				let rememberProviderItems = uni.getStorageSync("rememberProviderItems");
				if (rememberProviderItems == '') this.rememberProviderItems = 0;
				else this.rememberProviderItems = 1;
				this.config = this.$store.state.config;
				this.currCommunity = this.$store.state.currCommunity;
			},
			getDetail(id) {
				let that = this;
				getDetailOrderUser(id).then(res => {
					let data = res.data;
					let status = data.orderMain.status;
					if (status == 0) data.orderMain.statusText = '待支付';
					if (status == 1) data.orderMain.statusText = '待接单';
					if (status == 2) data.orderMain.statusText = '待配送';
					if (status == 3) data.orderMain.statusText = '配送中';
					if (status == 4) data.orderMain.statusText = '已送达';
					if (status == 5) data.orderMain.statusText = '已取消';
					if (status == 10) data.orderMain.statusText = '已完成';
					if (status == 11) data.orderMain.statusText = '已关闭';
					let serviceType = data.orderMain.serviceType;
					if (serviceType == 0) data.orderMain.serviceTypeText = '帮取送';
					if (serviceType == 1) data.orderMain.serviceTypeText = '帮买';
					if (serviceType == 2) data.orderMain.serviceTypeText = '万能帮';
					data.orderMain.typeText = data.orderMain.serviceTypeText + '-' + data.orderMain.tag;

					let attachFiles = data.attachFiles;
					for (var i = 0; i < attachFiles.length; i++) {
						attachFiles[i].fileSize = this.formatBytes(attachFiles[i].fileSize);
						attachFiles[i].icon = that.getFileIcon(attachFiles[i].fileType);
					}
					data.attachFiles = attachFiles;
					if (data.orderMain.status == 1) {
						const createTimestamp = dayjs(data.orderMain.createTime, "YYYY-MM-DD HH:mm:ss").valueOf();
						const nowstamp = dayjs(Date.now(), "YYYY-MM-DD HH:mm:ss").valueOf();
						const stamp = data.orderMain.autoCancelTtl * 1000 + 2000 - (nowstamp - createTimestamp);
						this.countdownEnd = Date.now() + stamp;
					}
					if (data.completionImages.length != 0) {
						let tmpList = this.convertCompletionImages(data.completionImages);
						this.defaultCompletionImageList = tmpList;
					}
					data.moneyReward = this.calculateProviderProfit(data.orderMain.totalAmount);

					this.order = data;
					this.skeletonLoading = false;
					uni.stopPullDownRefresh();
					this.buildTimeLine();
				}).catch(err => {
					this.showDanger(err);
				}).finally(() => {
					this.ossList = [];
					this.defaultSuppleImageList = [];
					uni.stopPullDownRefresh();
				});
			},
			formatTime(time) {
				if (!time) return '';
				return dayjs(time).format('MM月DD日 HH:mm');
			},
			buildTimeLine() {
				let orderMain = this.order.orderMain;
				let orderProgress = this.order.progress;
				let orderPayment = this.order.orderPayment;

				let times = [{
						time: orderMain.createTime,
						description: "订单已提交"
					},
					{
						time: orderPayment.paymentTime,
						description: "支付成功"
					},
					{
						time: orderPayment.refundPendingTime,
						description: "开始退款"
					},
					{
						time: orderPayment.refundTime,
						description: "退款已到账"
					},
					{
						time: orderProgress.acceptedTime,
						description: "服务者已接单"
					},
					{
						time: orderProgress.deliveringTime,
						description: "配送中"
					},
					{
						time: orderProgress.deliveredTime,
						description: "订单已送达"
					},
					{
						time: orderProgress.completedTime,
						description: "订单已完成"
					},
					{
						time: orderProgress.cancelTime,
						description: "订单已取消"
					},
				];
				this.orderSteps = times
					.filter(item => item.time)
					.sort((a, b) => new Date(b.time.replace(/-/g, '/')) - new Date(a.time.replace(/-/g, '/')));
			},
			calculateProviderProfit(price) {
				let community = this.currCommunity || uni.getStorageSync('currentCommunity');
				if (!community || !price) return '0.00';
				let profitPlat = parseFloat(community.profitPlat) || 0;
				let profit = (100 - profitPlat) / 100;
				return (price * profit).toFixed(2);
			},
			getFileIcon(extension) {
				const fileTypes = {
					documents: {
						extensions: ['pdf'],
						icon: 'pdf-icon.png'
					},
					word: {
						extensions: ['doc', 'docx'],
						icon: 'word-icon.png'
					},
					excel: {
						extensions: ['xls', 'xlsx'],
						icon: 'excel-icon.png'
					},
					powerpoint: {
						extensions: ['ppt', 'pptx'],
						icon: 'ppt-icon.png'
					},
					unknown: {
						extensions: [],
						icon: 'unknown-icon.png'
					},
				};
				for (let category in fileTypes) {
					if (fileTypes[category].extensions.includes(extension)) {
						return fileTypes[category].icon;
					}
				}
				return fileTypes.unknown.icon;
			},
			formatBytes(bytes, decimals = 2) {
				if (bytes === 0) return '0 B';
				const k = 1024;
				const dm = decimals < 0 ? 0 : decimals;
				const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
				const i = Math.floor(Math.log(bytes) / Math.log(k));
				return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i];
			},
			convertCompletionImages(data) {
				let tmpList = [];
				for (var i = 0; i < data.length; i++) {
					let tmpData = {};
					tmpData.uid = data[i].id;
					tmpData.name = data[i].fileName;
					tmpData.url = data[i].fileUrl;
					tmpData.type = 'image';
					tmpData.status = 'success';
					tmpList.push(tmpData);
				}
				return tmpList;
			},
		}
	}
</script>

<style scoped>
	.page-container {
		min-height: 100vh;
		background-color: #f5f7fa;
		padding-bottom: constant(safe-area-inset-bottom);
		padding-bottom: env(safe-area-inset-bottom);
	}

	/* 状态头 */
	.status-header {
		display: flex;
		align-items: center;
		padding: 20px 16px;
		padding-top: calc(20px + constant(safe-area-inset-top));
		padding-top: calc(20px + env(safe-area-inset-top));
		color: #fff;
	}

	.status-header.status-waiting {
		background: linear-gradient(135deg, #ff9800 0%, #ff5722 100%);
	}

	.status-header.status-ready {
		background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
	}

	.status-header.status-delivering {
		background: linear-gradient(135deg, #9c27b0 0%, #7b1fa2 100%);
	}

	.status-header.status-delivered {
		background: linear-gradient(135deg, #00bcd4 0%, #0097a7 100%);
	}

	.status-header.status-done {
		background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
	}

	.status-header.status-cancel {
		background: linear-gradient(135deg, #9e9e9e 0%, #616161 100%);
	}

	.status-icon {
		width: 48px;
		height: 48px;
		margin-right: 12px;
	}

	.status-icon image {
		width: 100%;
		height: 100%;
	}

	.status-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.status-title {
		font-size: 20px;
		font-weight: bold;
	}

	.status-desc {
		font-size: 13px;
		opacity: 0.9;
		margin-top: 4px;
	}

	.countdown-box {
		background: rgba(255, 255, 255, 0.2);
		padding: 6px 12px;
		border-radius: 20px;
		font-size: 16px;
		font-weight: bold;
		font-family: monospace;
	}

	/* 收益卡片 */
	.reward-card {
		margin: -20px 16px 12px;
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
		position: relative;
		z-index: 1;
	}

	.reward-main {
		display: flex;
		justify-content: space-between;
		align-items: baseline;
		margin-bottom: 8px;
	}

	.reward-label {
		font-size: 14px;
		color: #666;
	}

	.reward-value {
		font-size: 28px;
		font-weight: bold;
		color: #ff5722;
	}

	.reward-detail {
		display: flex;
		gap: 8px;
		font-size: 12px;
		color: #999;
	}

	.reward-split {
		color: #ddd;
	}

	/* 用户卡片 */
	.user-card {
		margin: 12px 16px;
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		display: flex;
		align-items: center;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
	}

	.user-avatar {
		width: 44px;
		height: 44px;
		border-radius: 50%;
		margin-right: 12px;
	}

	.user-info {
		flex: 1;
		display: flex;
		flex-direction: column;
	}

	.user-name {
		font-size: 16px;
		font-weight: 500;
		color: #333;
	}

	.user-tag {
		font-size: 12px;
		color: #999;
		margin-top: 2px;
	}

	.user-actions {
		display: flex;
		gap: 12px;
	}

	.action-btn {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 4px;
		padding: 8px 12px;
		background: #f5f7fa;
		border-radius: 8px;
	}

	.action-btn image {
		width: 20px;
		height: 20px;
	}

	.action-btn text {
		font-size: 11px;
		color: #666;
	}

	/* 地址卡片 */
	.address-card {
		margin: 12px 16px;
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
	}

	.address-item {
		display: flex;
		align-items: flex-start;
		gap: 12px;
	}

	.address-dot {
		width: 12px;
		height: 12px;
		border-radius: 50%;
		margin-top: 4px;
		flex-shrink: 0;
	}

	.address-dot.start {
		background: #4caf50;
	}

	.address-dot.end {
		background: #ff5722;
	}

	.address-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 2px;
	}

	.address-title {
		font-size: 15px;
		font-weight: 500;
		color: #333;
	}

	.address-detail {
		font-size: 13px;
		color: #666;
	}

	.address-contact {
		font-size: 12px;
		color: #999;
		margin-top: 2px;
	}

	.address-nav {
		width: 32px;
		height: 32px;
		padding: 6px;
		background: #e3f2fd;
		border-radius: 8px;
		flex-shrink: 0;
	}

	.address-divider {
		display: flex;
		align-items: center;
		padding: 8px 0;
		padding-left: 6px;
	}

	.divider-line {
		width: 1px;
		height: 24px;
		background: #e0e0e0;
		margin-left: 5px;
	}

	.divider-arrow {
		width: 16px;
		height: 16px;
		margin-left: -8px;
		background: #fff;
	}

	/* 详情卡片 */
	.detail-card {
		margin: 12px 16px;
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
	}

	.detail-title {
		font-size: 15px;
		font-weight: 500;
		color: #333;
		margin-bottom: 12px;
	}

	.detail-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 8px 0;
		border-bottom: 1px solid #f5f5f5;
	}

	.detail-row:last-child {
		border-bottom: none;
	}

	.detail-label {
		font-size: 14px;
		color: #666;
	}

	.detail-value {
		font-size: 14px;
		color: #333;
		text-align: right;
	}

	.detail-value.highlight {
		color: #ff5722;
		font-weight: 500;
	}

	.copy-box {
		display: flex;
		align-items: center;
		gap: 4px;
	}

	.copy-box image {
		width: 14px;
		height: 14px;
	}

	.detail-remark {
		margin-top: 12px;
		padding: 12px;
		background: #fff8e1;
		border-radius: 8px;
	}

	.remark-label {
		font-size: 12px;
		color: #ff8f00;
		display: block;
		margin-bottom: 4px;
	}

	.remark-content {
		font-size: 14px;
		color: #333;
		line-height: 1.5;
	}

	.detail-attachments {
		margin-top: 12px;
	}

	.attach-row {
		display: flex;
		align-items: center;
		gap: 8px;
		padding: 10px 0;
		border-bottom: 1px solid #f5f5f5;
	}

	.attach-row image {
		width: 20px;
		height: 20px;
	}

	.attach-row text {
		flex: 1;
		font-size: 14px;
		color: #333;
	}

	/* 时间线预览 */
	.timeline-card {
		margin: 12px 16px;
		background: #fff;
		border-radius: 12px;
		padding: 16px;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
	}

	.timeline-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12px;
		font-size: 15px;
		font-weight: 500;
		color: #333;
	}

	.timeline-preview {
		display: flex;
		align-items: center;
	}

	.timeline-step {
		display: flex;
		align-items: center;
		gap: 12px;
	}

	.timeline-dot {
		width: 10px;
		height: 10px;
		border-radius: 50%;
		background: #4caf50;
	}

	.timeline-content {
		display: flex;
		flex-direction: column;
	}

	.timeline-status {
		font-size: 14px;
		color: #333;
	}

	.timeline-time {
		font-size: 12px;
		color: #999;
		margin-top: 2px;
	}

	/* 底部操作栏 */
	.bottom-action-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background: #fff;
		padding: 12px 16px;
		padding-bottom: calc(12px + constant(safe-area-inset-bottom));
		padding-bottom: calc(12px + env(safe-area-inset-bottom));
		display: flex;
		gap: 12px;
		box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.06);
		z-index: 100;
	}

	.action-btn-large {
		flex: 1;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 6px;
		padding: 14px 0;
		border-radius: 10px;
		font-size: 16px;
		font-weight: 500;
	}

	.action-btn-large image {
		width: 20px;
		height: 20px;
	}

	.action-btn-large.primary {
		background: linear-gradient(135deg, #2196f3 0%, #1976d2 100%);
		color: #fff;
	}

	.action-btn-large.success {
		background: linear-gradient(135deg, #4caf50 0%, #388e3c 100%);
		color: #fff;
	}

	.action-btn-large.warning {
		background: linear-gradient(135deg, #ff9800 0%, #f57c00 100%);
		color: #fff;
	}

	.action-btn-large.secondary {
		background: #f5f5f5;
		color: #666;
	}

	/* 弹窗样式 */
	.popup-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 16px;
		border-bottom: 1px solid #f5f5f5;
		font-size: 16px;
		font-weight: 500;
	}

	.popup-subtitle {
		font-size: 12px;
		color: #999;
		font-weight: normal;
		margin-left: 8px;
	}

	.popup-content {
		padding: 16px;
		max-height: 60vh;
		overflow-y: auto;
	}

	.image-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 8px;
	}

	.image-grid image {
		width: 100%;
		height: 100px;
		border-radius: 8px;
	}

	.file-list {
		display: flex;
		flex-direction: column;
		gap: 8px;
	}

	.file-item {
		display: flex;
		align-items: center;
		gap: 12px;
		padding: 12px;
		background: #f5f7fa;
		border-radius: 8px;
	}

	.file-item image {
		width: 40px;
		height: 40px;
	}

	.file-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 2px;
	}

	.file-name {
		font-size: 14px;
		color: #333;
	}

	.file-size {
		font-size: 12px;
		color: #999;
	}

	/* 订单跟踪 */
	.tracking-list {
		display: flex;
		flex-direction: column;
		padding-left: 8px;
	}

	.tracking-item {
		display: flex;
		gap: 12px;
		position: relative;
		padding-bottom: 20px;
	}

	.tracking-line {
		position: absolute;
		left: 5px;
		top: 16px;
		bottom: 0;
		width: 1px;
		background: #e0e0e0;
	}

	.tracking-dot {
		width: 10px;
		height: 10px;
		border-radius: 50%;
		z-index: 1;
		flex-shrink: 0;
		margin-top: 3px;
	}

	.dot-active {
		width: 100%;
		height: 100%;
		background: #4caf50;
		border-radius: 50%;
	}

	.dot-inactive {
		width: 100%;
		height: 100%;
		background: #bdbdbd;
		border-radius: 50%;
	}

	.tracking-content {
		display: flex;
		flex-direction: column;
		gap: 2px;
	}

	.tracking-status {
		font-size: 14px;
		color: #333;
	}

	.tracking-time {
		font-size: 12px;
		color: #999;
	}

	/* 申诉记录 */
	.appeal-item {
		margin-bottom: 12px;
		background: #f5f7fa;
		border-radius: 8px;
		overflow: hidden;
	}

	.appeal-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 12px 16px;
		background: #fff;
		border-bottom: 1px solid #f0f0f0;
	}

	.appeal-status {
		font-size: 14px;
		font-weight: 500;
	}

	.appeal-status.status-1 {
		color: #4caf50;
	}

	.appeal-status.status-0 {
		color: #f44336;
	}

	.appeal-status.status-2 {
		color: #ff9800;
	}

	.appeal-time {
		font-size: 12px;
		color: #999;
	}

	.appeal-body {
		padding: 12px 16px;
	}

	.appeal-row {
		display: flex;
		padding: 6px 0;
	}

	.appeal-label {
		width: 80px;
		font-size: 13px;
		color: #999;
		flex-shrink: 0;
	}

	.appeal-value {
		flex: 1;
		font-size: 13px;
		color: #333;
	}

	.appeal-images {
		display: flex;
		gap: 8px;
		flex-wrap: wrap;
		margin: 8px 0;
	}

	.appeal-images image {
		width: 80px;
		height: 80px;
		border-radius: 6px;
	}

	.appeal-remark {
		margin-top: 8px;
		padding: 8px;
		background: #ffebee;
		border-radius: 6px;
		font-size: 13px;
		color: #c62828;
	}

	/* 适配 NutUI uploader */
	:deep(.nut-uploader) {
		justify-content: flex-start;
	}

	:deep(.nut-uploader__upload) {
		margin: 0 8px 8px 0;
	}
</style>