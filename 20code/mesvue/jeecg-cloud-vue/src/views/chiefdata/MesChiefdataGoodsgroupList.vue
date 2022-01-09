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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—产品组')">导出</a-button>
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

    <mesChiefdataGoodsgroup-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataGoodsgroup-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataGoodsgroupModal from './modules/MesChiefdataGoodsgroupModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataGoodsgroupList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataGoodsgroupModal
    },
    data () {
      return {
        description: '主数据—产品组管理页面',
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
            title:'物料组编码',
            align:"center",
            dataIndex: 'groupCode'
          },
          {
            title:'物料组名称',
            align:"center",
            dataIndex: 'groupName'
          },
          {
            title:'物料组类型',
            align:"center",
            dataIndex: 'groupType_dictText'
          },
          {
            title:'工艺名称',
            align:"center",
            dataIndex: 'craftName'
          },
          {
            title:'加工面',
            align:"center",
            dataIndex: 'processSide'
          },
          {
            title:'不良报废标志',
            align:"center",
            dataIndex: 'discardedToken_dictText'
          },
          {
            title:'FQC自动送检',
            align:"center",
            dataIndex: 'fqcAutocheck_dictText'
          },
          {
            title:'送批数量',
            align:"center",
            dataIndex: 'sendChecknum'
          },
          {
            title:'维修上限次数',
            align:"center",
            dataIndex: 'fixLimit'
          },
          {
            title:'管控类型',
            align:"center",
            dataIndex: 'controlType'
          },
          {
            title:'产品条码规则',
            align:"center",
            dataIndex: 'productBarcode'
          },
          {
            title:'小板条码规则',
            align:"center",
            dataIndex: 'smallBarcode'
          },
          {
            title:'联板数',
            align:"center",
            dataIndex: 'linkBoards'
          },
          {
            title:'条码拼板数',
            align:"center",
            dataIndex: 'barcodeBoards'
          },
          {
            title:'库存复检周期',
            align:"center",
            dataIndex: 'stockCheckcycle'
          },
          {
            title:'复检提醒天数',
            align:"center",
            dataIndex: 'checkRemindays'
          },
          {
            title:'老化时长',
            align:"center",
            dataIndex: 'agingHours'
          },
          {
            title:'呆滞周期',
            align:"center",
            dataIndex: 'tranceCycle'
          },
          {
            title:'体积',
            align:"center",
            dataIndex: 'bulk'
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
          list: "/chiefdata/mesChiefdataGoodsgroup/list",
          delete: "/chiefdata/mesChiefdataGoodsgroup/delete",
          deleteBatch: "/chiefdata/mesChiefdataGoodsgroup/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataGoodsgroup/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataGoodsgroup/importExcel",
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