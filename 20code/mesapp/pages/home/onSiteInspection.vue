<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">巡检</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{top:CustomBar + 'px'}]">
				<view class="bg-white nav text-center">
					<view class="cu-item" :class="index==TabCur?'text-blue cur':''" v-for="(item,index) in tabNav" :key="index" @tap="tabSelect"
					:data-id="index">
						{{tabNav[index]}}
					</view>
				</view>
			</view>
			<!-- <view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请扫描制令单号编号" name="input" v-model="myFormData.commandbillCode" @confirm="inputQuery"></input>
					</view>
				</form>
			</view> -->
			<view class="cu-modal" :class="modalName=='historyModal'?'show':''">
				<view class="cu-dialog">
					<view class="cu-bar bg-white justify-end">
						<view class="content">巡检历史</view>
						<view class="action" @tap="hideModal">
							<text class="cuIcon-close text-red"></text>
						</view>
					</view>
					<view class="padding-xl">
						<view class="cu-form-group animation-fade" :style="[{animationDelay: '.1s'}]">
							<view class="title">{{inspectFrequen}}</view>
							<view>{{historyTime}}</view>
						</view> 
					</view>
					<view class="cu-bar bg-white justify-end">
						<view class="action">
							<button class="cu-btn line-blue text-blue" @tap="hideModal">取消</button>
							<button class="cu-btn bg-blue margin-left" @tap="hideModal">确定</button>
			
						</view>
					</view>
				</view>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index" 
				 :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">产线类型：<text>{{item.productlineType_dictText}}</text></view>
						<view class="right">{{item.controlType}}</view>
					</view>
					<view class="line">
						
					</view>
					<view class="bottom">
						<view class="box">
							<view class="lable">
								产线名称:
							</view>
							<view class="content">
								{{item.productlineName}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								产线编号:
							</view>
							<view class="content">
								{{item.productlineCode}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								产线负责人:
							</view>
							<view class="content">
								{{item.productlineOfficer}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								PCB电脑IP:
							</view>
							<view class="content">
								{{item.query1}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								状态:
							</view>
							<view class="content">
								{{item.query2}}
							</view>
						</view>
						
					</view>
					<view class="line">
						
					</view>
					<view class="cu-form-group animation-fade">
						<view class="cu-btn line-blue round" @click="getHistory(item, index)">巡检历史</view>
						<view class="cu-btn bg-blue round" @click="goPage('onSiteInspectionQuality',item)">开始巡检</view>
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
		name: 'onSiteInspection',
		data() {
			return {
				TabCur: 0,
				tabNav: ['SMT', 'DIP', '成品组装'],
				myFormData: {
					oddNumber: ''
				},
				list: [],
				pageNo: 1,
				noDataAvailable: false,
				noMoreDataAvailable: false,
				modalName: null,
				inspectFrequen: '',
				historyTime: ''
			}
		},
		onLoad(e) {
			this.getMesCertificatePerkList();
		},
		onPullDownRefresh: function() {
			let _this = this
			_this.pageNo = 1
			_this.list = []
			setTimeout(function() {
				uni.stopPullDownRefresh();
				_this.getMesCertificatePerkList()
			}, 1000);
		},
		onReachBottom: function() {
			let _this = this
			if (this.noDataAvailable == true || this.noMoreDataAvailable == true) {
				return
			}
			_this.pageNo++
			_this.getMesCertificatePerkList()
		},
		methods: {
			hideModal(e) {
				this.modalName = null
			},
			tabSelect(e) {
				this.TabCur = e.currentTarget.dataset.id;
				this.getMesCertificatePerkList();
			},
			getHistory(item, index) {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				let params = {
					pageNo: this.pageNo,
					pageSize: 1,
					lineType: item.productlineCode,
					patrolInspectType: item.productlineType
				}
				this.$http.get('/inspect/patrolInspectMain/list', {
					params
				}).then(res => {
					uni.hideLoading()
					if(res.data.success) {
						console.log('res', this.list)
						res.data.result.records.forEach(item => {
							// Vue.set(this.list[index], inspectFrequen,item.inspectFrequen)
							// Vue.set(this.list[index], historyTime,item.historyTime)
							this.inspectFrequen = item.inspectFrequen
							this.historyTime = item.createTime
						})
						this.modalName = 'historyModal'
					} else {
						this.modal.show({ type:'error', content:res.data.message })
					}
				})
			},
			goPage(page,item) {
				if (!page) {
					return false;
				}
				uni.setStorageSync('onSiteInspectionObj',item)
				this.$Router.push({
					name: page,
					params: {
						type: this.TabCur === 2 ? 'Assembly' :this.tabNav[this.TabCur]
					}
				})
			},
			// 获取产线信息
			getMesCertificatePerkList() {
				uni.showLoading({
					mask:true,
					title:'加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 10000,
					productlineType: this.TabCur === 2 ? 'Assembly' :this.tabNav[this.TabCur]
					// commandbillCode:this.myFormData.oddNumber
				}
				let _this = this
				this.$http.get('chiefdata/mesChiefdataProductline/list', {
					params: data
				}).then(res => {
					uni.hideLoading()
					if (res.data.success) {
						_this.list = res.data.result.records
						_this.list.forEach(item => {
							item.historyTime = null
						})
						// _this.list = _this.list.concat(res.data.result.records);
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
				console.log(this.myFormData.oddNumber)
				this.pageNo = 1;
				this.list=[];
				this.getMesCertificatePerkList();
				this.myFormData.oddNumber = ''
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
</style>
