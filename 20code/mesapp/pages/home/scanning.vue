<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">扫描入库</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<view class="title">扫描：</view>
						<input placeholder="请扫描" name="input" v-model="myFormData.oddNumber" @confirm="inputQuery"></input>
					</view>
				</form>
				<!-- 查询按钮 -->
			</view>
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" 
				 :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view>物料编号：<text style="color: red;">{{item.productCode}}</text></view>
						<view style="background-color:#1CBBB4;color: white;padding: 10rpx;border-radius: 10rpx;">{{item.inwareNum}}</view>
					</view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								创建时间:
							</view>
							<view class="content">
								{{item.createTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								名称:
							</view>
							<view class="content">
								{{item.productName}}
							</view>
						</view>
					</view>
				</view>
			</view>
			</scroll-view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				id:'',
				myFormData: {
					oddNumber: ''
				},
				list:[]
			}
		},
		onLoad(e) {
			this.id = uni.getStorageSync('queryId');
			this.getMesStorageWholesaleList()
			console.log(this.id)
		},
		methods: {
			// 列表查询
			getMesStorageWholesaleList(){
				let data = {
					pageNo: 1,
					pageSize: 10000,
					baseRownum:this.id
				}
				this.$http.get('storage/mesStorageWholesale/list', {
					params: data
				}).then(res => {
					console.log("res1::", res)
					if (res.data.success) {
						this.list = res.data.result.records;
					} else {
						// this.$tip.error(res.data.message)
            this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			// 扫码查询
			inputQuery(){
				let data = {
					id : this.myFormData.oddNumber
				}
				this.$http.get('storage/mesStorageWholesale/queryById', {
					params: data
				}).then(res => {
					console.log("res2::", res)
					if (res.data.success) {
						this.getMesStorageWholesaleAdd(res.data.result)
					} else {
						// this.$tip.error(res.data.message)
            this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			// 添加
			getMesStorageWholesaleAdd(item){
				let data = item
				data.baseDockettype = '扫描入库';
				data.baseCode = data.id;
				data.id = '';
				data.baseRownum = this.id
				console.log(this.id)
				this.$http.post('storage/mesStorageWholesale/add',data
				).then(res => {
					console.log("res3::", res)
					this.getMesStorageWholesaleList()
					if (res.data.success) {
						// this.$tip.success(res.data.message)
            this.modal.show({ type:'success', content:res.data.message })
					} else {
						// this.$tip.error(res.data.message)
            this.modal.show({ type:'error', content:res.data.message })
					}
				})
			}
		},
	}
</script>

<style lang="less">
	input {
		border: 2rpx solid #F0F0F0;
		height: 60rpx;
		padding: 10rpx;
		border-radius: 10rpx;
		font-size: 20rpx;
	}
	.fixed {
		position: fixed;
		z-index: 1;
		width: 100%;
		background-color: white;
		height: 100rpx;
		border-bottom: 1rpx solid #eee;
	}
	.list {
		margin-top: 120rpx;
	}
	
	.card {
		margin: 30rpx;
		box-shadow: 0px 0px 5rpx 2rpx rgba(0, 0, 0, 0.1);
		border-radius: 10rpx;
		padding: 30rpx;
		background-color: white;
	}
	
	.card .top {
		display: flex;
		align-items: center;
		justify-content: space-between;
		border-bottom: 1rpx solid #F0F0F0;
		padding-bottom: 20rpx;
		font-weight: bold;
	}
	
	.card .bottom .box {
		display: flex;
		justify-content: space-between;
		padding: 20rpx 0;
	}
	
	.card .bottom .box .lable {
		width: 25%;
	}
	
	.card .bottom .box .content {
		width: 74%;
		text-align: right;
	}
</style>
