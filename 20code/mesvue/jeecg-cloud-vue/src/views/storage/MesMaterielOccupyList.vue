<template>
	<a-card :bordered="false">
		<!-- 查询区域 -->
		<div class="table-page-search-wrapper">
			<a-form layout="inline" @keyup.enter.native="searchQuery">
				<a-row :gutter="24">
					<a-col :xl="6" :lg="7" :md="8" :sm="24">
						<a-form-item label="创建人">
							<a-input placeholder="请输入创建人" v-model="queryParam.createBy"></a-input>
						</a-form-item>
					</a-col>
					<a-col :xl="10" :lg="11" :md="12" :sm="24">
						<a-form-item label="创建日期">
							<j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
							<span class="query-group-split-cust"></span>
							<j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
						</a-form-item>
					</a-col>
					<!-- <template v-if="toggleSearchStatus"> -->
					<a-col :xl="6" :lg="7" :md="8" :sm="24">
						<a-form-item label="订单编号">
							<a-input placeholder="请输入订单编号" v-model="queryParam.orderCode"></a-input>
						</a-form-item>
					</a-col>
					<a-col :xl="6" :lg="7" :md="8" :sm="24">
						<a-form-item label="物料料号">
							<a-input placeholder="请输入物料料号" v-model="queryParam.materielCode"></a-input>
						</a-form-item>
					</a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料规格">
              <a-input placeholder="请输入物料规格" v-model="queryParam.materielGague"></a-input>
            </a-form-item>
          </a-col>
					<!-- </template> -->
					<a-col :xl="6" :lg="7" :md="8" :sm="24">
						<span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
							<a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
							<a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
							<a @click="handleToggleSearch" style="margin-left: 8px">
								{{ toggleSearchStatus ? '收起' : '展开' }}
								<a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
							</a>
						</span>
					</a-col>
				</a-row>
			</a-form>
		</div>
		<!-- 查询区域-END -->

		<!-- 操作按钮区域 -->
		<div class="table-operator">
			<a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
			<a-button type="primary" icon="download" @click="handleExportXls('仓库管理-领料清单')">导出</a-button>
			<a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
			 @change="handleImportExcel">
				<a-button type="primary" icon="import">导入</a-button>
			</a-upload>
			<a-dropdown v-if="selectedRowKeys.length > 0">
				<a-menu slot="overlay">
					<a-menu-item key="1" @click="batchDel">
						<a-icon type="delete" />删除</a-menu-item>
				</a-menu>
				<a-button style="margin-left: 8px"> 批量操作
					<a-icon type="down" />
				</a-button>
			</a-dropdown>
		</div>

		<!-- table区域-begin -->
		<div>
			<div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
				<i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
				<a style="margin-left: 24px" @click="onClearSelected">清空</a>
			</div>

			<a-table ref="table" size="middle" bordered rowKey="id" :columns="columns" :dataSource="dataSource" :pagination="ipagination"
			 :loading="loading" :scroll="{ x: 2200,y: 500 }" :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
			 @change="handleTableChange">

				<template slot="htmlSlot" slot-scope="text">
					<div v-html="text"></div>
				</template>
				<template slot="imgSlot" slot-scope="text">
					<span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
					<img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;" />
				</template>
				<template slot="fileSlot" slot-scope="text">
					<span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
					<a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="uploadFile(text)">
						下载
					</a-button>
				</template>

				<span slot="action" slot-scope="text, record">
					<a @click="handleEdit(record)">编辑</a>

					<a-divider type="vertical" />
					<a-dropdown>
						<a class="ant-dropdown-link">更多
							<a-icon type="down" /></a>
						<a-menu slot="overlay">
							<a-menu-item>
								<a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
									<a>删除</a>
								</a-popconfirm>
							</a-menu-item>
						</a-menu>
					</a-dropdown>
				</span>

			</a-table>
		</div>

		<mesMaterielOccupy-modal ref="modalForm" @ok="modalFormOk"></mesMaterielOccupy-modal>
	</a-card>
</template>

<script>
	import '@/assets/less/TableExpand.less'
	import {
		mixinDevice
	} from '@/utils/mixin'
	import {
		JeecgListMixin
	} from '@/mixins/JeecgListMixin'
	import MesMaterielOccupyModal from './modules/MesMaterielOccupyModal'
	import JDate from '@/components/jeecg/JDate.vue'

	export default {
		name: "MesMaterielOccupyList",
		mixins: [JeecgListMixin, mixinDevice],
		components: {
			JDate,
			MesMaterielOccupyModal
		},
		data() {
			return {
				description: '仓库管理-领料清单管理页面',
				// 表头
				columns: [{
						title: '#',
						dataIndex: '',
						key: 'rowIndex',
						width: 60,
						align: "center",
						customRender: function(t, r, index) {
							return parseInt(index) + 1;
						}
					},
					{
						title: '创建人',
						align: "center",
						dataIndex: 'createBy'
					},
					{
						title: '创建日期',
						align: "center",
						dataIndex: 'createTime',
						customRender: function(text) {
							return !text ? "" : (text.length > 10 ? text.substr(0, 10) : text)
						}
					},
					{
						title: '生产单号',
						align: "center",
						dataIndex: 'orderCode'
					},
					{
						title: '客户料号',
						align: "center",
						dataIndex: 'orderName'
					},
					{
						title: '物料料号',
						align: "center",
						dataIndex: 'materielCode'
					},
					{
						title: '品名',
						align: "center",
						dataIndex: 'materielName'
					},
					{
						title: '物料规格',
						align: "center",
						dataIndex: 'materielGague'
					},
          {
          	title: '单位',
          	align: "center",
          	dataIndex: 'unit'
          },
					{
						title: '领用数量',
						align: "center",
						dataIndex: 'occupyNum'
					},
          {
            title: '领用日期',
            align: "center",
            dataIndex: 'occupyTime'
          },
          {
          	title: '发料数量',
          	align: "center",
          	dataIndex: 'sendNum'
          },
          {
          	title: '退料数量',
          	align: "center",
          	dataIndex: 'withdrawNum'
          },
          {
          	title: '转产数量',
          	align: "center",
          	dataIndex: 'transformNum'
          },
					{
						title: '发料人',
						align: "center",
						dataIndex: 'occupyPerson'
					},
					{
						title: '发料时间',
						align: "center",
						dataIndex: 'occupyTime'
					},
					{
						title: '操作',
						dataIndex: 'action',
						align: "center",
						fixed:"right",
						width: 147,
						scopedSlots: {
							customRender: 'action'
						}
					}
				],
				url: {
					list: "/storage/mesMaterielOccupy/list",
					delete: "/storage/mesMaterielOccupy/delete",
					deleteBatch: "/storage/mesMaterielOccupy/deleteBatch",
					exportXlsUrl: "/storage/mesMaterielOccupy/exportXls",
					importExcelUrl: "storage/mesMaterielOccupy/importExcel",
				},
				dictOptions: {},
			}
		},
		computed: {
			importExcelUrl: function() {
				return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
			},
		},
		methods: {
			initDictConfig() {}
		}
	}
</script>
<style scoped>
	@import '~@assets/less/common.less';
</style>
