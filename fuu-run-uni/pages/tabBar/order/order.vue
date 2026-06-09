<template>
	<view class="page-bg">
		<!-- 顶部标题栏 -->
		<view class="page-header">
			<text class="header-title">订单大厅</text>
		</view>

		<!-- Tab 切换 -->
		<view class="tab-wrapper">
			<view
				v-for="(tab, index) in tabs"
				:key="index"
				class="tab-item"
				:class="{ active: tabValue === index }"
				@click="switchTab(index)"
			>
				<text class="tab-text">{{ tab }}</text>
				<view class="tab-bottom-line" v-if="tabValue === index"></view>
			</view>
		</view>

		<!-- 状态筛选（仅我的发布/我的接单显示） -->
		<view class="filter-bar" v-if="tabValue >= 2">
			<scroll-view scroll-x class="filter-scroll" show-scrollbar="false">
				<view
					v-for="(filter, idx) in statusFilters"
					:key="idx"
					class="filter-chip"
					:class="{ active: statusFilterIndex === idx }"
					@click="switchStatusFilter(idx)"
				>
					{{ filter.name }}
				</view>
			</scroll-view>
		</view>

		<!-- 订单列表 -->
		<view class="list-wrapper">
			<!-- 骨架屏 -->
			<view v-show="skeletonLoading">
				<view v-for="i in 4" :key="i" class="skeleton-card">
					<view class="sk-header">
						<view class="sk-tag"></view>
						<view class="sk-status"></view>
					</view>
					<view class="sk-line"></view>
					<view class="sk-line short"></view>
					<view class="sk-footer">
						<view class="sk-time"></view>
						<view class="sk-btn"></view>
					</view>
				</view>
			</view>

			<!-- 空状态 -->
			<view v-show="!skeletonLoading && rows.length === 0" class="empty-box">
				<nut-empty :description="emptyText"></nut-empty>
			</view>

			<!-- 订单卡片 -->
			<view
				v-for="(item, index) in rows"
				:key="index"
				class="order-card"
				@click="toDetail(item)"
			>
				<!-- 头部标签 -->
				<view class="card-top">
					<view class="tag-box">
						<text class="type-tag" :class="'type-' + item.serviceType">{{ item.serviceTypeText }}</text>
						<text class="sub-tag">{{ item.tag }}</text>
					</view>
					<text class="status-text" :class="'status-' + item.status">{{ item.statusText }}</text>
				</view>

				<!-- 地址 -->
				<view class="card-addr">
					<view class="addr-row" v-if="item.startAddress">
						<image class="addr-icon" src="/static/icons/start.png" mode="aspectFit" />
						<text class="addr-text">{{ item.startAddress.title }} {{ item.startAddress.detail }}</text>
					</view>
					<view class="addr-row" v-if="item.endAddress">
						<image class="addr-icon" src="/static/icons/end.png" mode="aspectFit" />
						<text class="addr-text">{{ item.endAddress.title }} {{ item.endAddress.detail }}</text>
					</view>
				</view>

				<!-- 备注 -->
				<view class="card-remark" v-if="item.detail">
					<text>{{ item.detail }}</text>
				</view>

				<!-- 底部 -->
				<view class="card-bottom">
					<text class="time-text">{{ item.timeAgo }}</text>
					<view class="right-box">
						<text class="price">￥{{ item.totalAmount }}</text>
						<view class="btn" :class="getBtnClass(item)">{{ getBtnText(item) }}</view>
					</view>
				</view>
			</view>

			<!-- 到底提示 -->
			<view v-show="!hasMore && total > 0 && !skeletonLoading" class="no-more">
				<nut-divider dashed>到底啦~</nut-divider>
			</view>
		</view>

		<nut-safe-area position="bottom" />
	</view>
</template>

<script>
	import dayjs from 'dayjs';
	import relativeTime from 'dayjs/plugin/relativeTime';
	import 'dayjs/locale/zh-cn';
	dayjs.extend(relativeTime);
	dayjs.locale('zh-cn');
	import { getListOrderHall, getListOrderUser } from "@/request/apis/order.js"

	export default {
		data() {
			return {
				tabs: ['全部订单', '待接单', '我的发布', '我的接单'],
				tabValue: 0,
				statusFilters: [
					{ name: '全部', value: null },
					{ name: '待支付', value: 0 },
					{ name: '待接单', value: 1 },
					{ name: '待配送', value: 2 },
					{ name: '配送中', value: 3 },
					{ name: '已送达', value: 4 },
					{ name: '已取消', value: 5 },
					{ name: '已完成', value: 10 }
				],
				statusFilterIndex: 0,
				skeletonLoading: true,
				currCommunity: null,
				queryParams: {
					communityId: null,
					status: null,
					pageSize: 20,
					pageNum: 1
				},
				userParams: {
					communityId: null,
					status: null,
					orderOrTake: 0,
					pageSize: 20,
					pageNum: 1
				},
				rows: [],
				total: 0,
				hasMore: true
			}
		},
		computed: {
			emptyText() {
				const texts = ['暂无订单', '暂时没有待接订单', '你还没有发布过订单', '你还没有接过订单'];
				return texts[this.tabValue] || '暂无数据';
			}
		},
		onLoad() {
			this.skeletonLoading = true;
			this.initData();
			this.getList();
		},
		onShow() {
			if (this.$store.state.needRefreshOrderList) {
				this.resizePage();
				this.getList();
				this.$store.commit('setNeedRefreshOrderList', false);
			}
		},
		onReachBottom() {
			if (this.hasMore) this.getList();
		},
		onPullDownRefresh() {
			this.skeletonLoading = true;
			this.resizePage();
			this.getList();
		},
		methods: {
			switchTab(index) {
				if (this.tabValue === index) return;
				this.tabValue = index;
				this.statusFilterIndex = 0;
				this.resizePage();
				this.skeletonLoading = true;
				this.getList();
			},
			switchStatusFilter(idx) {
				if (this.statusFilterIndex === idx) return;
				this.statusFilterIndex = idx;
				this.userParams.status = this.statusFilters[idx].value;
				this.resizePage();
				this.skeletonLoading = true;
				this.getList();
			},
			getBtnClass(item) {
				if (this.tabValue === 0 || this.tabValue === 1) return 'btn-primary';
				const s = item.status;
				if (s === 2) return 'btn-primary';
				if (s === 3) return 'btn-success';
				if (s === 4) return 'btn-info';
				return 'btn-gray';
			},
			getBtnText(item) {
				if (this.tabValue === 0 || this.tabValue === 1) return '抢单';
				const map = { 2: '去配送', 3: '去完成', 4: '已送达', 10: '已完成', 5: '已取消' };
				return map[item.status] || '查看';
			},
			toDetail(item) {
				uni.navigateTo({
					url: "/pages/API/order/provider/provider?orderId=" + item.id
				});
			},
			initData() {
				this.currCommunity = this.$store.state.currCommunity;
				const cid = this.currCommunity ? this.currCommunity.id : null;
				this.queryParams.communityId = cid;
				this.userParams.communityId = cid;
			},
			resizePage() {
				this.queryParams.pageNum = 1;
				this.queryParams.pageSize = 20;
				this.userParams.pageNum = 1;
				this.userParams.pageSize = 20;
				this.rows = [];
				this.total = 0;
				this.hasMore = true;
			},
			getList() {
				if (this.tabValue >= 2) {
					this.userParams.orderOrTake = this.tabValue === 2 ? 0 : 1;
					this.getUserList();
				} else {
					this.queryParams.status = this.tabValue === 1 ? 1 : null;
					this.getHallList();
				}
			},
			getHallList() {
				getListOrderHall(this.queryParams).then(res => {
					this.processData(res);
					this.queryParams.pageNum++;
				}).catch(err => {
					uni.showToast({ title: err, icon: "none", duration: 3000 });
				});
			},
			getUserList() {
				getListOrderUser(this.userParams).then(res => {
					this.processData(res);
					this.userParams.pageNum++;
				}).catch(err => {
					uni.showToast({ title: err, icon: "none", duration: 3000 });
				});
			},
			processData(res) {
				let data = res.rows || [];
				for (let i = 0; i < data.length; i++) {
					data[i].timeAgo = dayjs(data[i].createTime).fromNow();
					const typeMap = { 0: '帮取送', 1: '帮买', 2: '万能帮' };
					data[i].serviceTypeText = typeMap[data[i].serviceType] || '其他';
					const statusMap = {
						0: '待支付', 1: '待接单', 2: '待配送', 3: '配送中',
						4: '已送达', 5: '已取消', 10: '已完成', 11: '已关闭'
					};
					data[i].statusText = statusMap[data[i].status] || '未知';
				}
				this.total = res.total || 0;
				this.rows.push(...data);
				this.hasMore = data.length > 0;
				this.skeletonLoading = false;
				uni.stopPullDownRefresh();
			}
		}
	}
</script>

<style>
	.page-bg {
		min-height: 100vh;
		background-color: #f8f8f8;
	}

	/* 页面标题 */
	.page-header {
		padding: 12px 16px 8px;
		background: #fff;
	}

	.header-title {
		font-size: 18px;
		font-weight: 600;
		color: #333;
	}

	/* Tab 栏 */
	.tab-wrapper {
		display: flex;
		background: #fff;
		padding: 0 16px;
		border-bottom: 1px solid #f0f0f0;
	}

	.tab-item {
		position: relative;
		padding: 12px 0;
		margin-right: 24px;
		cursor: pointer;
	}

	.tab-text {
		font-size: 15px;
		color: #666;
	}

	.tab-item.active .tab-text {
		color: #2196f3;
		font-weight: 500;
	}

	.tab-bottom-line {
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 20px;
		height: 3px;
		background: #2196f3;
		border-radius: 2px;
	}

	/* 筛选栏 */
	.filter-bar {
		background: #fff;
		padding: 8px 16px;
		border-bottom: 1px solid #f0f0f0;
	}

	.filter-scroll {
		white-space: nowrap;
	}

	.filter-chip {
		display: inline-block;
		padding: 6px 16px;
		margin-right: 8px;
		background: #f5f5f5;
		border-radius: 16px;
		font-size: 13px;
		color: #666;
		border: 1px solid transparent;
	}

	.filter-chip.active {
		background: #e3f2fd;
		color: #2196f3;
		border-color: #2196f3;
	}

	/* 列表区域 */
	.list-wrapper {
		padding: 8px 12px;
	}

	/* 骨架屏 */
	.skeleton-card {
		background: #fff;
		border-radius: 8px;
		padding: 16px;
		margin-bottom: 8px;
	}

	.sk-header {
		display: flex;
		justify-content: space-between;
		margin-bottom: 12px;
	}

	.sk-tag {
		width: 60px;
		height: 20px;
		background: #f0f0f0;
		border-radius: 4px;
	}

	.sk-status {
		width: 50px;
		height: 20px;
		background: #f0f0f0;
		border-radius: 4px;
	}

	.sk-line {
		width: 100%;
		height: 16px;
		background: #f0f0f0;
		border-radius: 4px;
		margin-bottom: 8px;
	}

	.sk-line.short {
		width: 70%;
	}

	.sk-footer {
		display: flex;
		justify-content: space-between;
		margin-top: 12px;
	}

	.sk-time {
		width: 80px;
		height: 16px;
		background: #f0f0f0;
		border-radius: 4px;
	}

	.sk-btn {
		width: 60px;
		height: 28px;
		background: #f0f0f0;
		border-radius: 14px;
	}

	/* 空状态 */
	.empty-box {
		padding: 60px 0;
	}

	/* 订单卡片 */
	.order-card {
		background: #fff;
		border-radius: 8px;
		padding: 14px 16px;
		margin-bottom: 8px;
	}

	.card-top {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 10px;
	}

	.tag-box {
		display: flex;
		gap: 6px;
		align-items: center;
	}

	.type-tag {
		padding: 2px 8px;
		border-radius: 4px;
		font-size: 12px;
		font-weight: 500;
	}

	.type-tag.type-0 {
		background: #e3f2fd;
		color: #1976d2;
	}

	.type-tag.type-1 {
		background: #fff3e0;
		color: #e65100;
	}

	.type-tag.type-2 {
		background: #f3e5f5;
		color: #7b1fa2;
	}

	.sub-tag {
		font-size: 13px;
		color: #666;
	}

	.status-text {
		font-size: 13px;
		font-weight: 500;
	}

	.status-text.status-0 { color: #ff9800; }
	.status-text.status-1 { color: #ff5722; }
	.status-text.status-2 { color: #2196f3; }
	.status-text.status-3 { color: #9c27b0; }
	.status-text.status-4 { color: #00bcd4; }
	.status-text.status-5 { color: #999; }
	.status-text.status-10 { color: #4caf50; }
	.status-text.status-11 { color: #999; }

	/* 地址 */
	.card-addr {
		padding: 8px 0;
		border-top: 1px solid #f5f5f5;
		border-bottom: 1px solid #f5f5f5;
	}

	.addr-row {
		display: flex;
		align-items: center;
		gap: 6px;
		padding: 3px 0;
	}

	.addr-icon {
		width: 14px;
		height: 14px;
		flex-shrink: 0;
	}

	.addr-text {
		font-size: 14px;
		color: #333;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	/* 备注 */
	.card-remark {
		padding: 8px 0;
		font-size: 13px;
		color: #666;
		border-bottom: 1px solid #f5f5f5;
	}

	.card-remark text {
		display: -webkit-box;
		-webkit-line-clamp: 1;
		-webkit-box-orient: vertical;
		overflow: hidden;
	}

	/* 底部 */
	.card-bottom {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding-top: 10px;
	}

	.time-text {
		font-size: 12px;
		color: #999;
	}

	.right-box {
		display: flex;
		align-items: center;
		gap: 10px;
	}

	.price {
		font-size: 16px;
		font-weight: bold;
		color: #ff5722;
	}

	.btn {
		padding: 4px 14px;
		border-radius: 14px;
		font-size: 12px;
		font-weight: 500;
	}

	.btn-primary {
		background: #2196f3;
		color: #fff;
	}

	.btn-success {
		background: #4caf50;
		color: #fff;
	}

	.btn-info {
		background: #00bcd4;
		color: #fff;
	}

	.btn-gray {
		background: #f5f5f5;
		color: #999;
	}

	/* 到底 */
	.no-more {
		padding: 16px 0;
	}
</style>