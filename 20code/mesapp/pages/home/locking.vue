<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">物料锁定</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请输入查询条件" name="input" v-model="myFormData.materielCode" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" @click="goPage('materielDetail',item.id)"
				 :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">物料：<text>{{item.materielCode}}</text></view>
						<view class="right">{{item.materielType}}</view>
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								名称:
							</view>
							<view class="content">
								{{item.productName}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								类别:
							</view>
							<view class="content">
								{{item.materielSort}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								来源:
							</view>
							<view class="content">
								{{item.materielSource}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								备注:
							</view>
							<view  v-if="item.note" class="content" :class="statusList[index]?'unfold':'shrink'" @click.stop="showNote(index)">
								{{item.note}}
							</view>
							<view v-else>
								暂无数据
							</view>
						</view>
					</view>
					<view class="line"></view>
					<view class="btns">
						<view class="btn1" v-if="item.ifLock == null || item.ifLock == '否'" @click.stop="lock(item)">锁定</view>
						<view class="btn1" style="background-color: #3B53A1;" v-else @click.stop="lock(item)">解锁</view>
					</view>
				</view>
			</view>
			<view class="none" v-if="noDataAvailable">
				<view class="none1">
					暂无数据
				</view>
			</view>
			<view class="none2" v-if="noMoreDataAvailable">
				没有更多数据
			</view>
		</scroll-view>
	</view>
</template>

<script>
	export default {
		name: 'locking',
		data() {
			return {
				myFormData: {
					materielCode: '' // 输入框查询值  根据物料Code
				},
				list: [], // 物料列表
				pageNo: 1, // 上拉加载 分页
				noDataAvailable: false, // 暂无数据
				noMoreDataAvailable: false ,// 没有更多数据
				statusList: [], // 备注伸展状态
			}
		},
		onLoad(e) {
			this.getMaterielList(); // 查询物料
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMaterielList()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMaterielList()
		},
		methods: {
			goPage(page,id) {
				if (!page) {
					return false;
				}
				uni.setStorageSync('queryId',id)
				this.$Router.push({
					name: page,
				})
			},
			// 主数据—物料-分页列表查询
			getMaterielList() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					materielCode:this.myFormData.materielCode
				}
				let _this = this
				this.$http.get('chiefdata/mesChiefdataMateriel/list', {
					params: data
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						_this.list = _this.list.concat(res.data.result.records);
						_this.statusList = []
						for (let i = 0; i < _this.list.length; i++) {
							_this.statusList.push(false)
						}
						_this.preservationList = []
						for (let i = 0; i < _this.list.length; i++) {
							let data = {
								id: _this.list[i].id,
								num: ''
							}
							_this.preservationList.push(data)
						}
						if (_this.list.length == 0) {
							_this.noDataAvailable = true;
						} else if (_this.list.length > 0 && res.data.result.records.length == 0) {
							_this.noMoreDataAvailable = true;
						} else if (res.data.result.total <= _this.list.length) {
							_this.noMoreDataAvailable = true;
						}
						console.log(_this.list)
					} else {
						// _this.$tip.error(res.data.message)
            _this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			// 输入框查询
			inputQuery(){
				console.log(this.myFormData.materielCode)
				this.pageNo = 1;
				this.list=[];
				this.getMaterielList();
				this.myFormData.materielCode = ''
			},
			// 备注展开
			showNote(index) {
				this.$set(this.statusList, index, !this.statusList[index]);
				console.log(this.statusList[index])
			},
			lock(item){
				if(item.ifLock == null || item.ifLock == '否'){
					uni.showModal({
						title: '提示',
						content: '是否锁定此物料？',
						cancelText: '取消',
						confirmText: '锁定',
						success: res => {
							if (res.confirm) {
								uni.showLoading({
									mask:true,
									title:'锁定中.....'
								})
								let data ={
									id: item.id,
									ifLock: '是'
								}
								this.$http.put('chiefdata/mesChiefdataMateriel/edit', data).then(res => {
									uni.hideLoading()
									if (res.data.success) {
										// this.$tip.success(res.data.message);
										this.modal.show({ type:'success', content:res.data.message })
										this.pageNo = 1;
										this.list=[];
										this.getMaterielList();
									} else {
										// this.$tip.error(res.data.message)
                    this.modal.show({ type:'error', content:res.data.message })
									}
								})
							}
						}
					})
				}else{
					uni.showModal({
						title: '提示',
						content: '是否解锁此物料？',
						cancelText: '取消',
						confirmText: '锁定',
						success: res => {
							if (res.confirm) {
								uni.showLoading({
									mask:true,
									title:'加载中.....'
								})
								let data ={
									id: item.id,
									ifLock: '否'
								}
								this.$http.put('chiefdata/mesChiefdataMateriel/edit', data).then(res => {
									uni.hideLoading()
									if (res.data.success) {
										// this.$tip.success(res.data.message);
										this.modal.show({ type:'success', content:res.data.message })
										this.pageNo = 1;
										this.list=[];
										this.getMaterielList();
									} else {
										// this.$tip.error(res.data.message)
                    this.modal.show({ type:'error', content:res.data.message })
									}
								})
							}
						}
					})
				}
			}
		},
	}
</script>

<style lang="less">
	page {
		background-color: #f1f1f1;
	
		.fixed {
			position: fixed;
			z-index: 1;
			width: 100%;
			background-color: white;
			height: 100rpx;
			border-bottom: 1rpx solid #eee;
	
			.last {
				border-bottom: 1rpx solid #eee;
				position: relative;
	
				.icon {
					width: 30rpx;
					height: 29rpx;
					position: absolute;
					top: 36rpx;
					left: 60rpx;
				}
	
				input {
					width: 686rpx;
					height: 68rpx;
					background: #FFFFFF;
					border: 1px solid #D5D8DF;
					border-radius: 34px;
					padding-left: 79rpx;
				}
			}
		}
	
		.list {
			margin-top: 120rpx;
	
			.card {
				margin: 30rpx;
				box-shadow: 0px 0px 5rpx 2rpx rgba(0, 0, 0, 0.1);
				border-radius: 10rpx;
				background-color: white;
	
				.top {
					display: flex;
					align-items: center;
					justify-content: space-between;
					// border-bottom: 20rpx solid #F0F0F0;
					// padding-bottom: 20rpx;
					font-weight: bold;
					padding: 20rpx 30rpx;
	
					.left {
						font-size: 28rpx;
						font-family: PingFang SC;
						font-weight: 400;
						color: #485A75;
						line-height: 50rpx;
					}
	
					.right {
						font-size: 28rpx;
						font-family: PingFang SC;
						font-weight: bold;
						color: #191919;
						line-height: 50rpx;
					}
				}
	
				.line {
					width: 750rpx;
					height: 10rpx;
					background: #F3F5F9;
				}
	
				.bottom {
					padding: 20rpx 30rpx;
	
					.box {
						display: flex;
						justify-content: space-between;
						padding: 20rpx 0;
						align-items: center;
	
						.lable {
							color: #485A75;
							font-size: 28rpx;
						}
	
						.content {
							width: 70%;
							text-align: right;
							color: #191919;
							font-weight: bold;
							word-break: break-all;
						}
	
						.shrink {
							height: 40rpx;
							overflow: hidden;
							white-space: nowrap;
							/*不换行*/
							text-overflow: ellipsis;
							/*超出部分文字以...显示*/
							font-weight: 400;
						}
	
						.unfold {
							text-align: left;
							font-weight: 400;
						}
					}
				}
	
				.btns {
					display: flex;
					justify-content: space-between;
					align-items: center;
					padding: 0 20rpx;
					font-size: 25rpx;
					padding: 20rpx 30rpx;
	
					view {
						width: 180rpx;
						height: 64rpx;
						line-height: 50rpx;
						color: white;
						border-radius: 30rpx;
						padding: 10rpx 20rpx;
						text-align: center;
					}
	
					.btn1 {
						margin-left: 450rpx;
						background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
					}
				}
			}
		}
	}
	
	.none .none1 {
		font-size: 30rpx;
		text-align: center;
		margin-top: 50rpx;
		color: #999999;
	}
	
	.none2 {
		font-size: 30rpx;
		text-align: center;
		margin-top: 50rpx;
		color: #999999;
	}
	// page {
	// 	background-color: #f1f1f1;
	// }

	// .btn {
	// 	width: 80%;
	// 	margin: 10rpx auto;
	// }

	// uni-button {
	// 	background-color: rgb(0, 64, 152);
	// 	color: white;
	// }

	// .button-hover {
	// 	background-color: rgb(0, 64, 152);
	// 	color: white;
	// }

	// .last {
	// 	border-bottom: 1rpx solid #eee;
	// }

	// .fixed {
	// 	position: fixed;
	// 	z-index: 1;
	// 	width: 100%;
	// 	background-color: white;
	// 	height: 100rpx;
	// 	border-bottom: 1rpx solid #eee;
	// }

	// .list {
	// 	margin-top: 120rpx;
	// }

	// .card {
	// 	margin: 30rpx;
	// 	box-shadow: 0px 0px 5rpx 2rpx rgba(0, 0, 0, 0.1);
	// 	border-radius: 10rpx;
	// 	padding: 30rpx;
	// 	background-color: white;
	// }

	// .card .top {
	// 	display: flex;
	// 	align-items: center;
	// 	justify-content: space-between;
	// 	border-bottom: 1rpx solid #F0F0F0;
	// 	padding-bottom: 20rpx;
	// 	font-weight: bold;
	// }

	// .card .bottom .box {
	// 	display: flex;
	// 	// align-items: center;
	// 	justify-content: space-between;
	// 	padding: 20rpx 0;
	// }

	// .card .bottom .box .lable {
	// 	width: 15%;
	// 	// text-align: right;
	// }

	// .card .bottom .box .content {
	// 	width: 84%;
	// 	text-align: right;
	// }

	// // .top{
	// // 	display: flex;
	// // 	flex-wrap: wrap;
	// // 	justify-content: space-between;
	// // }
	// // .top .box{
	// // 	display: flex;
	// // 	align-items: center;
	// // 	width: 45%;
	// // 	padding: 10rpx 0;
	// // 	border-bottom: 1px solid #F5F5F5;
	// // }
	// // .top .lable{
	// // 	margin-right: 20rpx;
	// // 	width: 120rpx;
	// // 	text-align: right;
	// // }
	// // .bottom .box{
	// // 	display: flex;
	// // 	align-items: center;
	// // 	margin: 10rpx 0;
	// // }
	// // .bottom .lable{
	// // 	margin-right: 20rpx;
	// // 	width: 120rpx;
	// // 	text-align: right;
	// // }

	// .none .none1 {
	// 	font-size: 30rpx;
	// 	text-align: center;
	// 	margin-top: 50rpx;
	// 	color: #999999;
	// }

	// .none2 {
	// 	font-size: 30rpx;
	// 	text-align: center;
	// 	margin-top: 50rpx;
	// 	color: #999999;
	// }

	// .btns {
	// 	display: flex;
	// 	justify-content: space-between;
	// 	align-items: center;
	// 	padding:0 20rpx;
	// 	font-size: 25rpx;
	// }
	// .btns .btn1{
	// 	width: 30%;
	// 	color: white;
	// 	border-radius: 30rpx;
	// 	padding: 10rpx 20rpx;
	// 	text-align: center;
	// }
	// .btns .btn1{
	// 	background-color: #4B60EA;
	// 	margin-left: 70%;
	// }
</style>
