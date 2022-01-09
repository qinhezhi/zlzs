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
              <a-form-item label="订单名称">
                <a-input placeholder="请输入订单名称" v-model="queryParam.orderName"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('订单管理—采购订单')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button v-if="selectedRowKeys.length" type="danger" style="background:#ff4d4f" @click="uploadCustoms" :loading="btnLoading">生成进口单</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table ref="table" size="middle" bordered rowKey="id" class="" :columns="columns"
        :dataSource="dataSource" :pagination="ipagination" :loading="loading" :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :scroll="{ x: 2100 }"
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

        <span slot="action" slot-scope="text, record" v-if="record.importState === '0'">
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

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="订单管理—采购订单明细" key="1">
        <MesPurchaseItemList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <mesOrderPurchase-modal ref="modalForm" @ok="modalFormOk"></mesOrderPurchase-modal>
  </a-card>
</template>

<script>
  import {
    JeecgListMixin
  } from '@/mixins/JeecgListMixin'
  import MesOrderPurchaseModal from './modules/MesOrderPurchaseModal'
  import {
    getAction
  } from '@/api/manage'
  import MesPurchaseItemList from './MesPurchaseItemList'
  import JDate from '@/components/jeecg/JDate.vue'
  import {
    initDictOptions,
    filterMultiDictText
  } from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'
  import {
    generateImport
  } from '@/api/api'

  export default {
    name: "MesOrderPurchaseList",
    mixins: [JeecgListMixin],
    components: {
      JDate,
      MesPurchaseItemList,
      MesOrderPurchaseModal
    },
    data() {
      return {
        description: '订单管理—采购订单管理页面',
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
          {
            title: '订单编号',
            align: "center",
            dataIndex: 'orderCode'
          },
          {
            title: '订单名称',
            align: "center",
            dataIndex: 'orderName'
          },
          {
            title: '订单类型',
            align: "center",
            dataIndex: 'orderType',
          },
          {
            title: '供应商编号',
            align: "center",
            dataIndex: 'supplierCode'
          },
          {
            title: '供应商名称',
            align: "center",
            dataIndex: 'supplierName'
          },
          {
            title: '凭证日期',
            align: "center",
            dataIndex: 'verifyDate'
          },
          {
            title: '公司编号',
            align: "center",
            dataIndex: 'companyCode'
          },
          {
            title: '公司名称',
            align: "center",
            dataIndex: 'companyName'
          },
          {
            title: '付款条款',
            align: "center",
            dataIndex: 'payItem',
          },
          {
            title: '总价',
            align: "center",
            dataIndex: 'totalPrice',
          },
          {
            title: '货币',
            align: "center",
            dataIndex: 'currency',
          },
          {
            title: '汇率',
            align: "center",
            dataIndex: 'exchangeRate'
          },
          {
            title: '国际贸易条件',
            align: "center",
            dataIndex: 'tradeCondition',
          },
          {
            title: '街道/门牌号',
            align: "center",
            dataIndex: 'receiveAddress'
          },
          {
            title: '电话',
            align: "center",
            dataIndex: 'phone'
          },
          // {
          //   title:'备注',
          //   align:"center",
          //   dataIndex: 'notes'
          // },
          {
            title:'是否生成进口单',
            align:"center",
            dataIndex: 'importState',
            customRender:function (state) {
              return state === '0' ? '否' : '是'
            }
          },
          {
            title: '操作',
            dataIndex: 'action',
            fixed:'right',
            width:147,
            align: "center",
            scopedSlots: {
              customRender: 'action'
            },
          }
        ],
        url: {
          list: "/order/mesOrderPurchase/list",
          delete: "/order/mesOrderPurchase/delete",
          deleteBatch: "/order/mesOrderPurchase/deleteBatch",
          exportXlsUrl: "/order/mesOrderPurchase/exportXls",
          importExcelUrl: "order/mesOrderPurchase/importExcel",
        },
        dictOptions: {
          orderType: [],
          payItem: [],
          currency: [],
          tradeCondition: [],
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
        selectedMainId: '',
         btnLoading:false

      }
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      initDictConfig() {
        initDictOptions('order_type').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'orderType', res.result)
          }
        })
        initDictOptions('pay_item').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'payItem', res.result)
          }
        })
        initDictOptions('current_money').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'currency', res.result)
          }
        })
        initDictOptions('international_tradetype').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'tradeCondition', res.result)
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
      },
      uploadCustoms(){
        this.btnLoading = true
        generateImport({
          purchaseId: this.selectedMainId
        }).then(res =>{
          console.log(res)
          this.btnLoading = false
          if(res.success){
            this.$message.success(res.message);
            this.loadData()
          }else{
            this.$message.error(res.message);
          }
        })
      }


    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
