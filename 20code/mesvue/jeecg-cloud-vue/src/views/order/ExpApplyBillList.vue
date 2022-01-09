<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('出口申请单')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
          <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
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
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        :scroll="{ x: 2400 }"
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

    <expApplyBill-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></expApplyBill-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ExpApplyBillModal from './modules/ExpApplyBillModal'



  export default {
    name: "ExpApplyBillList",
    mixins:[JeecgListMixin],
    components: { ExpApplyBillModal },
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
            this.queryParam['expMainId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '出口申请单主表管理页面',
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
          {
            title:'出货单号',
            align:"center",
            dataIndex: 'outBillNo'
          },
          {
            title:'批次号',
            align:"center",
            dataIndex: 'sectionNo'
          },
          /* {
            title:'公司编码',
            align:"center",
            dataIndex: 'companyCode'
          },
          {
            title:'上传时间',
            align:"center",
            dataIndex: 'uploadDate'
          }, */
          {
            title:'物料标记',
            align:"center",
            dataIndex: 'imgExgFlag'
          },
          {
            title:'项号',
            align:"center",
            dataIndex: 'itemNo'
          },
          {
            title:'品名',
            align:"center",
            dataIndex: 'materialName'
          },
         {
           title:'内部料号',
           align:"center",
           dataIndex: 'material'
         },
         {
           title:'规格',
           align:"center",
           dataIndex: 'materialGuige'
         },
          {
            title:'客户料号',
            align:"center",
            dataIndex: 'clientCode'
          },
          {
            title:'商品编码',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'企业单价',
            align:"center",
            dataIndex: 'price'
          },
          {
            title:'企业总价',
            align:"center",
            dataIndex: 'amount'
          },
         /* {
            title:'币制',
            align:"center",
            dataIndex: 'curr'
          },
          {
            title:'企业关键合并key',
            align:"center",
            dataIndex: 'companyMergerKey'
          }, */
          {
            title:'出口日期',
            align:"center",
            dataIndex: 'invoiceDate'
          },
          {
            title:'板数',
            align:"center",
            dataIndex: 'palletNum'
          },
          {
            title:'件数',
            align:"center",
            dataIndex: 'pcs'
          },
          {
            title:'包装种类',
            align:"center",
            dataIndex: 'wrap'
          },
          {
            title:'箱号',
            align:"center",
            dataIndex: 'containerNo'
          },
          {
            title:'企业数量',
            align:"center",
            dataIndex: 'qty'
          },
          {
            title:'净重',
            align:"center",
            dataIndex: 'netWeight'
          },
          {
            title:'毛重',
            align:"center",
            dataIndex: 'grossWeight'
          },
          {
            title:'上传状态',
            align:"center",
            dataIndex: 'expApplyState'
          },
         /* {
            title:'主表id',
            align:"center",
            dataIndex: 'expMainId'
          }, */
          {
            title:'目的国',
            align:"center",
            dataIndex: 'destinationCountry'
          },
          {
            title:'立方数',
            align:"center",
            dataIndex: 'zextendItemField1'
          },
          {
            title:'客户/供应商',
            align:"center",
            dataIndex: 'scmCoc'
          },
          {
            title: '操作',
            fixed:'right',
            dataIndex: 'action',
            align:"center",
            width: 147,
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/order/expApplyMain/listExpApplyBillByMainId",
          delete: "/order/expApplyMain/deleteExpApplyBill",
          deleteBatch: "/order/expApplyMain/deleteBatchExpApplyBill",
          exportXlsUrl: "/order/expApplyMain/exportExpApplyBill",
          importUrl: "order/expApplyMain/importExpApplyBill",
        },
        dictOptions:{
        },

      }
    },
    computed: {
      importExcelUrl(){
        return `${window._CONFIG['domianURL']}/${this.url.importUrl}/${this.mainId}`;
      }
    },
    methods: {
      clearList(){
        this.dataSource=[]
        this.selectedRowKeys=[]
        this.ipagination.current = 1
      },

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>
