<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('物料凭证项目')">导出</a-button>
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
        :scroll="{ x: 1600,y: 500  }"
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

    <mesCertificateItem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></mesCertificateItem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesCertificateItemModal from './modules/MesCertificateItemModal'



  export default {
    name: "MesCertificateItemList",
    mixins:[JeecgListMixin],
    components: { MesCertificateItemModal },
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
            this.queryParam['perkId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '物料凭证抬头管理页面',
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
            title:'移动编号',
            align:"center",
            dataIndex: 'mobileCode'
          },
          {
            title:'移动类型',
            align:"center",
            dataIndex: 'mobileType'
          },
          {
            title:'料号',
            align:"center",
            dataIndex: 'materielCode'
          },
          {
            title:'名称',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'规格',
            align:"center",
            dataIndex: 'materielGauge'
          },
          {
            title:'数量',
            align:"center",
            dataIndex: 'inputNum'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'inputUnit'
          },
          {
            title:'工厂编号',
            align:"center",
            dataIndex: 'factoryCode'
          },
          {
            title:'工厂',
            align:"center",
            dataIndex: 'factoryName'
          },
          {
            title:'位置',
            align:"center",
            dataIndex: 'storageSite'
          },
          // {
          //   title:'预留编号',
          //   align:"center",
          //   dataIndex: 'reserveCode'
          // },
          // {
          //   title:'已检验',
          //   align:"center",
          //   dataIndex: 'ifInspect_dictText',
          // },
          // {
          //   title:'未入库数量',
          //   align:"center",
          //   dataIndex: 'unstorageNum'
          // },
          // {
          //   title:'已入库',
          //   align:"center",
          //   dataIndex: 'ifStorage'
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
          list: "/storage/mesCertificatePerk/listMesCertificateItemByMainId",
          delete: "/storage/mesCertificatePerk/deleteMesCertificateItem",
          deleteBatch: "/storage/mesCertificatePerk/deleteBatchMesCertificateItem",
          exportXlsUrl: "/storage/mesCertificatePerk/exportMesCertificateItem",
          importUrl: "storage/mesCertificatePerk/importMesCertificateItem",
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
