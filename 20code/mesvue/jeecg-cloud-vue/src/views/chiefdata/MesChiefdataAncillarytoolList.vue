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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—辅料信息')">导出</a-button>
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

    <mesChiefdataAncillarytool-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataAncillarytool-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataAncillarytoolModal from './modules/MesChiefdataAncillarytoolModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataAncillarytoolList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataAncillarytoolModal
    },
    data () {
      return {
        description: '主数据—辅料信息管理页面',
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
            title:'新增方式',
            align:"center",
            dataIndex: 'gainManner_dictText'
          },
          {
            title:'辅料SN',
            align:"center",
            dataIndex: 'ancillarySn'
          },
          {
            title:'批次数量',
            align:"center",
            dataIndex: 'batchNum'
          },
          {
            title:'辅料料号',
            align:"center",
            dataIndex: 'ancillaryCode'
          },
          {
            title:'供应商',
            align:"center",
            dataIndex: 'supplier'
          },
          {
            title:'生产批号',
            align:"center",
            dataIndex: 'produceCode'
          },
          {
            title:'重量(克)',
            align:"center",
            dataIndex: 'weight'
          },
          {
            title:'入库单号',
            align:"center",
            dataIndex: 'inputwareCode'
          },
          {
            title:'RoHs标志',
            align:"center",
            dataIndex: 'rohsToken_dictText'
          },
          {
            title:'辅料类型',
            align:"center",
            dataIndex: 'ancillaryType'
          },
          {
            title:'辅料名称',
            align:"center",
            dataIndex: 'ancillaryName'
          },
          {
            title:'辅料规格',
            align:"center",
            dataIndex: 'ancillaryGague'
          },
          {
            title:'保质期(天)',
            align:"center",
            dataIndex: 'shelfLife'
          },
          {
            title:'品质到期时间',
            align:"center",
            dataIndex: 'dueDate'
          },
          {
            title:'过炉时间(分钟)',
            align:"center",
            dataIndex: 'crossStovetime'
          },
          {
            title:'回温时长(分钟)',
            align:"center",
            dataIndex: 'heatTime'
          },
          {
            title:'开罐保质期(分钟)',
            align:"center",
            dataIndex: 'openShelflife'
          },
          {
            title:'回温次数上限',
            align:"center",
            dataIndex: 'heatNumlimit'
          },
          {
            title:'回温衰减(%)',
            align:"center",
            dataIndex: 'heatDecline'
          },
          {
            title:'搅拌时间(分钟)',
            align:"center",
            dataIndex: 'stirTime'
          },
          {
            title:'生产日期',
            align:"center",
            dataIndex: 'produceDate',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'回温上限时间(分钟)',
            align:"center",
            dataIndex: 'heatTimelimit'
          },
          {
            title:'搅拌上限时间(分钟)',
            align:"center",
            dataIndex: 'stirTimelimit'
          },
          {
            title:'库位',
            align:"center",
            dataIndex: 'wareSite'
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
            // fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/chiefdata/mesChiefdataAncillarytool/list",
          delete: "/chiefdata/mesChiefdataAncillarytool/delete",
          deleteBatch: "/chiefdata/mesChiefdataAncillarytool/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataAncillarytool/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataAncillarytool/importExcel",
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