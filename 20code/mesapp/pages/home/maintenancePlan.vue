<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">保养计划</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请扫描设备编号" name="input" v-model="myFormData.deviceCode" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left" >设备编号：<text>{{item.deviceCode}}</text></view>
						<view class="right">{{item.deviceName}}</view>
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								保养内容:
							</view>
							<view class="content">
								{{item.conditionContent}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								保养人:
							</view>
							<view class="content">
								{{item.conditionPerson}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								保养类型:
							</view>
							<view class="content">
								{{item.conditionType}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								计划保养时间:
							</view>
							<view class="content">
								{{item.planTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								保养开始时间:
							</view>
							<view class="content">
								{{item.startTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								保养结束时间:
							</view>
							<view class="content">
								{{item.endTime}}
							</view>
						</view>
					</view>
					<view class="line" v-if="item.startTime == null"></view>
					<view class="btns">
						<view class="btn1" v-if="item.startTime == null" @click="point(item,'start',index)">开始保养</view>
						<view class="btn2" v-if="item.endTime == null" @click="point(item,'end',index)">结束保养</view>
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
		name: 'maintenancePlan',
		data() {
			return {
				myFormData: {
					deviceCode: '' // 输入框查询值  根据设备编号
				},
				list: [], // 保养计划列表
				pageNo: 1, // 上拉加载分页查询
				noDataAvailable: false, // 暂无数据
				noMoreDataAvailable: false, // 没有更多数据
			}
		},
		onLoad(e) {
			this.getMesConditionPlan(); // 查询保养计划
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMesConditionPlan()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMesConditionPlan()
		},
		methods: {
			// 制造中心-保养计划-分页列表查询
			getMesConditionPlan() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					deviceCode: this.myFormData.deviceCode
				}
				let _this = this
				this.$http.get('produce/mesConditionPlan/list', {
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
			inputQuery() {
				this.pageNo = 1;
				this.list = [];
				this.getMesConditionPlan();
				this.myFormData.deviceCode = ''
			},
			//  开始 + 结束
			point(item, str,index) {
				let date = new Date()
				if (str == 'start') {
					uni.showLoading({
						mask:true,
						title:'开始中.....'
					})
					let data = {
						id: item.id,
						startTime: date.getFullYear() + '-' + (date.getMonth() + 1) + '-' + date.getDate() + ' ' + date.getHours() + ':' +
							date.getMinutes() + ':' + date.getSeconds()
					}
					this.$http.put('produce/mesConditionPlan/edit', data).then(res => {
						uni.hideLoading()
						if (res.data.success) {
							// this.$tip.success(res.data.message)
              this.modal.show({ type:'success', content:res.data.message })
							this.pageNo = 1;
							this.list = [];
							this.getMesConditionPlan();
						} else {
							// this.$tip.error(res.data.message)
              this.modal.show({ type:'error', content:res.data.message })
						}
					})
				} else if (str == 'end') {
					uni.showLoading({
						mask:true,
						title:'结束中.....'
					})
					let data = {
						id: item.id,
						endTime: date.getFullYear() + '-' + (date.getMonth() + 1) + '-' + date.getDate() + ' ' + date.getHours() + ':' +
							date.getMinutes() + ':' + date.getSeconds()
					}
					this.$http.put('produce/mesConditionPlan/edit', data).then(res => {
						uni.hideLoading()
						if (res.data.success) {
							// this.$tip.success(res.data.message)
              this.modal.show({ type:'success', content:res.data.message })
							this.pageNo = 1;
							this.list = [];
							this.getMesConditionPlan();
						} else {
							// this.$tip.error(res.data.message)
              this.modal.show({ type:'error', content:res.data.message })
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
						background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
					}

					.btn2 {
						background-image: radial-gradient(circle, #716BA9, #362D85, #57509A);
					}

					.btn3 {
						background-image: radial-gradient(circle, #354D9E, #354D9E, #697BB7);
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
</style>
