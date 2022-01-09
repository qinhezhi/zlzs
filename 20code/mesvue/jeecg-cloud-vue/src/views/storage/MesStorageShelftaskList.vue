<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('仓库管理—上架/下架任务')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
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
        :scroll="{ x: 2500,y:700 }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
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
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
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

    <mesStorageShelftask-modal ref="modalForm" @ok="modalFormOk"></mesStorageShelftask-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesStorageShelftaskModal from './modules/MesStorageShelftaskModal'

  export default {
    name: "MesStorageShelftaskList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesStorageShelftaskModal
    },
    data () {
      return {
        description: '仓库管理—上架/下架任务管理页面',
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
            title:'上架任务ID',
            align:"center",
            dataIndex: 'upshelfTaskid'
          },
          {
            title:'上架任务行号',
            align:"center",
            dataIndex: 'upshelfRownum'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'state'
          },
          {
            title:'基本行号',
            align:"center",
            dataIndex: 'baseRownum'
          },
          {
            title:'基本单号',
            align:"center",
            dataIndex: 'baseCode'
          },
          {
            title:'基本单据类型',
            align:"center",
            dataIndex: 'baseDockettype'
          },
          {
            title:'产品编号',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'产品名称',
            align:"center",
            dataIndex: 'productName'
          },
          {
            title:'仓库编号',
            align:"center",
            dataIndex: 'wareCode'
          },
          {
            title:'货主编码',
            align:"center",
            dataIndex: 'shipperCode'
          },
          {
            title:'批次号',
            align:"center",
            dataIndex: 'wholeNum'
          },
          {
            title:'源库位编码',
            align:"center",
            dataIndex: 'resourceSitecode'
          },
          {
            title:'源跟踪号',
            align:"center",
            dataIndex: 'resourceNum'
          },
          {
            title:'目标跟踪号',
            align:"center",
            dataIndex: 'targetNum'
          },
          {
            title:'推荐库位',
            align:"center",
            dataIndex: 'recommendWaresite'
          },
          {
            title:'包装编码',
            align:"center",
            dataIndex: 'parcelCode'
          },
          {
            title:'包装单位',
            align:"center",
            dataIndex: 'parcelUnit'
          },
          {
            title:'上架包装数量',
            align:"center",
            dataIndex: 'upshelfParcelnum'
          },
          {
            title:'上架数量',
            align:"center",
            dataIndex: 'upshelfNum'
          },
          {
            title:'上架操作人',
            align:"center",
            dataIndex: 'upshelfOperator'
          },
          {
            title:'上架时间',
            align:"center",
            dataIndex: 'upshelfTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'打印次数',
            align:"center",
            dataIndex: 'printNum'
          },
          {
            title:'备注',
            align:"center",
            dataIndex: 'notes'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/storage/mesStorageShelftask/list",
          delete: "/storage/mesStorageShelftask/delete",
          deleteBatch: "/storage/mesStorageShelftask/deleteBatch",
          exportXlsUrl: "/storage/mesStorageShelftask/exportXls",
          importExcelUrl: "storage/mesStorageShelftask/importExcel",
        },
        dictOptions:{},
      }
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig(){
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>