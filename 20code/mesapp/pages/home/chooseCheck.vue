<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">抽检</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请扫描制令单号" name="input" v-model="myFormData.oddNumber" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">制令单号：<text>{{item.commandbillCode}}</text></view>
						<!-- <view class="right">：<text>{{item.}}</text></view> -->
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								工单号:
							</view>
							<view class="content">
								{{item.workbillCode}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								生产阶别:
							</view>
							<view class="content">
								{{item.produceGrade}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								线别:
							</view>
							<view class="content">
								{{item.lineType}}
							</view>
						</view>
						<!-- <view class="box">
							<view class="lable">
								加工面别:
							</view>
							<view class="content remark">
								{{item.processFace}}
							</view>
						</view> -->
						<view class="box">
							<view class="lable">
								机种名称:
							</view>
							<view class="content remark">
								{{item.mechanismName}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								规格:
							</view>
							<view class="content remark">
								{{item.gague}}
							</view>
						</view>
						<!-- <view class="box">
							<view class="lable">
								预计开工时间:
							</view>
							<view class="content remark">
								{{item.expectBegintime}}
							</view>
						</view> -->
						<!-- <view class="box">
							<view class="lable">
								预计完工时间:
							</view>
							<view class="content remark">
								{{item.expectFinishtime}}
							</view>
						</view> -->
						<view class="box">
							<view class="lable">
								计划数量:
							</view>
							<view class="content remark">
								{{item.plantNum}}
							</view>
						</view>
						<!-- <view class="box">
							<view class="lable">
								联板数:
							</view>
							<view class="content remark">
								{{item.linkBoardnum}}
							</view>
						</view> -->
						<!-- <view class="box">
							<view class="lable">
								条码拼板数:
							</view>
							<view class="content">
								{{item.barcodeBoardnum}}
							</view>
						</view> -->
						<view class="box">
							<view class="lable">
								备注:
							</view>
							<view v-if="item.notes" class="content" :class="statusList[index]?'unfold':'shrink'" @click.stop="showNote(index)">
								{{item.notes}}
							</view>
							<view v-else>
								暂无数据
							</view>
						</view>
					</view>
					<view class="btns">
						<view class="btn1" @click="goPage('chooseCheckDetail',item.mechanismCode, item.plantNum, item.lineType, item.produceGrade, '抽检', item)">抽检</view>
						<view class="btn1" @click="goPage('chooseCheckDetail',item.mechanismCode, item.plantNum, item.lineType, item.produceGrade, '抽测', item)">抽测</view>
						<view class="btn1" @click="handleEndCheck(item.id)">结束抽检</view>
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
		name: 'chooseCheck',
		data() {
			return {
				myFormData: {
					oddNumber: ''
				},
				list: [],
				pageNo: 1,
				noDataAvailable: false,
				noMoreDataAvailable: false,
				statusList: [], // 备注伸展状态
			}
		},
		onShow() {
			this.pageNo = 1
			this.list = []
			this.getMesCommandbillInfoList();
		
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMesCommandbillInfoList()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMesCommandbillInfoList()
		},
		methods: {
			goPage(page, id, num, lineType,produceGrade, btnType,item) {
				if (!page) {
					return false;
				}
				uni.setStorageSync('chooseCheckInspectionId',id)
				uni.setStorageSync('chooseCheckInspectionNum',num)
				uni.setStorageSync('chooseCheckInspectionLineType',lineType)
				uni.setStorageSync('chooseCheckInspectionGrade',produceGrade)
				uni.setStorageSync('chooseCheckInspectionBtnType',btnType)
				uni.setStorageSync('chooseCheckInspectionItem',item)
				this.$Router.push({
					name: page
				})
			},
			handleEndCheck(id) {
				uni.showModal({
					title: '结束抽检',
					content: '是否结束抽检？',
					cancelText: '取消',
					confirmText: '确定',
					success: res => {
						if (res.confirm) {
							this.$http.get('produce/mesCommandbillInfo/commitCheck', {params: {id}}).then(res => {
								if (res.data.success) {
									// this.$tip.success(res.data.message);
									this.modal.show({ type:'success', content:res.data.message })
									this.getMesCommandbillInfoList()
									
								} else {
									// this.$tip.error(res.data.message)
									this.modal.show({ type:'error', content:res.data.message })
								}
							})
						}
					}
				})
			},
			// 制造中心-制令单信息-分页列表查询
			getMesCommandbillInfoList() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					commandbillCode: this.myFormData.oddNumber,
					checkState: '未完成'
					// controlType:'正常',
					// state:'未完成',
					// deliveryState: '未完成'
				}
				let _this = this
				this.$http.get('produce/mesCommandbillInfo/list', {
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
				console.log(this.myFormData.oddNumber)
				this.pageNo = 1;
				this.list = [];
				this.getMesCommandbillInfoList();
				this.myFormData.oddNumber = ''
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
					// display: flex;
					// align-items: center;
					// justify-content: space-between;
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
						width: 200rpx;
						height: 64rpx;
						line-height: 50rpx;
						color: white;
						border-radius: 30rpx;
						padding: 10rpx 20rpx;
						text-align: center;
					}
	
					.btn1 {
						// margin-left: 430rpx;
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
