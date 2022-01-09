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
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="订单号">
              <a-input placeholder="请输入订单号" v-model="queryParam.orderCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="成品料号">
              <a-input placeholder="请输入成品料号" v-model="queryParam.materielCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="成品规格">
              <a-input placeholder="请输入成品规格" v-model="queryParam.gauge"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="状态">
              <j-dict-select-tag placeholder="请选择状态" v-model="queryParam.state" dictCode="produce_state" />
            </a-form-item>
          </a-col>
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
      <a-button type="primary" icon="download" @click="handleExportXls('订单管理—生产订单')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button @click="handleCreate" type="danger" style="background:#ff4d4f">一键生成制令单</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table ref="table" size="middle" bordered rowKey="id"  :columns="columns"
        :dataSource="dataSource" :scroll="{ x: 2800 }" :pagination="ipagination" :loading="loading" :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :customRow="clickThenSelect" @change="handleTableChange">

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
        <template slot="state" slot-scope="text, record">
          <span v-if="text === '入库完成'">{{record.storageSite + text}}</span>
          <span v-else>{{text}}</span>
        </template>
        <span slot="action" slot-scope="text, record">
          <!-- <a @click="handleEdit(record)">编辑</a> -->

          <!-- <a-divider type="vertical" /> -->
          <a-dropdown>
            <a class="ant-dropdown-link">更多
              <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定打印吗?" @confirm="() => handlePrint(record.id)">
                  <a>打印</a>
                </a-popconfirm>
              </a-menu-item>
              <a-menu-item v-if="record.state === '缺料'">
                <a-popconfirm title="确定锁定库存吗?" @confirm="() => handleReceive(record.id)">
                  <a>锁定库存</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
           <!-- <a-menu slot="overlay">

            </a-menu> -->
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="订单管理—生产订单子表" key="1">
        <MesProduceItemList :mainId="selectedMainId" />
      </a-tab-pane>
      <!-- <a-tab-pane tab="订单管理—生产订单工序子表" key="2" forceRender>
				<MesProduceProcessList :mainId="selectedMainId" />
			</a-tab-pane> -->
    </a-tabs>

    <mesOrderProduce-modal ref="modalForm" @ok="modalFormOk"></mesOrderProduce-modal>
  </a-card>
</template>

<script>
  import {
    JeecgListMixin
  } from '@/mixins/JeecgListMixin'
  import MesOrderProduceModal from './modules/MesOrderProduceModal'
  import {
    getAction
  } from '@/api/manage'
  import MesProduceItemList from './MesProduceItemList'
  import MesProduceProcessList from './MesProduceProcessList'
  import JDate from '@/components/jeecg/JDate.vue'
  import {
    initDictOptions,
    filterMultiDictText
  } from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'
  import {GetaddInstruction,GetPrint, handGetMaterials} from '@/api/api'

  export default {
    name: "MesOrderProduceList",
    mixins: [JeecgListMixin],
    components: {
      JDate,
      MesProduceItemList,
      MesProduceProcessList,
      MesOrderProduceModal
    },
    data() {
      return {
        description: '订单管理—生产订单管理页面',
        // 表头
        columns: [{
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
          // {
          //   title: '销售单号',
          //   align: "center",
          //   dataIndex: 'saleorderCode'
          // },
          // {
          //   title: '销售单名称',
          //   align: "center",
          //   dataIndex: 'saleorderName'
          // },
          {
            title: '订单号',
            align: "center",
            dataIndex: 'orderCode'
          },
          {
            title: '客户料号',
            align: "center",
            dataIndex: 'orderName'
          },
          // {
          //   title: '产品型号',
          //   align: "center",
          //   dataIndex: 'orderType',
          // },
          {
            title: '成品料号',
            align: "center",
            dataIndex: 'materielCode'
          },
         /* {
            title: '客户料号',
            align: "center",
            dataIndex: 'clientCode'
          }, */
          {
            title: '品名',
            align: "center",
            dataIndex: 'materielName'
          },
          {
            title: '成品规格',
            align: "center",
            dataIndex: 'gauge'
          },
          {
            title: '单位',
            align: "center",
            dataIndex: 'unit'
          },
          {
            title: '总数量',
            align: "center",
            dataIndex: 'grossAccount'
          },
          {
            title: '生产阶别',
            align: "center",
            dataIndex: 'produceGrade'
          },
          {
            title: '线别',
            align: "center",
            dataIndex: 'lineSort'
          },
          {
            title: '上料提醒',
            align: "center",
            dataIndex: 'glazeRemind'
          },
          {
            title: '客户',
            align: "center",
            dataIndex: 'client'
          },
          {
            title: '库存地点',
            align: "center",
            dataIndex: 'storageSite'
          },
          {
            title: '工厂编号',
            align: "center",
            dataIndex: 'factoryCode'
          },
          {
            title: '工厂名称',
            align: "center",
            dataIndex: 'factoryName'
          },
          {
            title: '入库数',
            align: "center",
            dataIndex: 'inputNum'
          },
          {
            title: '剩余数',
            align: "center",
            dataIndex: 'remainNum'
          },
          {
            title: '状态',
            align: "center",
            dataIndex: 'state',
            scopedSlots: {
              customRender: 'state'
            },
          },
          {
          	title: '计划开始日期',
          	align: "center",
          	dataIndex: 'planStart'
          },
          {
            title: '计划结束日期',
            align: "center",
            dataIndex: 'planEnd'
          },
          {
          	title: '确认开始日期',
          	align: "center",
          	dataIndex: 'confirmStart'
          },
          // {
          // 	title: '已交货',
          // 	align: "center",
          // 	dataIndex: 'haveDelivery'
          // },
          // {
          // 	title: '基本结束日期',
          // 	align: "center",
          // 	dataIndex: 'baseEnd'
          // },

          {
          	title: '确认结束日期',
          	align: "center",
          	dataIndex: 'confirmEnd'
          },
          // {
          // 	title: '基本开始日期',
          // 	align: "center",
          // 	dataIndex: 'baseStart'
          // },
          // {
          // 	title: '计划下达日期',
          // 	align: "center",
          // 	dataIndex: 'planDownreach'
          // },
          // {
          // 	title: '确认下达日期',
          // 	align: "center",
          // 	dataIndex: 'confirmDownreach'
          // },
          // {
          // 	title: 'MRP管理员编号',
          // 	align: "center",
          // 	dataIndex: 'mrpadminCode'
          // },
          // {
          // 	title: 'MRP管理员名称',
          // 	align: "center",
          // 	dataIndex: 'mrpadminName'
          // },
          // {
          // 	title: '生产管理员编号',
          // 	align: "center",
          // 	dataIndex: 'proadminCode'
          // },
          // {
          // 	title: '生产管理员名称',
          // 	align: "center",
          // 	dataIndex: 'proadminName'
          // },
          // {
          //   title:'备注',
          //   align:"center",
          //   dataIndex: 'notes'
          // },
          {
            title: '操作',
            dataIndex: 'action',
            align: "center",
            fixed:'right',
            width:147,
            scopedSlots: {
              customRender: 'action'
            },
          }
        ],
        url: {
          list: "/order/mesOrderProduce/list",
          delete: "/order/mesOrderProduce/delete",
          deleteBatch: "/order/mesOrderProduce/deleteBatch",
          exportXlsUrl: "/order/mesOrderProduce/exportXls",
          importExcelUrl: "order/mesOrderProduce/importExcel",
        },
        dictOptions: {
          orderType: [],
        },
        /* 分页参数 */
        ipagination: {
          current: 1,
          pageSize: 5,
          pageSizeOptions: ['5', '10', '50'],
          showTotal: (total, range) => {
            return range[0] + "-" + range[1] + " 共" + total + "条"
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0
        },
        selectedMainId: ''

      }
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      handleReceive(id) {
        handGetMaterials({id}).then(res =>{
          if (res.success) {
            this.$message.success(res.message)
            this.loadData()
          }else{
            this.$message.error(res.message)
          }
        })
      },
      // 打印
      handlePrint(id){
        GetPrint({
          id: id
        }).then(res =>{
          if (res.success) {
            this.$message.success(res.message)
          }else{
            this.$message.error(res.message)
          }
        })
      },
      // 意见生产制令单
      handleCreate(){
        console.log(this.selectedMainId)
        GetaddInstruction({
          id: this.selectedMainId
        }).then(res =>{
          if (res.success) {
            this.$message.success(res.message)
          }else{
            this.$message.error(res.message)
          }
        })
      },
      initDictConfig() {
        initDictOptions('order_type').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'orderType', res.result)
          }
        })
      },
      clickThenSelect(record) {
        return {
          on: {
            click: () => {
              this.onSelectChange(record.id.split(","), [record]);
            }
          }
        }
      },
      onClearSelected() {
        this.selectedRowKeys = [];
        this.selectionRows = [];
        this.selectedMainId = ''
      },
      onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedMainId = selectedRowKeys[0]
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
      },
      loadData(arg) {
        if (!this.url.list) {
          this.$message.error("请设置url.list属性!")
          return
        }
        //加载数据 若传入参数1则加载第一页的内容
        if (arg === 1) {
          this.ipagination.current = 1;
        }
        this.onClearSelected()
        var params = this.getQueryParams(); //查询条件
        this.loading = true;
        getAction(this.url.list, params).then((res) => {
          if (res.success) {
            this.dataSource = res.result.records;
            this.ipagination.total = res.result.total;
          }
          if (res.code === 510) {
            this.$message.warning(res.message)
          }
          this.loading = false;
        })
      }

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
