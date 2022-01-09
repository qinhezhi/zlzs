<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">制令单退料</block>
			</cu-custom>
			<!-- 查询条件 -->
			<view class="fixed" :style="[{animationDelay: 0.1 + 's'}]">
				<form>
					<view class="cu-form-group">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input auto-focus placeholder="请扫描制令单号" name="input" v-model="myFormData.oddNumber"
							@confirm="inputQuery"></input>
					</view>
					<!-- <view class="cu-form-group last">
						<image class="icon" src="../../static/saomiao.png" mode=""></image>
						<input placeholder="请扫描转产制令单号" name="input" v-model="myFormData.newNumber" @confirm="inputQuery"></input>
					</view> -->
				</form>
			</view>
			<!-- 数据列表 -->
			<view class="list">
				<view class="card animation-slide-bottom" v-for="(item,index) in list" :key="index"
					:style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="top">
						<view class="left">制令单号：<text>{{item.commandbillCode}}</text></view>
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
						<view class="box">
							<view class="lable">
								加工面别:
							</view>
							<view class="content remark">
								{{item.processFace}}
							</view>
						</view>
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
						<view class="box">
							<view class="lable">
								预计开工时间:
							</view>
							<view class="content remark">
								{{item.expectBegintime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								预计完工时间:
							</view>
							<view class="content remark">
								{{item.expectFinishtime}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								计划数量:
							</view>
							<view class="content remark">
								{{item.plantNum}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								联板数:
							</view>
							<view class="content remark">
								{{item.linkBoardnum}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								条码拼板数:
							</view>
							<view class="content">
								{{item.barcodeBoardnum}}
							</view>
						</view>
						<view class="box">
							<view class="lable">
								备注:
							</view>
							<view v-if="item.notes" class="content" :class="statusList[index]?'unfold':'shrink'"
								@click.stop="showNote(index)">
								{{item.notes}}
							</view>
							<view v-else>
								暂无数据
							</view>
						</view>
					</view>
					<view class="btns">
						<view class="btn1" @click="showModal(item)">转产</view>
						<view class="btn2" @click="showTurnModal(item)">转线</view>
						<!-- <view class="btn1" @click="goPage('instructionWithdrawDetail',item,'转产')">转产</view> -->
						<view :class="changing == true?'btn2':'tuiliao'"
							@click="goPage('instructionWithdrawDetail',item,'退料')">退料</view>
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
		<view class="cu-modal" :class="modalName">
			<view class="cu-dialog">
				<view class="cu-bar bg-white justify-end">
					<view class="content">扫描转产制令单号</view>
					<view class="action" @tap="hideModal">
						<text type="password" class="cuIcon-close text-red"></text>
					</view>
				</view>
				<view class="padding-xl">
					<view class="cu-form-group">
						<image class="icon" src="../../static/saomiao.png" mode="" style="width: 12px;height: 12px;">
						</image>
						<input v-model="myFormData.newNumber" :focus="ewmFocus" placeholder="请扫描转产制令单号" name="input"
							@confirm="handleEwmModal"></input>
					</view>
				</view>
				<view class="cu-bar bg-white justify-end">
					<view class="action">
						<button class="cu-btn line-blue text-blue" @tap="hideModal">取消</button>
						<button class="cu-btn bg-blue margin-left"
							@tap="goPage('instructionWithdrawDetail',listItem,'转产')">确定</button>

					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		name: 'instructionWithdraw',
		data() {
			return {
				myFormData: {
					oddNumber: '', // 旧制令单
					newNumber: '', // 转厂制令单
				},
				ewmFocus: false,
				modalName: '',
				list: [],
				pageNo: 1,
				noDataAvailable: false,
				noMoreDataAvailable: false,
				statusList: [], // 备注伸展状态
				changing: false,
				listItem: {},
			}
		},
		onShow() {
			uni.removeStorageSync('instructionWithdrawDetailRise')
			this.pageNo = 1
			this.list = []
			this.getMesCommandbillInfoList();

		},
		onLoad(e) {
			uni.$on('transfer', (res) => {
				this.pageNo = 1
				this.list = []
				this.getMesCommandbillInfoList();
			})
		},
		watch: {
			myFormData: {
				handler(newVal) {
					// console.log(newVal)
					if (newVal.oddNumber.trim().length > 0 && newVal.newNumber.trim().length > 0) {
						this.changing = true
					} else {
						this.changing = false
					}
				},
				deep: true
			}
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
			showTurnModal(item){
				this.$Router.push({
					name: 'instructionWithTurn',
					params: {
						produceGrade: item.produceGrade, // 旧制令单
						id:item.id,
						lineType:item.lineType
					}
				})
			},
			showModal(item) {
				this.listItem = item
				this.modalName = 'show'
				this.ewmFocus = true
			},
			hideModal() {
				this.listItem = {}
				this.modalName = ''
				this.myFormData.newNumber = ''
				this.ewmFocus = false
			},
			goPage(page, item, type) {
				if(type === '转产' && this.myFormData.newNumber === item.commandbillCode){
					return this.modal.show({
						type: 'error',
						content: '转入制令单号与转出指令单号相同，请重新输入!'
					})
				}
				if (!page) {
					return false;
				}
				if (type === '转产' && !this.myFormData.newNumber) {
					return this.modal.show({
						type: 'warn',
						content: '请扫描或输入转入指令单号!'
					})
				}
				uni.setStorageSync('instructionWithdrawProduceId', item.produceId);
				uni.setStorageSync('instructionWithdrawId', item.id);
				uni.setStorageSync('instructionWithdrawProduceGrade', item.produceGrade);
				uni.setStorageSync('instructionWithdrawPlantNum', item.plantNum);
				let change = ''
				if (type === '转产') {
					change = 'change'
				} else {
					change = 'withdraw'
				}
				this.$Router.push({
					name: page,
					params: {
						oddNumber: item.commandbillCode, // 旧制令单
						newNumber: this.myFormData.newNumber,
						choice: change
					} // 转产制令单
				})
				this.hideModal()
			},
			// 制造中心-制令单信息-分页列表查询
			getMesCommandbillInfoList() {
				uni.showLoading({
					mask: true,
					title: '加载中.....'
				})
				this.noDataAvailable = false
				this.noMoreDataAvailable = false
				let data = {
					pageNo: this.pageNo,
					pageSize: 5,
					commandbillCode: this.myFormData.oddNumber,
					controlType: '正常',
					state: '未完成',
					// changeState: '0'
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
						_this.modal.show({
							type: 'error',
							content: res.data.message
						})
					}
				})
			},
			// 输入框查询
			inputQuery() {
				console.log(this.myFormData.oddNumber)
				this.pageNo = 1;
				this.list = [];
				this.getMesCommandbillInfoList();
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

			.cu-form-group {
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
						background-image: radial-gradient(circle, #716BA9, #362D85, #57509A);
					}

					.btn2 {
						// margin-left: 430rpx;
						background-image: radial-gradient(circle, #3F55E9, #5F71ED, #7D8CF0);
					}

					.tuiliao {
						// margin-left: 500rpx;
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
