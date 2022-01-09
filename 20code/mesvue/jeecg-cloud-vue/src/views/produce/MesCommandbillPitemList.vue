<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('制令单BOM项目')">导出</a-button>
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
        :scroll="{ x: 2500 }"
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

    <mesCommandbillPitem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></mesCommandbillPitem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesCommandbillPitemModal from './modules/MesCommandbillPitemModal'



  export default {
    name: "MesCommandbillPitemList",
    mixins:[JeecgListMixin],
    components: { MesCommandbillPitemModal },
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
            this.queryParam['commandbillId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '制造中心-制令单信息管理页面',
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
          /*{
            title:'物料id',
            align:"center",
            dataIndex: 'materielId'
          },*/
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
            title:'物料',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'物料规格',
            align:"center",
            dataIndex: 'materielGauge'
          },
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
          /*{
            title:'提货数量',
            align:"center",
            dataIndex: 'pickupNum'
          },*/
          /*{
            title:'承诺数量',
            align:"center",
            dataIndex: 'commitNu'
          },*/
          /*{
            title:'工厂id',
            align:"center",
            dataIndex: 'factoryId'
          },*/
          /*{
            title:'工厂编号',
            align:"center",
            dataIndex: 'factoryCode'
          },*/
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
          /*{
            title:'正面用量',
            align:"center",
            dataIndex: 'frontQuantity'
          },*/
          {
            title:'库存数量',
            align:"center",
            dataIndex: 'stockNum'
          },
          {
            title:'已发料',
            align:"center",
            dataIndex: 'deliveryNum'
          },
          {
            title:'已上料',
            align:"center",
            dataIndex: 'unglazeNum'
          },
          {
            title:'已退料',
            align:"center",
            dataIndex: 'withdrawNum'
          },
          {
            title:'发料状态',
            align:"center",
            dataIndex: 'ifDelivery'
          },
          {
            title:'上料状态',
            align:"center",
            dataIndex: 'ifGlaze'
          },
          {
            title:'真实数量',
            align:"center",
            dataIndex: 'realNum'
          },
          /*{
            title:'生产订单id',
            align:"center",
            dataIndex: 'proorderId'
          },*/
          /*{
            title:'生产订单子表id',
            align:"center",
            dataIndex: 'orderitemId'
          },*/
          /*{
            title:'制令单id',
            align:"center",
            dataIndex: 'commandbillId'
          },*/
          {
            title:'制令单号',
            align:"center",
            dataIndex: 'commandbillCode'
          },
          {
            title:'用量',
            align:"center",
            dataIndex: 'quantity'
          },
          /*{
            title:'建议退料数量',
            align:"center",
            dataIndex: 'adviceNum'
          },*/
          {
            title:'实际退料',
            align:"center",
            dataIndex: 'virtualNum'
          },
          {
            title:'消耗数量',
            align:"center",
            dataIndex: 'consumeNum'
          },
          {
            title:'转产数量',
            align:"center",
            dataIndex: 'transformNum'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:'right',
            width:146,
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/produce/mesCommandbillInfo/listMesCommandbillPitemByMainId",
          delete: "/produce/mesCommandbillInfo/deleteMesCommandbillPitem",
          deleteBatch: "/produce/mesCommandbillInfo/deleteBatchMesCommandbillPitem",
          exportXlsUrl: "/produce/mesCommandbillInfo/exportMesCommandbillPitem",
          importUrl: "/produce/mesCommandbillInfo/importMesCommandbillPitem",
        },
        dictOptions:{
         produceGrade:[],
         processFace:[],
         badWriteoff:[],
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
