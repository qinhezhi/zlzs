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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—物料组')">导出</a-button>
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

    <mesChiefdataMaterielgroup-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataMaterielgroup-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataMaterielgroupModal from './modules/MesChiefdataMaterielgroupModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataMaterielgroupList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataMaterielgroupModal
    },
    data () {
      return {
        description: '主数据—物料组管理页面',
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
            title:'物料打印模版',
            align:"center",
            dataIndex: 'materielPrintmodel'
          },
          {
            title:'物料条码规则',
            align:"center",
            dataIndex: 'materielBarcode'
          },
          {
            title:'最小安全库存',
            align:"center",
            dataIndex: 'minStock'
          },
          {
            title:'最大安全库存',
            align:"center",
            dataIndex: 'maxStock'
          },
          {
            title:'保质期',
            align:"center",
            dataIndex: 'shelfLife'
          },
          {
            title:'到期提醒时间',
            align:"center",
            dataIndex: 'duedateRemind'
          },
          {
            title:'MSD管控标志',
            align:"center",
            dataIndex: 'msdControl_dictText'
          },
          {
            title:'MSD规则',
            align:"center",
            dataIndex: 'msdRule'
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
          list: "/chiefdata/mesChiefdataMaterielgroup/list",
          delete: "/chiefdata/mesChiefdataMaterielgroup/delete",
          deleteBatch: "/chiefdata/mesChiefdataMaterielgroup/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataMaterielgroup/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataMaterielgroup/importExcel",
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