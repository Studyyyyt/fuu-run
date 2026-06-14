<template>
  <template>
    <nut-notify></nut-notify>
  </template>
  <scroll-view scroll-y style="height: 100vh;">
    <!-- 分类 + 类型 双选择器 -->
    <div class="type-switcher-box">
      <div class="selector-label">服务分类</div>
      <!-- 从首页传入分类时，只读展示 -->
      <div v-if="categoryFromHome" class="category-readonly">
        <span class="category-tag">{{ categoryTabs.find(t => t.value === currCategory)?.label }}</span>
        <span class="category-hint">由首页决定</span>
      </div>
      <!-- 未传入时，可自由切换 -->
      <div v-else class="selector-tabs">
        <div
          v-for="(tab, idx) in categoryTabs"
          :key="idx"
          class="selector-tab"
          :class="{ active: currCategory === tab.value }"
          @click="switchCategory(tab.value)"
        >
          {{ tab.label }}
        </div>
      </div>
      <div class="selector-label" style="margin-top: 10px;">服务类型</div>
      <div class="selector-tabs">
        <div
          v-for="(tab, idx) in serviceTypeTabs"
          :key="idx"
          class="selector-tab"
          :class="{ active: submitForm.serviceType === tab.value }"
          @click="switchServiceType(tab.value)"
        >
          {{ tab.label }}
        </div>
      </div>
    </div>

    <!-- 地址区域：根据 serviceType 条件渲染 -->
    <div class="box">
      <!-- 帮取送：固定双地址 -->
      <template v-if="submitForm.serviceType === 0">
        <nut-cell
          @click="toAddAddress('start')"
          :title="formatAddressTitle(submitForm.startAddress, '起点')"
          :sub-title="formatAddressSubTitle(submitForm.startAddress)"
        >
          <template #icon>
            <image class="nut-icon" src="/static/icons/start.png"></image>
          </template>
          <template #link>
            <nut-button @tap.stop="showStartAddresses" size="mini" type="primary">地址簿</nut-button>
          </template>
        </nut-cell>
        <nut-cell
          @click="toAddAddress('end')"
          :title="formatAddressTitle(submitForm.endAddress, '终点')"
          :sub-title="formatAddressSubTitle(submitForm.endAddress)"
        >
          <template #icon>
            <image class="nut-icon" src="/static/icons/end.png"></image>
          </template>
          <template #link>
            <nut-button @tap.stop="showEndAddresses" size="mini" type="primary">地址簿</nut-button>
          </template>
        </nut-cell>
      </template>

      <!-- 帮买：nut-tabs 切换 -->
      <template v-if="submitForm.serviceType === 1">
        <nut-tabs
          animated-time="0"
          background="linear-gradient(180deg, rgb(220 240 255) 0%, rgba(255,255,255,1) 100%);"
          v-model="tabValue"
        >
          <nut-tab-pane title="指定地点">
            <nut-cell
              @click="toAddAddress('start')"
              :title="formatAddressTitle(submitForm.startAddress, '起点')"
              :sub-title="formatAddressSubTitle(submitForm.startAddress)"
            >
              <template #icon>
                <image class="nut-icon" src="/static/icons/start.png"></image>
              </template>
              <template #link>
                <nut-button @tap.stop="showStartAddresses" size="mini" type="primary">地址簿</nut-button>
              </template>
            </nut-cell>
            <nut-cell
              @click="toAddAddress('end')"
              :title="formatAddressTitle(submitForm.endAddress, '终点')"
              :sub-title="formatAddressSubTitle(submitForm.endAddress)"
            >
              <template #icon>
                <image class="nut-icon" src="/static/icons/end.png"></image>
              </template>
              <template #link>
                <nut-button @tap.stop="showEndAddresses" size="mini" type="primary">地址簿</nut-button>
              </template>
            </nut-cell>
          </nut-tab-pane>
          <nut-tab-pane title="就近购买">
            <nut-cell title="服务者将在周边合适地点购买">
              <template #icon>
                <image class="nut-icon" src="/static/icons/start.png"></image>
              </template>
            </nut-cell>
            <nut-cell
              @click="toAddAddress('end')"
              :title="formatAddressTitle(submitForm.endAddress, '终点')"
              :sub-title="formatAddressSubTitle(submitForm.endAddress)"
            >
              <template #icon>
                <image class="nut-icon" src="/static/icons/end.png"></image>
              </template>
              <template #link>
                <nut-button @tap.stop="showEndAddresses" size="mini" type="primary">地址簿</nut-button>
              </template>
            </nut-cell>
          </nut-tab-pane>
        </nut-tabs>
      </template>

      <!-- 万能：仅终点 -->
      <template v-if="submitForm.serviceType === 2">
        <nut-cell
          @click="toAddAddress('end')"
          :title="formatAddressTitle(submitForm.endAddress, '终点')"
          :sub-title="formatAddressSubTitle(submitForm.endAddress)"
        >
          <template #icon>
            <image class="nut-icon" src="/static/icons/end.png"></image>
          </template>
          <template #link>
            <nut-button @tap.stop="showEndAddresses" size="mini" type="primary">地址簿</nut-button>
          </template>
        </nut-cell>
      </template>

      <nut-cell @click="showDatePopupClick" is-link title="配送时间" :desc="specifiedTimeText"></nut-cell>
      <nut-cell @click="showGenderPopup = true" is-link title="性别限制" :desc="genderText"></nut-cell>
    </div>

    <!-- 物品信息 -->
    <div class="box">
      <nut-cell
        @click="showServiceTypePopup = true"
        is-link
        title="物品类型"
        :desc="tagDesc"
      >
        <template #icon>
          <image class="nut-icon" src="/static/icons/包裹.png"></image>
        </template>
      </nut-cell>
      <div style="position: relative;">
        <nut-textarea placeholder="请输入详细描述" v-model="submitForm.detail" limit-show max-length="100" />
        <div @click="showImagePopup = true" class="myImage">
          <nut-icon name="/static/icons/添加图片.png"></nut-icon>
          <span style="height: 100%; vertical-align: middle;">补充物品图</span>
        </div>
        <!-- 万能服务显示文件上传 -->
        <div
          v-if="submitForm.serviceType === 2"
          @click="showFilePopup = true"
          class="myImage"
          style="color: #fa4700; left: 114px;"
        >
          <nut-icon name="/static/icons/添加文件.png"></nut-icon>
          <span style="height: 100%; vertical-align: middle;">补充附件</span>
        </div>
      </div>
    </div>

    <!-- 金额信息 -->
    <div class="box">
      <nut-cell @click="showMoneyPopup = true" is-link title="追加金额" :desc="submitForm.additionalAmount">
        <template #icon>
          <image class="nut-icon" src="/static/icons/钱币.png"></image>
        </template>
      </nut-cell>
      <!-- 仅帮买显示预估价格 -->
      <nut-cell
        v-if="submitForm.serviceType === 1"
        @click="showPricePopup = true"
        is-link
        title="商品预估价格"
        :desc="submitForm.estimatedPrice"
      ></nut-cell>
    </div>

    <!-- 其他设置 -->
    <div class="box">
      <nut-cell @click="showCancelTimePopup = true" is-link title="自动取消" :desc="autoCancelText"></nut-cell>
      <nut-cell title="支付方式" desc="微信支付">
        <template #link>
          <image style="margin-left: 5px;" class="nut-icon" src="/static/icons/微信支付.png"></image>
        </template>
      </nut-cell>
    </div>

    <!-- 底部提交栏 -->
    <div class="orderBtnBox">
      <view class="boxLeft">
        <span class="boxPrice">{{ totalPrice }}</span>
        <span class="boxPrice" style="font-size: small;"> 元</span>
      </view>
      <div class="boxRight">
        <button :loading="btnSubmitLoading" type="primary" class="myBtn" @click="submitOrder">提交订单</button>
      </div>
    </div>

    <div class="box" style="height: 15%; background-color: transparent; box-shadow: none;">
      <div style="width: 100%; height: 20%;"></div>
    </div>

    <!-- 弹窗区域 -->
    <template>
      <!-- 性别选择 -->
      <nut-popup v-model:visible="showGenderPopup" position="bottom" safe-area-inset-bottom>
        <nut-picker
          :columns="genderData"
          title="性别限制"
          @cancel="showGenderPopup = false"
          @confirm="onGenderConfirm"
        ></nut-picker>
      </nut-popup>

      <!-- 时间选择 -->
      <nut-popup v-model:visible="showDatePopup" position="bottom" safe-area-inset-bottom>
        <nut-date-picker
          v-model="currentDate"
          :min-date="minDate"
          :max-date="maxDate"
          type="datetime"
          :minute-step="15"
          is-show-chinese
          @confirm="onTimedConfirm"
          ok-text="指定时间"
          @cancel="onTimedCancel"
          cancel-text="尽快配送"
        ></nut-date-picker>
      </nut-popup>

      <!-- 物品类型选择 -->
      <nut-popup v-model:visible="showServiceTypePopup" position="bottom" safe-area-inset-bottom>
        <div class="nut-picker__bar">
          <div class="nut-picker__cancel nut-picker__left nut-picker__button">取消</div>
          <div class="nut-picker__title">物品类型</div>
          <div @click="confirmTag" class="nut-picker__confirm nut-picker__right nut-picker__button">确认</div>
        </div>
        <div class="custom-content">
          <nut-tag
            v-for="(item, index) in tagList"
            :key="index"
            custom-color="#fa2400"
            @click="setActiveTag(index)"
            :plain="index === activeTagIndex ? false : true"
          >{{ item.name }}</nut-tag>

          <div v-show="tagRemark != ''" class="remark">{{ tagRemark }}</div>
          <div v-show="activeTagIndex == tagList.length - 1">
            <nut-input v-model="submitForm.tag" placeholder="其它" max-length="8" show-word-limit></nut-input>
          </div>
          <!-- 重量滑块：帮取送和帮买显示 -->
          <div v-if="submitForm.serviceType !== 2" class="range-box">
            <div style="margin-bottom: 26px;" class="remark">
              <span style="font-weight: bold; color: black;">物品重量: </span>{{ submitForm.weight }} (按实际情况填写)
            </div>
            <nut-range v-model="rangeValue" :max="20" :min="2" @change="onWeightChange" />
          </div>
        </div>
      </nut-popup>

      <!-- 图片上传 -->
      <nut-popup v-model:visible="showImagePopup" position="bottom" safe-area-inset-bottom>
        <div class="nut-picker__bar">
          <div class="nut-picker__title">附件图片</div>
        </div>
        <div class="custom-content">
          <nut-uploader
            @file-item-click="fileClick"
            @success="uploadSuccess"
            @delete="uploadDelete"
            @oversize="oversize"
            :headers="headers"
            :data="uploaderData"
            :maximize="5242880"
            name="file"
            maximum="5"
            :url="uploadUrl"
          ></nut-uploader>
        </div>
      </nut-popup>

      <!-- 文件上传（仅万能） -->
      <nut-popup v-model:visible="showFilePopup" position="bottom" safe-area-inset-bottom>
        <div class="nut-picker__bar">
          <div class="nut-picker__title">附件文件</div>
        </div>
        <div class="custom-content" style="padding-bottom: 20px;">
          <div
            @click="viewFile(item)"
            v-for="(item, index) in defaultFileList"
            :key="index"
            class="fileBox"
          >
            <image style="float: left; height: 35px; width: 35px; margin: 5px;" :src="'/static/fileicon/' + item.icon" mode="" />
            <div class="title">
              <div class="name">{{ item.name }}</div>
              <div class="size">{{ item.size }}</div>
            </div>
            <image @tap.stop="removeFile(index)" class="fileDelIcon" src="/static/icons/del.png"></image>
          </div>
          <nut-button :loading="btnFileLoading" @click="uploadFileMessage" block type="info">从微信聊天中上传</nut-button>
        </div>
      </nut-popup>

      <!-- 追加金额 -->
      <nut-popup v-model:visible="showMoneyPopup" position="bottom" safe-area-inset-bottom>
        <div class="nut-picker__bar">
          <div class="nut-picker__title">追加赏金可提高接单几率</div>
        </div>
        <div class="custom-content">
          <nut-input v-model="currAttachMoney" type="digit">
            <template #left>
              <nut-icon name="/static/icons/RMB.png"></nut-icon>
            </template>
            <template #right>
              <nut-button @click="onConfimAttachMoney" type="primary" size="small">确定追加</nut-button>
            </template>
          </nut-input>
        </div>
      </nut-popup>

      <!-- 预估价格（仅帮买） -->
      <nut-popup v-model:visible="showPricePopup" position="bottom" safe-area-inset-bottom>
        <div class="nut-picker__bar">
          <div class="nut-picker__title">商品价格</div>
        </div>
        <div class="custom-content">
          <nut-input v-model="currEstimatedPrice" type="digit">
            <template #left>
              <nut-icon name="/static/icons/RMB.png"></nut-icon>
            </template>
            <template #right>
              <nut-button @click="onConfimEstimatedPrice" type="primary" size="small">确定填入</nut-button>
            </template>
          </nut-input>
        </div>
      </nut-popup>

      <!-- 自动取消时间 -->
      <nut-popup v-model:visible="showCancelTimePopup" position="bottom" safe-area-inset-bottom>
        <nut-picker
          :columns="cancelTimes"
          title="未接单自动取消"
          @confirm="onConfirmCancelTime"
          @cancel="showCancelTimePopup = false"
        ></nut-picker>
      </nut-popup>

      <!-- 地址选择 -->
      <nut-address
        v-model:visible="showStartAddressPopup"
        type="exist"
        :exist-address="startAddressList"
        :is-show-custom-address="false"
        @selected="selectedStartAddress"
        exist-address-title="取货地址"
      ></nut-address>
      <nut-address
        v-model:visible="showEndAddressPopup"
        type="exist"
        :exist-address="endAddressList"
        :is-show-custom-address="false"
        @selected="selectedEndAddress"
        exist-address-title="送货地址"
      ></nut-address>
    </template>
  </scroll-view>
</template>

<script setup></script>

<script>
import { upload_url } from '@/request/request.js'
import { toRaw } from "vue";
import { postSubmitOrder } from "@/request/apis/order.js"
import { getListTag } from "@/request/apis/tag.js"
import { getListAddress } from "@/request/apis/address.js"
import { uploadFile } from '@/request/request.js'
import { useNotify } from 'nutui-uniapp/composables';

export default {
  setup() {
    const notify = useNotify();
    const showPrimary = (message) => { notify.primary(message); };
    const showSuccess = (message) => { notify.success(message); };
    const showDanger = (message) => { notify.danger(message); };
    const showWarning = (message) => { notify.warning(message); };
    const hideNotify = () => { notify.hide(); };
    return { showPrimary, showSuccess, showDanger, showWarning, hideNotify };
  },
  data() {
    return {
      btnSubmitLoading: false,
      btnFileLoading: false,
      tabValue: 0,
      totalPrice: '--',
      uploadUrl: upload_url,
      specifiedTimeText: '尽快配送',
      genderText: '不限',
      uploaderData: {
        type: 1,
        name: ''
      },
      autoCancelText: '30分钟',
      currAttachMoney: '0',
      currEstimatedPrice: '0',
      activeTagIndex: 0,
      tagRemark: '',
      tagList: [
        {
          name: '其它',
          remark: ''
        }
      ],
      currCommunity: null,
      currCategory: '2',
      categoryFromHome: false, // 标记是否从首页传入分类
      // 分类切换选项
      categoryTabs: [
        { label: '家政保洁', value: '0' },
        { label: '维修服务', value: '1' },
        { label: '服务代办', value: '2' }
      ],
      // serviceType 切换选项
      serviceTypeTabs: [
        { label: '帮取送', value: 0 },
        { label: '帮买', value: 1 },
        { label: '万能', value: 2 }
      ],
      submitForm: {
        serviceType: 0,
        communityId: null,
        weight: '小于2KG',
        detail: '',
        tag: '其它',
        isTimed: 0,
        specifiedTime: null,
        autoCancelTtl: 1800,
        gender: 2,
        additionalAmount: '0',
        estimatedPrice: '0',
        attachImages: [],
        attachFiles: [],
        startAddress: null,
        endAddress: null,
      },
      headers: {
        Authorization: 'Bearer ' + uni.getStorageSync("token"),
      },
      ossList: [],
      ossFileList: [],
      defaultFileList: [],
      showGenderPopup: false,
      showDatePopup: false,
      showServiceTypePopup: false,
      showImagePopup: false,
      showMoneyPopup: false,
      showCancelTimePopup: false,
      showStartAddressPopup: false,
      showEndAddressPopup: false,
      showPricePopup: false,
      showFilePopup: false,
      genderData: [
        { text: "不限", value: 2 },
        { text: "男", value: 1 },
        { text: "女", value: 0 }
      ],
      minDate: new Date(2020, 0, 1),
      maxDate: new Date(2025, 10, 1),
      currentDate: new Date(2022, 4, 10, 10, 10),
      rangeValue: 2,
      cancelTimes: [
        { text: '30分钟', value: 1800 },
        { text: '1小时', value: 3600 },
        { text: '2小时', value: 7200 },
        { text: '3小时', value: 10800 },
        { text: '5小时', value: 18000 },
        { text: '10小时', value: 36000 },
        { text: '24小时', value: 86400 },
        { text: '48小时', value: 172800 }
      ],
      startAddressList: [
        {
          id: 'test_start_001',
          addressDetail: '-快递点',
          cityName: '',
          countyName: '',
          provinceName: '福州大学(旗山校区)',
          selectedAddress: false,
          townName: '',
          name: '张三',
          phone: '13800138000',
          lat: '26.0638',
          lon: '119.1975'
        }
      ],
      endAddressList: [
        {
          id: 'test_end_001',
          addressDetail: '-生活一区5号楼',
          cityName: '',
          countyName: '',
          provinceName: '福州大学(旗山校区)',
          selectedAddress: false,
          townName: '',
          name: '李四',
          phone: '13900139000',
          lat: '26.0645',
          lon: '119.1980'
        }
      ],
    }
  },
  computed: {
    // 分类名称显示
    categoryName() {
      const map = {
        '0': '家政保洁',
        '1': '维修服务',
        '2': '服务代办'
      }
      return map[this.currCategory] || '服务代办'
    },
    // 物品类型描述：帮取送/帮买显示 tag-weight，万能仅显示 tag
    tagDesc() {
      if (this.submitForm.tag === '') return ''
      if (this.submitForm.serviceType === 2) {
        return this.submitForm.tag
      }
      return this.submitForm.tag + '-' + this.submitForm.weight
    }
  },
  onLoad(options) {
    if (options && options.category) {
      this.currCategory = options.category
      this.categoryFromHome = true
    }
    // 接收 serviceType 参数，默认 0
    if (options && options.serviceType !== undefined) {
      const st = Number(options.serviceType)
      this.submitForm.serviceType = st
      // 万能服务重置 weight
      if (st === 2) {
        this.submitForm.weight = null
      }
    }
    this.initData()
    this.getAddresses()
    this.getTags()
    this.cacurlatePrice()
  },
  onReachBottom() { },
  methods: {
    // 切换 serviceType
    switchServiceType(type) {
      if (this.submitForm.serviceType === type) return
      this.submitForm.serviceType = type
      // 重置标签相关
      this.activeTagIndex = -1
      this.tagRemark = ''
      this.submitForm.tag = ''
      this.tagList = [{ name: '其它', remark: '' }]
      // 根据类型重置 weight
      if (type === 2) {
        this.submitForm.weight = null
      } else {
        this.submitForm.weight = '小于2KG'
        this.rangeValue = 2
      }
      // 根据类型重置地址
      if (type === 2) {
        // 万能服务不需要起点地址
        this.submitForm.startAddress = { id: '', name: '', phone: '', title: '', detail: '', lat: '', lon: '' }
      } else if (!this.submitForm.startAddress || this.submitForm.startAddress.id === '') {
        // 切换到帮取送/帮买时，确保 startAddress 有初始结构
        this.submitForm.startAddress = { id: '', name: '', phone: '', title: '', detail: '', lat: '', lon: '' }
      }
      // 从帮买切换到其他类型时，清空预估价格
      if (type !== 1) {
        this.submitForm.estimatedPrice = '0'
        this.currEstimatedPrice = '0'
      }
      // 重新获取标签
      this.getTags()
    },

    // 切换 category
    switchCategory(category) {
      if (this.currCategory === category) return
      this.currCategory = category
      // 重置标签相关
      this.activeTagIndex = -1
      this.tagRemark = ''
      this.submitForm.tag = ''
      this.tagList = [{ name: '其它', remark: '' }]
      // 重新获取标签
      this.getTags()
    },

    submitOrder() {
      let that = this
      let form = this.submitForm

      // 表单必填校验
      if (!form.communityId) {
        this.showWarning('请先选择小区')
        return
      }
      if (!form.tag || form.tag.trim() === '') {
        this.showWarning('请先选择物品类型')
        return
      }
      if (!form.detail || form.detail.trim() === '') {
        this.showWarning('请先填写详情描述')
        return
      }
      if (!form.endAddress || !form.endAddress.title || form.endAddress.title === '') {
        this.showWarning('请先填写终点地址')
        return
      }
      // 帮取送必须填起点
      if (form.serviceType === 0) {
        if (!form.startAddress || !form.startAddress.title || form.startAddress.title === '') {
          this.showWarning('请先填写起点地址')
          return
        }
      }
      // 帮买-指定地点必须填起点
      if (form.serviceType === 1 && this.tabValue === 0) {
        if (!form.startAddress || !form.startAddress.title || form.startAddress.title === '') {
          this.showWarning('请先填写起点地址')
          return
        }
      }

      form.attachImages = this.ossList
      // 万能服务附加文件
      if (form.serviceType === 2) {
        form.attachFiles = this.ossFileList
      }
      that.btnSubmitLoading = true

      const SUBSCRIBE_ID = 'uQ8cRcy8jM8Rb09EUDZopOZgCLQcrxlFlGNzVez8_-w'
      if (wx.requestSubscribeMessage) {
        wx.requestSubscribeMessage({
          tmplIds: [SUBSCRIBE_ID],
          complete() {
            postSubmitOrder(form).then(res => {


              wx.requestPayment({
                timeStamp: res.data.timeStamp,
                nonceStr: res.data.nonceStr,
                package: res.data.packageValue,
                signType: res.data.signType,
                paySign: res.data.paySign,
                success: function (response) {

                  that.showSuccess("支付成功")
                  setTimeout(() => {
                    uni.redirectTo({
                      url: "/pages/API/order/detail/detail?id=" + res.data.orderId
                    })
                  }, 1500)
                },
                fail: function (err) {

                  that.showDanger("支付失败")
                  setTimeout(() => {
                    uni.redirectTo({
                      url: "/pages/API/order/detail/detail?id=" + res.data.orderId
                    })
                  }, 1500)
                },
                complete() {
                  that.btnSubmitLoading = false
                }
              });
            }).catch(err => {
              that.showDanger(err)
            }).finally(res => {
              that.btnSubmitLoading = false
            })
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

    cacurlatePrice() {
      let additionalAmount = Number(this.submitForm.additionalAmount)
      let floorPrice = Number(this.currCommunity?.floorPrice || 0)
      let totalPrice = (additionalAmount + floorPrice).toFixed(2);
      this.totalPrice = totalPrice
    },

    onGenderConfirm(e) {
      let item = e.selectedOptions[0]
      this.submitForm.gender = item.value
      this.genderText = item.text
      this.showGenderPopup = false
    },

    onConfirmCancelTime(e) {
      let item = e.selectedOptions[0]
      this.submitForm.autoCancelTtl = item.value
      this.autoCancelText = item.text
      this.showCancelTimePopup = false
    },

    toPrice(value) {
      value = value.replace(/[^\d.]/g, "");
      value = value.replace(/\.{2,}/g, ".");
      value = value.replace(/^(\d*\.?)|(\d*)\.?/g, "$1$2");
      if (value.includes(".")) {
        const parts = value.split(".");
        value = `${parts[0]}.${parts[1].substring(0, 2)}`;
      }
      value = value.replace(/^0+(\d)/, "$1");
      if (value.startsWith(".")) {
        value = "0" + value;
      }
      return value
    },

    onConfimEstimatedPrice() {
      let value = this.currEstimatedPrice;
      value = this.toPrice(value)
      this.submitForm.estimatedPrice = value;
      this.currEstimatedPrice = value
      this.cacurlatePrice()
      this.showPricePopup = false
    },

    onConfimAttachMoney() {
      let value = this.currAttachMoney;
      value = this.toPrice(value)
      this.submitForm.additionalAmount = value;
      this.currAttachMoney = value
      this.cacurlatePrice()
      this.showMoneyPopup = false
    },

    onTimedConfirm(e) {

      let day = e.selectedOptions[2].value
      let hour = e.selectedOptions[3].value
      let minute = e.selectedOptions[4].value

      this.submitForm.isTimed = 1
      this.submitForm.specifiedTime = this.parseLocalDateTime(this.currentDate)
      this.specifiedTimeText = day + '日 ' + hour + ':' + minute
      this.showDatePopup = false
    },

    parseLocalDateTime(date) {
      const localDateTime = date.getFullYear() + "-" +
        String(date.getMonth() + 1).padStart(2, '0') + "-" +
        String(date.getDate()).padStart(2, '0') + " " +
        String(date.getHours()).padStart(2, '0') + ":" +
        String(date.getMinutes()).padStart(2, '0') + ":" +
        String(date.getSeconds()).padStart(2, '0');
      return localDateTime
    },

    onTimedCancel() {
      this.submitForm.isTimed = 0
      this.submitForm.specifiedTime = null
      this.specifiedTimeText = '尽快配送'
      this.showDatePopup = false
    },

    confirmTag() {
      if (this.activeTagIndex === -1) {
        this.showWarning('请先选择物品类型')
        return
      }
      if (this.activeTagIndex == this.tagList.length - 1 && this.submitForm.tag == '') {
        this.showWarning('请先输入物品类型')
        return
      }
      if (this.activeTagIndex != this.tagList.length - 1) {
        this.submitForm.tag = this.tagList[this.activeTagIndex].name
      }
      this.showServiceTypePopup = false
    },

    setActiveTag(index) {
      this.activeTagIndex = index;
      this.tagRemark = this.tagList[index].remark
    },

    initData() {
      this.currCommunity = this.$store.state.currCommunity;
      if (this.currCommunity && this.currCommunity.id) {
        this.submitForm.communityId = this.currCommunity.id
      } else {

        uni.showToast({ title: '请先选择小区', icon: 'none' });
      }
    },

    formatAddressTitle(address, prefix = '') {
      if (!address) {
        return '请选择地址'
      }
      const title = [prefix, address.title, address.detail].filter(Boolean).join(' ')
      return title || '请选择地址'
    },

    formatAddressSubTitle(address) {
      if (!address) {
        return ''
      }
      return [address.name, address.phone].filter(Boolean).join(' ')
    },

    updateAddress(data, type) {
      if (type == 'start') {
        this.submitForm.startAddress = data
      }
      else if (type == 'end') {
        this.submitForm.endAddress = data
      }
    },

    showStartAddresses() {
      this.showStartAddressPopup = true;
    },

    showEndAddresses() {
      this.showEndAddressPopup = true;
    },

    toAddAddress(type) {
      let data = this.submitForm[type + 'Address']
      data = data ? JSON.stringify(data) : '{}'
      uni.navigateTo({
        url: '/pages/API/address/add/add?data=' + data + '&type=' + type
      })
    },

    selectedStartAddress(prevExistAdd, nowExistAdd, arr) {
      if (this.submitForm.endAddress && nowExistAdd.provinceName + nowExistAdd.addressDetail == this.submitForm.endAddress.title + '-' + this.submitForm.endAddress.detail) {
        this.showWarning('取送地址不能相同')
        return
      }
      this.submitForm.startAddress = {
        id: nowExistAdd.id,
        name: nowExistAdd.name,
        phone: nowExistAdd.phone,
        title: nowExistAdd.provinceName,
        detail: nowExistAdd.addressDetail.startsWith('-') ? nowExistAdd.addressDetail.slice(1) : nowExistAdd.addressDetail,
        lat: nowExistAdd.lat,
        lon: nowExistAdd.lon
      }
    },

    selectedEndAddress(prevExistAdd, nowExistAdd, arr) {
      if (this.submitForm.startAddress && nowExistAdd.provinceName + nowExistAdd.addressDetail == this.submitForm.startAddress.title + '-' + this.submitForm.startAddress.detail) {
        this.showWarning('取送地址不能相同')
        return
      }
      this.submitForm.endAddress = {
        id: nowExistAdd.id,
        name: nowExistAdd.name,
        phone: nowExistAdd.phone,
        title: nowExistAdd.provinceName,
        detail: nowExistAdd.addressDetail.startsWith('-') ? nowExistAdd.addressDetail.slice(1) : nowExistAdd.addressDetail,
        lat: nowExistAdd.lat,
        lon: nowExistAdd.lon
      }
    },

    getTags() {



      if (!this.currCommunity || !this.currCommunity.id) {

        return;
      }
      getListTag({
        communityId: this.currCommunity.id,
        serviceType: this.submitForm.serviceType,
        category: this.currCategory
      }).then(res => {

        this.tagList = [{ name: '其它', remark: '' }]
        this.tagList.unshift(...res.data)
      }).catch(err => {

        this.showWarning(err)
      })
    },

    getAddresses() {
      getListAddress({ pageNum: 1, pageSize: 20 }).then(res => {

        let rows = res.data
        this.startAddressList = this.mapFields(rows)
        this.endAddressList = this.mapFields(rows)
      }).catch(err => {
        this.showWarning(err)
      })
    },

    fileClick(file) {
      file = file.fileItem

      let imgsArray = [];
      imgsArray[0] = file.url;
      uni.previewImage({
        current: 0,
        urls: imgsArray
      });
    },

    oversize(files) {

      this.showWarning('文件大小超出5MB')
    },

    uploadDelete(e) {
      let index = e.index
      this.ossList.splice(index, 1)
    },

    uploadSuccess(e) {

      try {
        const responseStr = e.data.data
        if (!responseStr) {
          this.showDanger('上传返回为空，请检查网络或后端服务')
          return
        }
        const response = JSON.parse(responseStr)
        if (response.code !== 200 || !response.data) {
          this.showDanger(response.msg || '上传失败，请检查 OSS 配置')
          return
        }
        const ossId = response.data.ossId
        if (ossId) {
          this.ossList.push(ossId)
        }
      } catch (err) {
        console.error('【调试】上传结果解析失败:', err)
        this.showDanger('上传结果解析失败')
      }
    },

    onWeightChange(e) {

      if (e == 2) {
        this.submitForm.weight = '小于2KG'
      } else if (e == 20) {
        this.submitForm.weight = '大于20KG'
      } else {
        this.submitForm.weight = e + 'KG左右'
      }
    },

    showDatePopupClick() {
      this.initDate();
      this.showDatePopup = true
    },

    initDate() {
      const now = new Date();
      const currentMinutes = now.getMinutes();
      const roundedMinutes = Math.ceil(currentMinutes / 15) * 15;
      if (roundedMinutes >= 60) {
        now.setHours(now.getHours() + 1);
        now.setMinutes(0);
      } else {
        now.setMinutes(roundedMinutes);
      }

      this.currentDate = now;
      this.minDate = now;
      const max = new Date();
      max.setDate(max.getDate() + 7);
      this.maxDate = max;
    },

    mapFields(data) {
      return data.map((formData) => ({
        id: formData.id,
        addressDetail: '-' + formData.detail,
        cityName: '',
        countyName: '',
        provinceName: formData.title,
        selectedAddress: false,
        townName: '',
        name: formData.name,
        phone: formData.phone,
        lat: formData.lat,
        lon: formData.lon,
      }));
    },

    // ========== 文件上传相关（仅万能服务使用）==========
    canBePrinted(extension) {
      const printableExtensions = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'];
      return printableExtensions.includes(extension);
    },

    formatBytes(bytes, decimals = 2) {
      if (bytes === 0) return '0 B';
      const k = 1024;
      const dm = decimals < 0 ? 0 : decimals;
      const sizes = ['B', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(dm)) + ' ' + sizes[i];
    },

    getFileExtension(url) {
      const parts = url.split('.');
      return parts.length > 1 ? parts.pop().toLowerCase() : '';
    },

    getFileIcon(extension) {
      const fileTypes = {
        documents: { extensions: ['pdf'], icon: 'pdf-icon.png' },
        word: { extensions: ['doc', 'docx'], icon: 'word-icon.png' },
        excel: { extensions: ['xls', 'xlsx'], icon: 'excel-icon.png' },
        powerpoint: { extensions: ['ppt', 'pptx'], icon: 'ppt-icon.png' },
        unknown: { extensions: [], icon: 'unknown-icon.png' },
      }
      for (let category in fileTypes) {
        if (fileTypes[category].extensions.includes(extension)) {
          return fileTypes[category].icon;
        }
      }
      return fileTypes.unknown.icon
    },

    viewFile(item) {

      uni.openDocument({
        filePath: item.path,
        showMenu: true,
        success: function (res) {

        },
        fail(err) {

          uni.showToast({
            title: "文件打开失败",
            icon: 'none'
          })
        }
      });
    },

    removeFile(index) {
      this.defaultFileList.splice(index, 1)
      this.ossFileList.splice(index, 1)
    },

    uploadFileMessage() {
      let that = this
      let fileList = this.defaultFileList
      if (fileList.length >= 5) {
        this.showWarning("最多上传5个哦")
        return
      }

      uni.chooseMessageFile({
        count: 5 - fileList.length,
        type: "file",
        success: res => {

          let tempFiles = res.tempFiles
          for (var i = 0; i < tempFiles.length; i++) {
            let item = tempFiles[i]
            let name = item.name
            let path = item.path
            let size = item.size
            if (size > 5242880) {
              this.showWarning("文件大小不得超过5MB")
              return
            }
            size = that.formatBytes(size)
            item.size = size
            item.extension = that.getFileExtension(path)
            item.icon = that.getFileIcon(item.extension)
            if (!that.canBePrinted(item.extension)) {
              this.showWarning("仅支持doc、xls、ppt、pdf")
              return
            }
            that.btnFileLoading = true
            uni.uploadFile({
              url: upload_url,
              filePath: path,
              name: 'file',
              formData: {
                type: 2,
                name: name
              },
              header: that.headers,
              success(upRes) {

                let data = JSON.parse(upRes.data)
                data = data.data

                that.ossFileList.push(data.ossId)

                item.url = data.url
                that.defaultFileList.push(item)
              },
              fail(err) {
                that.showDanger(err)
              },
              complete() {
                that.btnFileLoading = false
              }
            })
          }
        },
        complete: res => { }
      })
    },
  },
}
</script>

<style>
@import url("/common/common.css");

/* serviceType 切换器样式 */
.type-switcher-box {
  margin: 12px 15px;
  padding: 12px 15px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.selector-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
}

.selector-tabs {
  display: flex;
  justify-content: space-around;
  gap: 10px;
}

.selector-tab {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  border-radius: 8px;
  font-size: 14px;
  color: #666;
  background: #f5f5f5;
  transition: all 0.3s ease;
}

.selector-tab.active {
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  color: #fff;
  font-weight: bold;
}

/* 分类只读展示 */
.category-readonly {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
}

.category-tag {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 14px;
  color: #fff;
  font-weight: bold;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
}

.category-hint {
  font-size: 12px;
  color: #999;
}

/* 帮买 tabs 样式 */
.nut-tab-pane {
  padding: 0 0 !important;
}

.orderBtnBox {
  box-sizing: border-box;
  position: fixed;
  bottom: 36px;
  left: 5%;
  width: 90%;
  display: flex;
  flex-direction: row;
  align-items: center;
  background-color: #fff;
  border-top: 1px solid #eee;
  box-shadow: 0 -2px 5px rgba(0, 0, 0, 0.1);
  z-index: 100;
  border-radius: 50px;
  overflow: hidden;
}

.orderBtnBox .boxLeft {
  flex: 1;
  background-color: #40465d;
  height: 48px;
  padding-left: 20px;
}

.orderBtnBox .boxRight {
  width: 112px;
}

.orderBtnBox .boxPrice {
  font-size: large;
  font-weight: bold;
  line-height: 48px;
  color: white;
}

.orderBtnBox .myBtn {
  font-size: medium !important;
  height: 48px;
  line-height: 48px;
  border-radius: 0 !important;
  background-color: #cc6bf3 !important;
}

page {
  background: linear-gradient(180deg, #b300fa 0%, #f8f8f8 30%, #f8f8f8 100%);
}

.nut-cell__link {
  margin-left: 4px;
}

.nut-uploader {
  justify-content: space-between;
}

.nut-uploader__upload {
  margin: 0 10px 10px 0;
}

.myImage {
  position: absolute;
  bottom: 16px;
  left: 20px;
  height: 20px;
  line-height: 20px;
  z-index: 9;
  font-size: small;
  color: #b300fa;
  vertical-align: middle;
}

.nut-textarea {
  padding: 10px 20px 40px 20px !important;
}

.nut-textarea__limit {
  right: 20px !important;
  bottom: 16px !important;
}

textarea {
  height: 80px !important;
  font-size: small !important;
  padding: 8px !important;
  border-radius: 10px !important;
  background-color: #f7f8f9 !important;
}

.range-box {
  padding: 34px 10px;
}

.remark {
  font-size: small;
  color: gray;
  padding: 8px 10px;
}

.custom-content {
  padding: 10px 10px 50px;
}

.nut-input {
  border-radius: 15px !important;
  font-size: medium !important;
}

.nut-input--border {
  border: 1px solid red !important;
}

/* 文件列表样式 */
.fileBox {
  display: flex;
  align-items: center;
  padding: 8px;
  background: #f7f8fa;
  border-radius: 8px;
  margin-bottom: 8px;
}

.fileBox .title {
  flex: 1;
  margin-left: 8px;
}

.fileBox .name {
  font-size: 14px;
  color: #333;
}

.fileBox .size {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.fileDelIcon {
  width: 20px;
  height: 20px;
}

.nut-button--block {
  width: 90% !important;
  margin-left: 5% !important;
  margin-top: 20px !important;
}
</style>