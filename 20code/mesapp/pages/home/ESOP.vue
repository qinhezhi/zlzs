<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">ESOP</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请输入文件编号" name="input" v-model="myFormData.fileCode" @confirm="inputQuery"></input>
					</view>
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">文件编号：<text>{{item.fileCode}}</text></view>
						<view class="right">{{item.fileName}}</view>
					</view>
					<view class="line"></view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								机种料号:
							</view>
							<view class="content">
								{{item.machineCode}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								机种规格:
							</view>
							<view class="content">
								{{item.machineGague}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								机种名称:
							</view>
							<view class="content">
								{{item.machineName}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								加工面别:
							</view>
							<view class="content">
								{{item.processFace}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								工序名称:
							</view>
							<view class="content">
								{{item.processName}}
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
								ESOP文件:
							</view>
							<view class="content " @click="preview(item.esopFile)">
								<view class="preview">
									预览
								</view>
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
		name: 'ESOP',
		data() {
			return {
				myFormData: {
					fileCode: '' // 输入查询值 根据文件编号
				},
				list: [], // ESOP 列表数据
				pageNo: 1, // 上拉加载 分页
				noDataAvailable: false, // 暂无数据 状态 
				noMoreDataAvailable: false, // 没有更多数据 状态
			}
		},
		onLoad(e) {
			this.getMesConditionEsop(); // 
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMesConditionEsop()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMesConditionEsop()
		},
		methods: {
			// 主数据—ESOP-分页列表查询
			getMesConditionEsop() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					fileCode: this.myFormData.fileCode
				}
				let _this = this
				this.$http.get('chiefdata/mesChiefdataEsop/list', {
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
				this.getMesConditionEsop();
				this.myFormData.fileCode = ''
			},
			preview(esopFile){
				uni.setStorageSync('url',esopFile)
				uni.setStorageSync('name','预览')
				this.$Router.push({
					name: 'webView',
					params:{url:esopFile,name:'预览'}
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
							width: 70%;
							text-align: right;
							color: #191919;
							font-weight: bold;
							word-break: break-all;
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
	.preview{
		width: 40%;
		color: white;
		border-radius: 30rpx;
		padding: 10rpx 20rpx;
		text-align: center;
		background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
		margin-left: 60%;
	}
</style>
