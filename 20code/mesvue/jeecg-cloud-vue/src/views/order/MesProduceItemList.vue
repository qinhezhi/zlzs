<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('订单管理—生产订单子表')">导出</a-button>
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
        :scroll="{ x: 1500 }"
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
    <mesProduceItem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></mesProduceItem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesProduceItemModal from './modules/MesProduceItemModal'



  export default {
    name: "MesProduceItemList",
    mixins:[JeecgListMixin],
    components: { MesProduceItemModal },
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
            this.queryParam['proorderId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '订单管理—生产订单管理页面',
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
            title:'物料类型',
            align:"center",
            dataIndex: 'materielType'
          },
          {
            title:'料号',
            align:"center",
            dataIndex: 'materielCode'
          },
          {
            title:'品名',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'物料规格',
            align:"center",
            dataIndex: 'materielGauge'
          },
          {
            title:'物料阶别',
            align:"center",
            dataIndex: 'materielGrade'
          },
          // {
          //   title:'点位',
          //   align:"center",
          //   dataIndex: 'spot'
          // },
          {
            title:'用量',
            align:"center",
            dataIndex: 'quantity'
          },
          // {
          //   title:'反面点位',
          //   align:"center",
          //   dataIndex: 'inverseSpot'
          // },
          // {
          //   title:'反面用量',
          //   align:"center",
          //   dataIndex: 'inverseQuantity'
          // },
          // {
          //   title:'正面点位',
          //   align:"center",
          //   dataIndex: 'frontSpot'
          // },
          // {
          //   title:'正面用量',
          //   align:"center",
          //   dataIndex: 'frontQuantity'
          // },
          {
            title:'需求数量',
            align:"center",
            dataIndex: 'requireNum'
          },
          {
            title:'计量单位',
            align:"center",
            dataIndex: 'countUnit'
          }, 
          {
            title:'库存数量',
            align:"center",
            dataIndex: 'stockNum'
          },
          // {
          //   title:'项目类别',
          //   align:"center",
          //   dataIndex: 'projectSort'
          // },
          // {
          //   title:'工序',
          //   align:"center",
          //   dataIndex: 'process'
          // },
          // {
          //   title:'顺序',
          //   align:"center",
          //   dataIndex: 'sequence'
          // },
          // {
          //   title:'提货数量',
          //   align:"center",
          //   dataIndex: 'pickupNum'
          // },
          // {
          //   title:'承诺数量',
          //   align:"center",
          //   dataIndex: 'commitNum'
          // },
          {
            title:'工厂编号',
            align:"center",
            dataIndex: 'factoryCode'
          },
          {
            title:'工厂名称',
            align:"center",
            dataIndex: 'factoryName'
          },
          {
            title:'库存地点',
            align:"center",
            dataIndex: 'storageSite'
          },
          // {
          //   title:'批次',
          //   align:"center",
          //   dataIndex: 'batchNum'
          // },
          // {
          //   title:'反冲',
          //   align:"center",
          //   dataIndex: 'inverseCharge_dictText',
          // },
          // {
          //   title:'已删除',
          //   align:"center",
          //   dataIndex: 'haveDelete_dictText',
          // },
          // {
          //   title:'最后发货',
          //   align:"center",
          //   dataIndex: 'lastDelivery_dictText',
          // },
          // {
          //   title:'需求日期',
          //   align:"center",
          //   dataIndex: 'requireDate',
          //   customRender:function (text) {
          //     return !text?"":(text.length>10?text.substr(0,10):text)
          //   }
          // },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:'right',
            width:147,
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/order/mesOrderProduce/listMesProduceItemByMainId",
          delete: "/order/mesOrderProduce/deleteMesProduceItem",
          deleteBatch: "/order/mesOrderProduce/deleteBatchMesProduceItem",
          exportXlsUrl: "/order/mesOrderProduce/exportMesProduceItem",
          importUrl: "order/mesOrderProduce/importMesProduceItem",
        },
        dictOptions:{
         orderType:[],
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
