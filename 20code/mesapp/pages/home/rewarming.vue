<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">辅料回温</block>
				<view slot="right" @tap="rightClick">添加</view>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请输入辅料SN" name="input" v-model="myFormData.ancillarySn" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">辅料SN：<text>{{item.ancillarySn}}</text></view>
						<view class="right">{{item.ancillaryType}}</view>
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								辅料料号:
							</view>
							<view class="content">
								{{item.ancillaryCode}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								辅料名称:
							</view>
							<view class="content">
								{{item.ancillaryName}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								辅料类型:
							</view>
							<view class="content">
								{{item.ancillaryType}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								回温开始时间:
							</view>
							<view class="content">
								{{item.heatBegintime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								回温次数上限:
							</view>
							<view class="content">
								{{item.heatNumlimit}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								回温时间(分钟):
							</view>
							<view class="content">
								{{item.heatTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								已回温次数:
							</view>
							<view class="content">
								{{item.heatedNum}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								最大回温时间:
							</view>
							<view class="content">
								{{item.maxHeatime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								操作员:
							</view>
							<view class="content">
								{{item.operator}}
							</view>
						</view>
						<view class="box" v-if="item.endHeatime">
							<view class="lable">
								回温结束时间:
							</view>
							<view class="content">
								{{item.endHeatime}}
							</view>
						</view>
					</view>
					<view class="line" v-if="!item.endHeatime"></view>
					<view class="btns" v-if="!item.endHeatime">
						<view class="btn1" @click="endTime(item)">回温结束</view>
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
		name: 'rewarming',
		data() {
			return {
				myFormData: {
					ancillarySn: '' // 输入框查询条件  辅料SN
				},
				list: [],  // 辅料回温列表
				pageNo: 1, // 上拉加载 分页
				noDataAvailable: false, // 暂无数据 状态
				noMoreDataAvailable: false, // 没有更多数据 状态
			}
		},
		onShow() {
			this.getMesAncillarytoolHeatList(); // 回温列表查询
		},
		onLoad(e) {
			
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMesAncillarytoolHeatList()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMesAncillarytoolHeatList()
		},
		methods: {
			// 制造中心-辅料回温-分页列表查询
			getMesAncillarytoolHeatList() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noMoreDataAvailable = false;
				this.noDataAvailable = false;
				
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					ancillarySn: this.myFormData.ancillarySn
				}
				let _this = this
				this.$http.get('produce/mesAncillarytoolHeat/list', {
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
				this.getMesAncillarytoolHeatList();
				this.myFormData.ancillarySn = ''
			},
			// 添加
			rightClick() {
				this.$Router.push({
					name: 'rewarmingAdd',
				})

			},
			// 结束搅拌
			endTime(item){
				uni.showModal({
					title:'结束回温',
					content:'是否要结束回温',
					cancelText:'取消',
					confirmText:'确定',
					success: res => {
						if (res.confirm) {
							uni.showLoading({
								mask:true,
								title:'结束中.....'
							})
							let date = new Date()
							let data =item
							this.$http.put('produce/mesAncillarytoolHeat/edit', data).then(res => {
								uni.hideLoading();
								if (res.data.success) {
									this.pageNo = 1;
									this.list = [];
									this.getMesAncillarytoolHeatList()
									// this.$tip.success(res.data.message)
                  this.modal.show({ type:'success', content:res.data.message })
								} else {
									// this.$tip.error(res.data.message)
                  this.modal.show({ type:'error', content:res.data.message })
								}
							})
						}
					}
				})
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
							width: 65%;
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
</style>
