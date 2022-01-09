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
      <a-button type="primary" icon="download" @click="handleExportXls('转产记录表')">导出</a-button>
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

    <turnProduceRecord-modal ref="modalForm" @ok="modalFormOk"></turnProduceRecord-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import TurnProduceRecordModal from './modules/TurnProduceRecordModal'

  export default {
    name: "TurnProduceRecordList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      TurnProduceRecordModal
    },
    data () {
      return {
        description: '转产记录表管理页面',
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
            title:'原制令单id',
            align:"center",
            dataIndex: 'commandbillId'
          },
          {
            title:'原制令单code',
            align:"center",
            dataIndex: 'commandbillCode'
          },
          {
            title:'原机种料号',
            align:"center",
            dataIndex: 'mechanismCode'
          },
          {
            title:'原机种名称',
            align:"center",
            dataIndex: 'mechanismName'
          },
          {
            title:'转产制令单id',
            align:"center",
            dataIndex: 'zcommandbillId'
          },
          {
            title:'转产制令单code',
            align:"center",
            dataIndex: 'zcommandbillCode'
          },
          {
            title:'转产机种料号',
            align:"center",
            dataIndex: 'zmechanismCode'
          },
          {
            title:'转产机种名称',
            align:"center",
            dataIndex: 'zmechanismName'
          },
          {
            title:'二维码编号',
            align:"center",
            dataIndex: 'warehouseId'
          },
          {
            title:'物料料号',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'物料名称',
            align:"center",
            dataIndex: 'productName'
          },
          {
            title:'剩余数量',
            align:"center",
            dataIndex: 'surplusNum'
          },
          {
            title:'去向（转产、退料）',
            align:"center",
            dataIndex: 'state'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            // fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/produce/turnProduceRecord/list",
          delete: "/produce/turnProduceRecord/delete",
          deleteBatch: "/produce/turnProduceRecord/deleteBatch",
          exportXlsUrl: "/produce/turnProduceRecord/exportXls",
          importExcelUrl: "produce/turnProduceRecord/importExcel",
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