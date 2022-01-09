<template>
  <a-card :bordered="false" :class="'cust-erp-sub-tab'">
    <!-- 操作按钮区域 -->
    <div class="table-operator" v-if="mainId">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('BOM—数据项')">导出</a-button>
      <a-upload
        name="file"
        :showUploadList="false"
        :multiple="false"
        :headers="tokenHeader"
        :action="importExcelUrl"
        @change="handleImportExcel">
          <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <j-dict-select-tag style="width: 150px;" type="list" v-model="materielGrade" dictCode="produce_grade" placeholder="请选择物料阶别" :triggerChange="true" @change="listByGrade"/>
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
        :scroll="{x:1500}"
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

    <mesChiefdataBomitem-modal ref="modalForm" @ok="modalFormOk" :mainId="mainId"></mesChiefdataBomitem-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataBomitemModal from './modules/MesChiefdataBomitemModal'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"

  export default {
    name: "MesChiefdataBomitemList",
    mixins:[JeecgListMixin],
    components: { MesChiefdataBomitemModal , JDictSelectTag},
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
            this.queryParam['bomId'] = val
            this.loadData(1);
          }
        }
      }
    },
    data () {
      return {
        description: '主数据—BOM管理页面',
        materielGrade:null,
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
            title:'料件类型',
            align:"center",
            dataIndex: 'materielType_dictText',
          },
          {
            title:'商品编码',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'客户料号',
            align:"center",
            dataIndex: 'clientCode'
          },
          {
            title:'内部料号',
            align:"center",
            dataIndex: 'materielCode'
          },
          {
            title:'品名',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'料件规格',
            align:"center",
            dataIndex: 'materielGauge'
          },
          {
            title:'误差',
            align:"center",
            dataIndex: 'differences'
          },
          {
            title:'伏数',
            align:"center",
            dataIndex: 'voltage'
          },
          {
            title:'封装',
            align:"center",
            dataIndex: 'packup'
          },
          {
            title:'物料阶别',
            align:"center",
            dataIndex: 'materielGrade'
          },
          {
            title:'损耗率',
            align:"center",
            dataIndex: 'intangibleRate'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit'
          },
          // {
          //   title:'点位',
          //   align:"center",
          //   dataIndex: 'spot'
          // },
          {
            title:'正面用量',
            align:"center",
            dataIndex: 'quantity'
          },
          // {
          //   title:'净耗',
          //   align:"center",
          //   dataIndex: 'unitConsume'
          // },
		      // {
        //     title:'有形损耗率',
        //     align:"center",
        //     dataIndex: 'wastageRate'
        //   },
          // {
          //   title:'反面点位',
          //   align:"center",
          //   dataIndex: 'inverseSpot'
          // },
          {
            title:'反面用量',
            align:"center",
            dataIndex: 'inverseQuantity'
          },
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
            title:'位号',
            align:"center",
            dataIndex: 'positionNum'
          },
          {
            title:'半成品类型',
            align:"center",
            dataIndex: 'materialType'
          },
         {
            title:'最小包装数',
            align:"center",
            dataIndex: 'packType'
          },

          // {
          //   title:'生产阶别',
          //   align:"center",
          //   dataIndex: 'produceGrade'
          // },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/chiefdata/mesChiefdataBom/listMesChiefdataBomitemByMainId",
          delete: "/chiefdata/mesChiefdataBom/deleteMesChiefdataBomitem",
          deleteBatch: "/chiefdata/mesChiefdataBom/deleteBatchMesChiefdataBomitem",
          exportXlsUrl: "/chiefdata/mesChiefdataBom/exportMesChiefdataBomitem",
          importUrl: "chiefdata/mesChiefdataBom/importMesChiefdataBomitem",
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
      listByGrade(val){
        this.materielGrade = val
        this.queryParam['materielGrade'] = this.materielGrade
        this.loadData(1);
      },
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
