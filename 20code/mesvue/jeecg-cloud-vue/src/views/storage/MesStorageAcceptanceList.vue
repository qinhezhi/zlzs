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
      <a-button type="primary" icon="download" @click="handleExportXls('仓库管理—验收入库')">导出</a-button>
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
        class="j-table-force-nowrap"
        :scroll="{ x: 2200,y: 500 }"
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

    <mesStorageAcceptance-modal ref="modalForm" @ok="modalFormOk"></mesStorageAcceptance-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesStorageAcceptanceModal from './modules/MesStorageAcceptanceModal'
  import '@/assets/less/TableExpand.less'

  export default {
    name: "MesStorageAcceptanceList",
    mixins:[JeecgListMixin],
    components: {
      MesStorageAcceptanceModal
    },
    data () {
      return {
        description: '仓库管理—验收入库管理页面',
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
            title:'单号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'业务伙伴编号',
            align:"center",
            width: 150,
            dataIndex: 'parterCode'
          },
          {
            title:'业务伙伴名称',
            align:"center",
            width:150,
            dataIndex: 'parterName'
          },
          {
            title:'联系人',
            align:"center",
            dataIndex: 'contactPerson'
          },
          {
            title:'联系电话',
            align:"center",
            dataIndex: 'contactPhone'
          },
          {
            title:'地址',
            align:"center",
            dataIndex: 'address'
          },
          {
            title:'邮箱',
            align:"center",
            dataIndex: 'emialAddress'
          },
          {
            title:'手机',
            align:"center",
            dataIndex: 'mobilePhone'
          },
          {
            title:'货币',
            align:"center",
            dataIndex: 'currency'
          },
          {
            title:'汇率',
            align:"center",
            dataIndex: 'exchangeRate'
          },
          {
            title:'下单日期',
            align:"center",
            dataIndex: 'downDate'
          },
          {
            title:'到期日期',
            align:"center",
            dataIndex: 'dueDate'
          },
          {
            title:'付款条款',
            align:"center",
            dataIndex: 'payBarcode'
          },
          {
            title:'税率',
            align:"center",
            dataIndex: 'taxRate'
          },
          {
            title:'税前金额',
            align:"center",
            dataIndex: 'beforeTaxaccount'
          },
          {
            title:'折扣',
            align:"center",
            dataIndex: 'discount'
          },
          {
            title:'总金额',
            align:"center",
            dataIndex: 'grossAccount'
          },
          {
            title:'外币金额',
            align:"center",
            dataIndex: 'foreignAccount'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'state'
          },
          {
            title:'货主编号',
            align:"center",
            dataIndex: 'shipperCode'
          },
          {
            title:'物流单号',
            align:"center",
            dataIndex: 'logisticalNum'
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
            fixed:'right',
            width:147,
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/storage/mesStorageAcceptance/list",
          delete: "/storage/mesStorageAcceptance/delete",
          deleteBatch: "/storage/mesStorageAcceptance/deleteBatch",
          exportXlsUrl: "/storage/mesStorageAcceptance/exportXls",
          importExcelUrl: "storage/mesStorageAcceptance/importExcel",
        },
        dictOptions:{},
      }
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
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