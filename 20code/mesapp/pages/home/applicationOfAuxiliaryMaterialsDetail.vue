<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">辅料领用项目</block>
				<view slot="right" @tap="rightClick">凭证抬头</view>
			</cu-custom>
			<!-- 抬头凭证 输入弹窗 -->
			<view class="cu-modal" :class="modalName=='Modal'?'show':''">
				<view class="cu-dialog">
					<view class="cu-bar bg-white justify-end">
						<view class="content">凭证抬头</view>
						<view class="action">
							<text class="cuIcon-close text-red" @click="close"></text>
						</view>
					</view>
					<view class="padding-xl">
						<form>
							<view class="cu-form-group">
								<view class="titles">凭证日期：</view>
								<picker mode="date" :value="myModelData.cerDate" @change="cerDateChange">
									<view class="picker">
										{{myModelData.cerDate}}
									</view>
								</picker>
							</view>
							<view class="cu-form-group">
								<view class="titles">过账日期：</view>
								<picker mode="date" :value="myModelData.accountDate" @change="accountDateChange">
									<view class="picker">
										{{myModelData.accountDate}}
									</view>
								</picker>
							</view>
							<view class="cu-form-group">
								<view class="titls">类型：</view>
								<input placeholder="工号" style="text-align: right;" name="input" v-model="myModelData.affairType" disabled></input>
							</view>
							<view class="cu-form-group">
								<view class="titles">描述：</view>
								<textarea value="" placeholder="请输入描述" style="text-align: left;text-indent: 2em;" v-model="myModelData.affairContent" />
								</view>
							<view class="padding flex flex-direction">
								<button class="cu-btn lg"  @click="onSubmit">确定</button>
							</view>
						</form>
					</view>
				</view>
			</view>
			<!-- 详情 -->
			<view class="list">
				<view class="cu-list menu animation-slide-bottom" v-for="(item,index) in WordListMsg" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="cu-item">
						<view class="content">
							<text class="text-grey headLine">料号</text>
						</view>
						<view class="action">
							<text class="text-grey headLine">{{item.materielCode}}</text>
						</view>
					</view>
					<view class="cu-item">
						<view class="content">
							<text class="text-grey">物料名称</text>
						</view>
						<view class="action">
							<text class="text-grey">{{item.materielName}}</text>
						</view>
					</view>
					<view class="cu-item">
						<view class="content">
							<text class="text-grey">提货数量</text>
						</view>
						<view class="action">
							<text class="text-grey">{{item.pickupNum}}</text>
						</view>
					</view>
					<view class="cu-item">
						<view class="content">
							<text class="text-grey">需求数量</text>
						</view>
						<view class="action">
							<text class="text-grey">{{item.requireNum}}</text>
						</view>
					</view>
					<view class="cu-item">
						<view class="numName" style="background-color: #99CC00;">
							发料数量:
						</view>
						<view class="numInput">
							<input style="width: 260rpx;" type="text" v-model="preservationList[index].num" value="" placeholder="请输入发料数量" />
						</view>
					</view>
					<view class="cu-item">
						<view class="btn1" @click="FirstArticleIssue(index)">辅料领用</view>
						<view class="btn2" @click="scanShipment(index)">扫描领用</view>
					</view>
				</view>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	export default {
		name: 'applicationOfAuxiliaryMaterialsDetail',
		data() {
			return {
				produceId: '',  // 制令单 生产ID
				WordListMsg: [],
				modalName:'',
				myModelData:{
					cerDate:'', //凭证日期
					accountDate:'', // 过账日期
					affairType:'',
					affairContent:''
				},
				// 有一个子订单  次数数组就有几个对象 用于存储id + 发货数量
				preservationList:[],
			}
		},
		onLoad(e) {
			this.produceId = uni.getStorageSync('applicationOfAuxiliaryMaterialsProduceId');
			this.getProduceMesCommandbillInfoListbom();
			let date = new Date()
			this.myModelData.cerDate = date.getFullYear() + '-' +(date.getMonth() + 1) + '-' + date.getDate();
			this.myModelData.accountDate = date.getFullYear() + '-' +(date.getMonth() + 1) + '-' + date.getDate();
			this.myModelData.affairType = uni.getStorageSync('affairType');
		},
		methods: {
			// 制造中心-获取bom-分页列表查询
			getProduceMesCommandbillInfoListbom() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				let data = {
					produceId: this.produceId
				}
				this.$http.get('produce/mesCommandbillInfo/listbom', {
					params: data
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						this.WordListMsg = res.data.result;
						this.preservationList = []
						for (let i = 0; i < this.WordListMsg.length; i++) {
							let data = {
								id: this.WordListMsg[i].id,
								num: ''
							}
							this.preservationList.push(data)
						}
						console.log(this.WordListMsg)
					} else {
						// this.$tip.error(res.data.message)
            this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			// 凭证抬头 按钮
			rightClick(){
				this.modalName = 'Modal'
			},
			// 关闭弹窗
			close(){
				this.modalName = '';
				this.myModelData.affairContent = '';
			},
			// 凭证日期
			cerDateChange(e) {
				console.log(e)
				this.myModelData.cerDate = e.detail.value
			},
			accountDateChange(e){
				this.myModelData.accountDate = e.detail.value
			},
			onSubmit(){
				if(this.myModelData.affairContent.replace(/\s+/g, "") == ''){
					// this.$tip.error('描述不能为空');
          this.modal.show({ type:'error', content:'描述不能为空' })
					return false
				}
				uni.showLoading({
					mask:true,
					title:'添加凭证抬头.....'
				})
				this.$http.post('storage/mesCertificatePerk/add',this.myModelData).then( res =>{
					console.log(res)
					uni.hideLoading()
					if(res.data.success){
						uni.setStorageSync('applicationOfAuxiliaryMaterialsDetailRise',res.data.result.id);
						// this.$tip.success(res.data.message)
            this.modal.show({ type:'success', content:res.data.message })
						this.modalName = '';
						this.myModelData.affairContent = '';
					}else {
						// this.$tip.error(res.data.message)
            this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			// 领用
			FirstArticleIssue(index){
				if (this.preservationList[index].num == '' || this.preservationList[index].num == 0) {
					// this.$tip.error('辅料领用数量不能为空')
          this.modal.show({ type:'error', content:'辅料领用数量不能为空' })
					return false
				}else if(!uni.getStorageSync('applicationOfAuxiliaryMaterialsDetailRise')){
					let date = new Date()
					this.myModelData.cerDate = date.getFullYear() + '-' +(date.getMonth() + 1) + '-' + date.getDate();
					this.myModelData.accountDate = date.getFullYear() + '-' +(date.getMonth() + 1) + '-' + date.getDate();
					this.myModelData.affairType = uni.getStorageSync('affairType');
					this.modalName = 'Modal'
					return false
				}
				uni.showModal({
					title: '辅料领用',
					content: '确定要辅料领用吗？',
					cancelText: '取消',
					confirmText: '确定',
					success: res => {
						if (res.confirm) {
							uni.showLoading({
								mask:true,
								title:'领用中.....'
							})
							let data = {
								mobileCode:201,
								mobileType:'辅料领用',
								perkId:uni.getStorageSync('applicationOfAuxiliaryMaterialsDetailRise'),
								reserveCode:this.preservationList[index].id,
								inputNum:this.preservationList[index].num
							}
							this.$http.post('storage/mesCertificatePerk/addMesCertificateItem',data).then( res =>{
								uni.hideLoading()
								if(res.data.success){
									// this.$tip.success(res.data.message)
                  this.modal.show({ type:'success', content:res.data.message })
								}else {
									// this.$tip.error(res.data.message)
                  this.modal.show({ type:'error', content:res.data.message })
								}
							})
						}
					}
				})
			},
			// 扫描辅料领用
			scanShipment(index){
				if(!uni.getStorageSync('applicationOfAuxiliaryMaterialsDetailRise')){
					this.modalName = 'Modal'
					return false
				}
				uni.showModal({
					title: '辅料领用',
					content: '确定要辅料领用吗？',
					cancelText: '取消',
					confirmText: '确定',
					success: res => {
						if (res.confirm) {
							uni.showLoading({
								mask:true,
								title:'领用中.....'
							})
							let data = {
								mobileCode:201,
								mobileType:'辅料扫描领用',
								perkId:uni.getStorageSync('applicationOfAuxiliaryMaterialsDetailRise'),
								reserveCode:this.preservationList[index].id,
								inputNum:this.preservationList[index].num
							}
							this.$http.post('storage/mesCertificatePerk/addMesCertificateItem',data).then( res =>{
								uni.hideLoading()
								if(res.data.success){
									uni.setStorageSync('applicationOfAuxiliaryMaterialsDetailId',res.data.result.id)
									this.$Router.push({
										name: 'applicationOfAuxiliaryMaterialsSaoMiao'
									})
								}else {
									// this.$tip.error(res.data.message)
                  this.modal.show({ type:'error', content:res.data.message })
								}
							})
						}
					}
				})
			},
		},
	}
</script>

<style lang="less">
	page {
		background-color: white;
	}

	.remark {
		width: 90% !important;
	}

	.title {
		font-weight: bold;
		padding: 10rpx;
		border-radius: 10rpx;
		color: white;
	}

	input {
		border: 2rpx solid #F0F0F0;
		height: 60rpx;
		padding: 10rpx;
		border-radius: 10rpx;
		font-size: 20rpx;
	}

	.btn1,
	.btn2 {
		width: 30%;
		color: white;
		border-radius: 30rpx;
		padding: 10rpx 20rpx;
		text-align: center;
	}

	.btn1 {
		background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
	}

	.btn2 {
		background-image: radial-gradient(circle, #716BA9, #362D85, #57509A);
	}
	.numName{
		font-weight: bold;
		padding: 10rpx;
		border-radius: 10rpx;
		color: white;
	}
	.headLine{
		color: #191919;
		font-weight: bold;
	}
	.cu-btn{
		color: white;
		background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
	}
</style>
