<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button v-if="showAddBtn" @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('订单管理—销售订单子表')">导出</a-button>
      <!-- <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
          <a-button type="primary" icon="import">导入</a-button>
      </a-upload> -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        bordered
        rowKey="id"
        :scroll="{x:1680,y:innerHeight/2}"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="uploadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>
          <a-divider type="vertical" />
          <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
            <a>删除</a>
          </a-popconfirm>
        </span>

      </a-table>
    </div>

    <mesSaleItem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId" :isAdd="isAdd"></mesSaleItem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesSaleItemModal from './modules/MesSaleItemModal'



  export default {
    name: "MesSaleItemList",
    mixins:[JeecgListMixin],
    components: { MesSaleItemModal },
    props:{
      mainId:{
        type:String,
        default:'',
        required:false
      }
    },
    watch:{
      mainId:{
        immediate: true,
        handler(val) {
          if(!this.mainId){
            this.clearList()
          }else{
            this.queryParam['saleorderId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '订单管理—销售订单管理页面',
        disableMixinCreated:true,
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },
          // {
          //   title:'行号',
          //   align:"center",
          //   dataIndex: 'rowNum'
          // },
          {
            title:'料号',
            align:"center",
            width:100,
            dataIndex: 'materielCode'
          },
          {
            title:'品名',
            align:"center",
            width:100,
            dataIndex: 'materielName'
          },
          {
            title:'规格',
            align:"center",
            width:100,
            dataIndex: 'materielGauge'
          },
          {
            title:'订单数量',
            align:"center",
            dataIndex: 'orderNum',
            width:100,
          },
          {
            title:'客户料号',
            align:"center",
            dataIndex: 'clientCode',
            width:100,
          },

          {
            title:'商品编码',
            align:"center",
            dataIndex: 'productCode',
            width:100,
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit',
            width:100,
          },
          // {
          //   title:'描述',
          //   align:"center",
          //   dataIndex: 'description'
          // },
          // {
          //   title:'客户物料编号',
          //   align:"center",
          //   dataIndex: 'clientMaterielcode'
          // },
          // {
          //   title:'类别',
          //   align:"center",
          //   dataIndex: 'category'
          // },
          {
            title:'首个日期',
            align:"center",
            dataIndex: 'firstDate',
            width:100,
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'工厂编号',
            align:"center",
            width:100,
            dataIndex: 'factoryCode'
          },
          {
            title:'工厂名称',
            align:"center",
            width:100,
            dataIndex: 'factoryName'
          },
          {
            title:'库存地点',
            align:"center",
            width:100,
            dataIndex: 'storageSite'
          },
          // {
          //   title:'批次',
          //   align:"center",
          //   dataIndex: 'batchNum'
          // },
          {
            title:'类型',
            align:"center",
            width:100,
            dataIndex: 'type'
          },
          {
            title:'金额',
            align:"center",
            width:100,
            dataIndex: 'account'
          },
          {
            title:'货币',
            width:100,
            align:"center",
            dataIndex: 'currency_dictText',
          },
          {
            title:'物料标记',
            align:"center",
            width:100,
            dataIndex: 'imgExgFlag'
          },
          // {
          //   title:'项号',
          //   align:"center",
          //   dataIndex: 'itemNo'
          // },
          // {
          //   title:'批次号',
          //   align:"center",
          //   dataIndex: 'sectionNo'
          // },
          // {
          //   title:'公司编码',
          //   align:"center",
          //   dataIndex: 'companyCode'
          // },
          // {
          //   title:'公司编码',
          //   align:"center",
          //   dataIndex: 'companyCode'
          // },
          {
            title:'板数',
            align:"center",
            width:100,
            dataIndex: 'palletNum'
          },
          {
            title:'件数',
            align:"center",
            width:100,
            dataIndex: 'pcs'
          },
          {
            title:'包装总类',
            align:"center",
            width:100,
            dataIndex: 'wrap'
          },
          {
            title:'箱号',
            align:"center",
            width:100,
            dataIndex: 'containerNo'
          },
          {
            title:'净重',
            align:"center",
            width:100,
            dataIndex: 'netWeight'
          },
          {
            title:'毛重',
            align:"center",
            width:100,
            dataIndex: 'grossWeight'
          },
          {
            title:'立方数',
            align:"center",
            width:100,
            dataIndex: 'zextendItemField1'
          },
          {
            title:'目的国',
            align:"center",
            width:100,
            dataIndex: 'destinationCountry'
          },
          {
            title:'状态',
            align:"center",
            width:100,
            dataIndex: 'state',
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            width:147,
            fixed:'right',
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/order/mesOrderSale/listMesSaleItemByMainId",
          delete: "/order/mesOrderSale/deleteMesSaleItem",
          deleteBatch: "/order/mesOrderSale/deleteBatchMesSaleItem",
          exportXlsUrl: "/order/mesOrderSale/exportMesSaleItem",
          importUrl: "order/mesOrderSale/importMesSaleItem",
        },
        dictOptions:{
         orderType:[],
         currency:[],
        },
        isAdd: false // 是否新增
      }
    },
    computed: {
      importExcelUrl(){
        return `${window._CONFIG['domianURL']}/${this.url.importUrl}/${this.mainId}`;
      },
      showAddBtn() {
        return this.ipagination.total === 0 ? true : false
      }
    },
    methods: {
      clearList(){
        this.dataSource=[]
        this.selectedRowKeys=[]
        this.ipagination.current = 1
      },
      handleAdd: function () {
        this.isAdd = true
        this.$refs.modalForm.add();
        this.$refs.modalForm.title = "新增";
        this.$refs.modalForm.disableSubmit = false;
      },
      handleEdit: function (record) {
        this.isAdd = false
        this.$refs.modalForm.edit(record);
        this.$refs.modalForm.title = "编辑";
        this.$refs.modalForm.disableSubmit = false;
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
