<template>
	<view>
		<scroll-view scroll-y class="page">
			<!-- 头部 -->
			<cu-custom bgColor="bg-rgb" :isBack="true">
				<block slot="backText">返回</block>
				<block slot="content">{{btnType}}保存</block>
			</cu-custom>
			<!-- 数据列表 -->
			<!-- <view class="list"> -->
			<form @submit="onSubmitPrin">
				<view class="card animation-slide-bottom" :style="[{animationDelay: (index + 1)*0.1 + 's'}]">
					<view class="flex">
						<view class="radius">
							<view class="cu-form-group">
								<view class="title">名称: {{objMsg.productName}}</view>
							</view>
						</view>
					</view>

					<view class="cu-form-group margin-xs p-xs mb-sm borderTop">
						<view class="title">工序:{{produceGrade}}</view>
						<view>
							线别: {{lineType}}
						</view>
					</view>
					<view class="cu-form-group flex justify-start margin-xs p-xs mb-sm borderTop">
						<view class="title">客户名称:</view>
						<view>
							<input class="border" placeholder="请输入客户名称" name="cusName" :value="objMsg.client"></input>
						</view>
					</view>
					<view class="flex p-xs mb-sm borderTop">
						<!-- <view class="padding-sm margin-xs radius">抽验数量:</view> -->
						<view class="flex-sub margin-xs radius">
							<!-- <input class="border" type="number" placeholder="" name="rejectionNum2"></input> -->
							<view class="cu-form-group flex justify-start">
								<view class="title">抽检数量:</view>
								<view>
									<input class="border" type="number" placeholder="" name="checkNum"></input>
								</view>
							</view>
						</view>

					</view>
					<view class="cu-list grid col-3">
						<button style="margin: 0" @click="addBadInfo" class="cu-item" :disabled="badInfoList.length >= badPhenomenas.length">
							<text class="lg text-gray cuIcon-add"></text>
							<text>添加不良现象</text>
						</button>
					</view>
					<template v-for="(bad, badIndex) in badInfoList">
						<view class="flex p-xs margin-bottom-sm mb-sm borderTop">
							<view class="flex-sub radius">
								<view class="cu-form-group">
									<label>
										<picker name="bodName" dataType="1" @change="PickerBadChange(badIndex, $event)" :value="bad.index" :range="badPhenomenas">
											<view class="picker">
												不良现象:
												{{badPhenomenas[bad.index]}}
											</view>
										</picker>
									</label>
								</view>
							</view>
							<view class="flex-sub radius">
								<view class="cu-form-group">
									<view class="title">数量：</view>
									<label>
										<input class="border" type="number" placeholder="请输入" name="bodNum" v-model="bad.num"></input>
									</label>
								</view>
							</view>
						</view>

					</template>

					<!-- <view class="shadow animation-slide-bottom" v-for="(child, childIndex) in preservationList" :style="[{animationDelay: (childIndex + 1)*0.1 + 's'}]">
						<view class="flex">
							<view class="flex-twice cu-form-group text-blue margin-xs padding-sm">
								{{child.projectName}}
							</view>
							<view class="cu-form-group border0 text-blue margin-xs padding-sm">
								不良数量：<input class="border" type="number" placeholder="请输入" v-model="child.num"></input>
							</view>
							<view class="cu-form-group border0 margin-xs padding-sm">
								<label><switch @change="handleContentSwitch(childIndex, $event)" :class="child.index?'checked':''" :checked="child.index?true:false"></switch></label>
							</view>
						</view>
					</view> -->
					<view class="cu-form-group align-start" style="padding-top: 10px;">
						<view class="title">拍照上传</view>
						<button @tap="takephoto()" class="cu-btn bg-rgb shadow lg"
							style="width: 100px;">拍照上传</button>
					</view>
					<view class="picture-box">
						<image :src="item" v-for="item in imglist"></image>
						<!-- <view v-for="item in imglist" class="picture"
							:style="{background: 'url(' + item + ')',backgroundSize:'100% auto'}"></view> -->
					</view>
					<view class="bottom">
						<view class="boxs" v-if="btnType !== '抽检'">
							<view class="lable">
								<text class="title" style="background-color: #99CC00;">处理结果：</text>
							</view>
							<view class="content">
								<textarea name="dealResult" style="width: 400rpx;" value="" placeholder="请输入" />
							</view>
						</view>
					</view>
				</view>
				<view class="btns">
					<button form-type="submit" class="cu-btn bg-rgb lg">保存</button>
				</view>
			</form>
			<!-- </view> -->

		</scroll-view>
	</view>
</template>

<script>
	export default {
		/** 抽检 */
		data() {
			const currentDate = this.getDate({
				format: true
			})
			return {
				index: -1,
				badIndex: -1,
				typeArray: ['PCBA外观检验通用规范', '本批首样', '客户特殊要求', '其他'],
				samplingType: ['200pcs以下全检', '200-500pcs抽检20pcs', '500pcs以上按20%比例抽检', 'Ac/Re=0/1'],
				samplingIndex: -1,
				// badPhenomenas: ['极反', '短路', '缺件', '错件', '空焊', '冷焊', '假焊', '刮伤', '脏污', '高跷', '侧立', '浮高', '损件', '偏移', '少锡', '多件', '变形', '针孔', '锡珠', '立牌'],
				badPhenomenas: [],
				badInfoList: [],
				date: currentDate,
				inspectGrade: "",
				materielCode: '',
				list: [],
				preservationList: [
					// {
					// 	badPhenomena: '',
					// 	num: 0,
					// }
				],
				objMsg:{},
				textareaBValue: '',
				projectNames: [],
				produceGrade: '', // 工序
				lineType: '', // 线别
				btnType: '', // btn类型
				commandItem: null, // 制令单信息
				imglist: [],
			}
		},
		onLoad(e) {
			this.objMsg = uni.getStorageSync('chooseCheckDetailObj');
			this.produceGrade = uni.getStorageSync('chooseCheckInspectionGrade');
			this.lineType = uni.getStorageSync('chooseCheckInspectionLineType');
			this.btnType = uni.getStorageSync('chooseCheckInspectionBtnType');
			this.commandItem = uni.getStorageSync('chooseCheckInspectionItem');
			this.qualityTesting()
		},
		methods: {
			takephoto() {
				let that = this
				let maxUpload = 1
				uni.chooseImage({
					count: 1, // 最多可以选择的图片张数，默认1
					sizeType: ['original', 'compressed'], //original 原图，compressed 压缩图，默认二者都有
					sourceType: ['camera', 'album'], //album 从相册选图，camera 使用相机，默认二者都有。如需直接开相机或直接选相册，请只使用一个选项
					success: (res) => {
						console.log(res);
						const tempFilePaths = res.tempFilePaths
						tempFilePaths.forEach(item=>{
							uni.uploadFile({
								url: that.$http.config.baseUrl + 'sys/common/upload',
								filePath: item,
								method: 'POST',
								name: 'file',
								header:{
									'X-Access-Token': uni.getStorageSync('Access-Token')
								},
								success: function(uploadFileRes) {
									that.imglist = []
									that.modal.show({
										type: 'success',
										content: '上传成功!'
									})
									let result = JSON.parse(uploadFileRes.data)
									if(result.success){
										that.imglist = that.imglist.concat([result.message]); //concat追加到数组
									}else{
										that.modal.show({
											type: 'error',
											content: result.message
										})
									}
								}
							});
						})
					}
				});
			},
			addBadInfo(index) {
				this.badInfoList.push({
					badPhenomena: '',
					num: 0,
					index: -1
				})
			},
			PickerBadChange(index,e) {
				this.badInfoList[index].index = e.target.value
			},
			handleContentSwitch(childIndex, e) {
				this.preservationList[childIndex].index = e.detail.value
			},
			getDate(type) {
				const date = new Date();
				let year = date.getFullYear();
				let month = date.getMonth() + 1;
				let day = date.getDate();

				if (type === 'start') {
					year = year - 60;
				} else if (type === 'end') {
					year = year + 2;
				}
				month = month > 9 ? month : '0' + month;;
				day = day > 9 ? day : '0' + day;
				return `${year}-${month}-${day}`;
			},

			qualityTesting() {
				let data = {
					inspectGrade: this.btnType === '抽检' ? '301' : '302',
					materielCode: this.objMsg.materielCode
				}
				this.$http.get('inspect/mesMaterielCheckprojrct/getByGrade', {
					params: data
				}).then(res => {
					if (res.data.success) {
						this.list = res.data.result
						for (let i = 0; i < this.list.length; i++) {
							let data = {
								num: 0,
								txt: '',
								index: true,
								id: this.list[i].id,
								projectName:this.list[i].projectName,
								projectCode:this.list[i].projectCode,
								query2: this.list[i].query2,
							}
							this.badPhenomenas.push(this.list[i].projectName)
							this.projectNames.push(data['projectName'])
							this.preservationList.push(data)
						}
					} else {
						// this.$tip.error(res.data.message)
						this.modal.show({ type:'error', content:res.data.message })
						setTimeout(function() {
							uni.navigateBack({
								delta: 1
							})
						}, 1000);
					}
				})
			},
			onSubmitPrin(e){
				console.log('formval:', e.detail.value)
				let {cusName, checkNum, dealResult} = e.detail.value
				if (cusName.trim().length === 0) {
					this.modal.show({ type:'error', content:'请输入客户名称' })
					return
				}
				if (checkNum.trim().length === 0) {
					this.modal.show({ type:'error', content:'请输入抽验数量' })
					return
				}
				let vals = {
					cusName:cusName,
					checkNum:checkNum,
					dealResult:dealResult,
				}
				uni.showModal({
					title: '提示',
					content: '本次质检是否合格',
					cancelText: '不合格',
					confirmText: '合格',
					success: res => {
						if (res.confirm) {
							this.saveQuailty(vals,'合格')
						}else{
							this.saveQuailty(vals,'不合格')
						}
					}
				})
			},
			saveQuailty(vals,result){
				uni.showModal({
					title: '入库质检',
					content: '是否保存本次入库质检合格记录？',
					cancelText: '取消',
					confirmText: '保存',
					success: res => {
						if (res.confirm) {
							let obj = []
							Object.keys(this.preservationList).forEach(key => {
								obj.push({
									attr1: this.imglist[0],
									mecType:this.objMsg.productName,
									cusName:vals.cusName,
									checkNum:vals.checkNum,
									checkPro: this.preservationList[key].projectName,
									badNum: result === '合格' ? 0 : this.preservationList[key].num,
									checkType: this.btnType,
									commandCode: this.commandItem.commandbillCode,
									commandId: this.commandItem.id,
									dealResult:vals.dealResult,
									lineType: this.lineType,
									result: result,
								})
							})
							this.badInfoList.forEach(item => {
								if (item.index !== -1 && Number(item.num) > 0) {
									obj[item.index].badNum += Number(item.num)
								}
							})
							this.$http.post('inspect/mesChooseCheckLog/batchadd', obj).then(res => {
								if (res.data.success) {
									this.modal.show({ type:'success', content:res.data.message })
									setTimeout(function() {
										uni.navigateBack({
											delta: 1
										})
									}, 1000);
								} else {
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
	.flex-end {
		justify-content: flex-end;
	}
	.border0 {
		border: 0;
	}
	.padding-sm {
		padding: 11px 0;
	}
	.borderTop {
		border-top: 0.5px solid #eee;
	}
	.border {
		border: 0.5px solid #eee;
	}
	.cu-form-group {
		padding: 0.5px 0;
		// min-height: 0;
		.title {
			height: auto;
			text-align: left;
			white-space: nowrap;
		}
	}
	.card {
		// margin: 30rpx;
		box-shadow: 0px 0px 5rpx 2rpx rgba(0, 0, 0, 0.1);
		border-radius: 10rpx;
		padding: 0 30rpx;
		margin-bottom: 100rpx;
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
	.top .left {
			font-size: 28rpx;
			font-family: PingFang SC;
			font-weight: 400;
			color: #485A75;
			line-height: 50rpx;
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
	.boxs{
		display: flex;
		justify-content: space-between;
		padding: 20rpx 0;
		align-items: center;
	}
	.boxs .title{
		font-weight: bold;
		padding: 10rpx;
		border-radius: 10rpx;
		color: white;;
	}
	.boxs input {
		border: 2rpx solid red;
		height: 60rpx;
		padding: 10rpx;
		border-radius: 10rpx;
		font-size: 20rpx;
		color: red;
	}
	.boxs input .input-placeholder{
		color: red;
	}
	uni-textarea{
		margin: 0;
		border: 2rpx solid #F0F0F0;
		padding: 10rpx;
		border-radius: 10rpx;
		font-size: 20rpx;
	}
	.list{
		margin-bottom: 120rpx;
	}
	.btns{
		position: fixed;
		width: 100%;
		padding: 0 16px;
		z-index: 999;
		background: white;
		bottom: 0;
		height: 100rpx;
		line-height: 100rpx;
	}
	.cu-btn{
		width: 100%;
		// margin-left: 50rpx;
	}
	.picture-box {
		width: 100%;
		margin-top: 10px;

		.picture {
			width: 100%;
			height: 200px;
			margin-bottom: 10px;
		}
	}
</style>
