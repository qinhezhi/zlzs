<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">温度曲线</block>
				<view slot="right" @tap="rightClick">添加</view>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请扫描制令单号" name="input" v-model="myFormData.commandBill" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">单号：<text>{{item.commandBill}}</text></view>
						<view class="right" >{{item.tempGraphtype}}</view>
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								开始时间:
							</view>
							<view class="content">
								{{item.startTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								结束时间:
							</view>
							<view class="content">
								{{item.endTime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								温度图片:
							</view>
							<view class="content">
								<image :src="item.tempGraphfile" mode="" style="width: 200rpx;height: 200rpx;"></image>
							</view>
						</view>
						<view class="box">
							<view class="lable">
								备注:
							</view>
							<view class="content" :class="statusList[index]?'unfold':'shrink'" @click.stop="showNote(index)" v-if="item.notes">
								{{item.notes}}
							</view>
							<view class="content" v-else>
								暂无备注
							</view>
						</view>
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
		name: 'temperatureCurve',
		data() {
			return {
				myFormData: {
					commandBill: '' // 输入框查询值  根据制令单号
				},
				list: [], // 列表查询条件
				pageNo: 1, // 列表分页查询
				noDataAvailable: false, // 暂无数据 状态
				noMoreDataAvailable: false,  // 没有更多数据 状态
				statusList: [], // 备注伸展状态
			}
		},
		onShow() {
			this.pageNo = 1;
			this.list = [];
			this.getTemperatureCurveListList(); // 查询温度曲线列表
		},
		onLoad(e) {
			
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getTemperatureCurveListList()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getTemperatureCurveListList()
		},
		methods: {
			// 制造中心-温度曲线-分页列表查询
			getTemperatureCurveListList() {
				uni.showLoading({
					title:'加载中.....',
					mask:true,
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					commandBill: this.myFormData.commandBill
				}
				let _this = this
				this.$http.get('produce/mesTempratureGraph/list', {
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
				this.getTemperatureCurveListList();
				this.myFormData.commandBill = ''
			},
			// 添加
			rightClick() {
				this.$Router.push({
					name: 'temperatureCurveAdd',
				})
			},
			// 备注展开
			showNote(index) {
				this.$set(this.statusList, index, !this.statusList[index]);
				console.log(this.statusList[index])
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
