<template>
	<view>
		<cu-custom bgColor="bg-rgb" :isBack="true">
			<block slot="backText">返回</block>
			<block slot="content">新增辅料搅拌</block>
		</cu-custom>
		<form>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.1 + 's'}]">
				<view class="title">辅料SN</view>
				<input :focus="focus_index == 0" placeholder="请输入辅料SN" name="input" type="text" v-model="myFormData.ancillarySn" @confirm="queryByBatchId(myFormData.ancillarySn)"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.2 + 's'}]">
				<view class="title">辅料名称</view>
				<input placeholder="请录入辅料名称" :disabled="true" name="input" type="text" v-model="myFormData.ancillaryName"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.3 + 's'}]">
				<view class="title">辅料料号</view>
				<input placeholder="请录入辅料料号" :disabled="true" name="input" v-model="myFormData.ancillaryCode"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.4 + 's'}]">
				<view class="title">辅料类型</view>
				<input placeholder="请录入辅料类型" :disabled="true" name="input" type="text" v-model="myFormData.ancillaryType"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.5 + 's'}]">
				<view class="title">辅料规格</view>
				<input placeholder="请录入辅料规格" :disabled="true" name="input" type="text" v-model="myFormData.ancillaryGague"></input>
			</view>
			<!-- <view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.6 + 's'}]">
				<view class="title">最大搅拌时间(分钟)</view>
				<input :focus="focus_index == 5" placeholder="请输入最大搅拌时间(分钟)" name="input" type="number" v-model="myFormData.maxStirtime" @confirm="focusNextInput(5)"></input>
			</view> -->
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.7 + 's'}]">
				<view class="title">搅拌上限(分钟)</view>
				<input placeholder="请录入搅拌上限(分钟)" :disabled="true" name="input" type="number" v-model="myFormData.stirLimit"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.8 + 's'}]">
				<view class="title">搅拌时间(分钟)</view>
				<input placeholder="请录入搅拌时间(分钟)" :disabled="true" name="input" type="number" v-model="myFormData.stirTime"></input>
			</view>
			<view class="cu-form-group animation-slide-bottom" :style="[{animationDelay: 0.9 + 's'}]">
				<view class="title">开始搅拌时间</view>
				<view class="" @click="stirBegin">
					{{stirBegintimeString}}
				</view>
			</view>
			<view class="padding flex flex-direction animation-slide-bottom" :style="[{animationDelay:1.1 + 's'}]">
				<button class="cu-btn bg-rgb lg" @click="onSubmit">添加</button>
			</view>
		</form>
		<w-picker :visible.sync="visible1" mode="date" startYear="2017" endYear="2229" :value="myFormData.cleanTime" :current="true"
		 fields="second" @confirm="onConfirm($event,'stirBegintime')" @cancel="onCancel" :disabled-after="false" ref="date1"></w-picker>
	</view>
</template>

<script>
	import wPicker from "@/components/w-picker/w-picker.vue";
	export default {
		components: {
			wPicker
		},
		data() {
			return {
				myFormData: {
					ancillaryCode: '', // 辅料料号
					ancillaryName: '', // 辅料名称
					ancillarySn: '', // 辅料SN
					ancillaryType: '', // 辅料类型
					ancillaryGague: '', // 辅料规格
					// expectFinishtime:'', // 预计结束时间
					stirBegintime: '', //开始搅拌时间
					// maxStirtime: '', // 最大搅拌时间
					operator: uni.getStorageSync('login_user_info').realname, //操作员
					stirLimit: '', // 搅拌上限
					stirTime: '', // 搅拌时间
				},
				stirBegintimeString: '请选择开始搅拌时间',
				visible1: false,
				focus_index:-1
			};
		},
		onLoad: function(option) {},
		methods: {
			queryByBatchId(id){
				if(id){
					this.$http.get('produce/mesAncillarytoolHeat/queryByBatchId', {
						params: {id:id}
					}).then(res => {
						if(res.data.code === 200){
							this.myFormData.ancillaryName = res.data.result.productName
							this.myFormData.ancillaryCode = res.data.result.materielCode
							this.myFormData.ancillaryType = res.data.result.materielType
							this.myFormData.ancillaryGague = res.data.result.unit
							this.myFormData.stirLimit = res.data.result.stirTimelimit
							this.myFormData.stirTime = res.data.result.stirTime
						}else {
							// this.$tip.error(res.data.message)
              this.modal.show({ type:'error', content:res.data.message })
						}
					})
				}
			},
			focusNextInput(index) {
				// var inputs = document.getElementsByTagName("input");
				if (index == 0) {
					if (this.myFormData.ancillarySn.replace(/\s+/g, "") == '') {
						// this.$tip.error('辅料SN不能为空')
            this.modal.show({ type:'error', content:'辅料SN不能为空' })
						return
					}
					let data = {
						ancillarySn: this.myFormData.ancillarySn
					}
					this.$http.get('chiefdata/mesChiefdataAncillarytool/list', {
						params: data
					}).then(res => {
						console.log(res)
						if (res.data.success) {
							// this.list = res.data.result.records[0]
							if (res.data.result.records.length > 0) {
								this.myFormData.ancillaryCode = res.data.result.records[0].ancillaryCode
								this.myFormData.ancillaryName = res.data.result.records[0].ancillaryName
								this.myFormData.ancillaryType = res.data.result.records[0].ancillaryType
								this.myFormData.ancillaryGague = res.data.result.records[0].ancillaryGague
							} else {
								// this.$tip.error('未能找到该辅料')
                this.modal.show({ type:'error', content:'未能找到该辅料' })
							}
						} else {
							// this.$tip.error(res.data.message)
              this.modal.show({ type:'error', content:res.data.message })
						}
					})
					// inputs[index + 5].focus();
					this.focus_index = Number(index) + 5
					return
				}

				if (index == 7) {
					return
				} else {
					this.focus_index = Number(index) + 1
				}
			},
			stirBegin() {
				this.$refs.date1.show()
			},
			onConfirm(e, date) {
				if (date == 'stirBegintime') {
					this.stirBegintimeString = e.value
					this.myFormData.stirBegintime = e.value
				}
			},
			onSubmit() {
				if(!this.myFormData.ancillarySn){
					// return this.$tip.error('请扫描/输入辅料SN!')
          return this.modal.show({ type:'error', content:'请扫描/输入辅料SN!' })
				}
				if(!this.myFormData.stirBegintime){
					// return this.$tip.error('请选择开始搅拌时间!')
          return this.modal.show({ type:'error', content:'请选择开始搅拌时间!' })
				}
				uni.showModal({
					title: '辅料搅拌',
					content: '是否添加？',
					cancelText: '取消',
					confirmText: '添加',
					success: res => {
						if (res.confirm) {
							uni.showLoading({
								mask: true,
								title: '添加中.....'
							})
							if (this.myFormData.ancillarySn.replace(/\s+/g, "") == '') {
								// this.$tip.error('辅料SN不能为空');
                this.modal.show({ type:'error', content:'辅料SN不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.ancillaryName.replace(/\s+/g, "") == '') {
								// this.$tip.error('辅料名称不能为空');
								this.modal.show({ type:'error', content:'辅料名称不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.ancillaryCode.replace(/\s+/g, "") == '') {
								// this.$tip.error('辅料料号不能为空');
								this.modal.show({ type:'error', content:'辅料料号不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.ancillaryType.replace(/\s+/g, "") == '') {
								// this.$tip.error('辅料类型不能为空');
								this.modal.show({ type:'error', content:'辅料类型不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.ancillaryGague.replace(/\s+/g, "") == '') {
								// this.$tip.error('辅料规格不能为空');
								this.modal.show({ type:'error', content:'辅料规格不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.stirLimit.replace(/\s+/g, "") == '') {
								// this.$tip.error('搅拌上限不能为空');
								this.modal.show({ type:'error', content:'搅拌上限不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.stirTime.replace(/\s+/g, "") == '') {
								// this.$tip.error('搅拌时间不能为空');
								this.modal.show({ type:'error', content:'搅拌时间不能为空' })
								uni.hideLoading()
								return false
							} else if (this.myFormData.stirBegintime.replace(/\s+/g, "") == '') {
								// this.$tip.error('开始搅拌时间不能为空');
								this.modal.show({ type:'error', content:'开始搅拌时间不能为空' })
								uni.hideLoading()
								return false
							}
							console.log(this.myFormData)
							let mesTempratureGraph = this.myFormData
							this.$http.post('produce/mesAncillarytoolStir/add', mesTempratureGraph).then(res => {
								console.log(res)
								uni.hideLoading()
								if (res.data.success) {
									// this.$tip.success(res.data.message);
                  this.modal.show({ type:'success', content:res.data.message })
									setTimeout(function() {
										uni.navigateBack({
											delta: 1
										})
									}, 1000);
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
	}
</script>

<style>
	.cu-form-group .title {
		min-width: calc(4em + 15px);
	}

	.btn {
		background-color: rgb(0, 64, 152);
		padding: 10rpx;
		color: white;
		border-radius: 10rpx;
	}

	input {
		text-align: right;
	}
</style>
