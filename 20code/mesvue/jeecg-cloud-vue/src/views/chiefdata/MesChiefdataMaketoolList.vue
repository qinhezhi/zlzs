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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—制具信息')">导出</a-button>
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

    <mesChiefdataMaketool-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataMaketool-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataMaketoolModal from './modules/MesChiefdataMaketoolModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataMaketoolList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataMaketoolModal
    },
    data () {
      return {
        description: '主数据—制具信息管理页面',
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
            title:'制具SN',
            align:"center",
            dataIndex: 'maketoolSn'
          },
          {
            title:'批次数量',
            align:"center",
            dataIndex: 'batchNum'
          },
          {
            title:'制具料号',
            align:"center",
            dataIndex: 'maketoolCode'
          },
          {
            title:'入库单号',
            align:"center",
            dataIndex: 'inputwareCode'
          },
          {
            title:'供应商',
            align:"center",
            dataIndex: 'supplier'
          },
          {
            title:'制具类型',
            align:"center",
            dataIndex: 'maketoolType'
          },
          {
            title:'制具名称',
            align:"center",
            dataIndex: 'maketoolName'
          },
          {
            title:'制具规格',
            align:"center",
            dataIndex: 'maketoolGague'
          },
          {
            title:'最大使用次数',
            align:"center",
            dataIndex: 'maxUsednum'
          },
          {
            title:'保养次数',
            align:"center",
            dataIndex: 'maintainNum'
          },
          {
            title:'保养提醒次数',
            align:"center",
            dataIndex: 'remindNum'
          },
          {
            title:'周期上限',
            align:"center",
            dataIndex: 'cycleLimit'
          },
          {
            title:'保养周期',
            align:"center",
            dataIndex: 'maintainCycle'
          },
          {
            title:'保养提醒天数',
            align:"center",
            dataIndex: 'remindDays'
          },
          {
            title:'累积使用次数',
            align:"center",
            dataIndex: 'rackupNum'
          },
          {
            title:'左上张力',
            align:"center",
            dataIndex: 'leftupPower'
          },
          {
            title:'右上张力',
            align:"center",
            dataIndex: 'rightupPower'
          },
          {
            title:'中间张力',
            align:"center",
            dataIndex: 'middlePower'
          },
          {
            title:'左下张力',
            align:"center",
            dataIndex: 'leftdownPower'
          },
          {
            title:'右下张力',
            align:"center",
            dataIndex: 'rightdownPower'
          },
          {
            title:'张力差异',
            align:"center",
            dataIndex: 'powerGap'
          },
          {
            title:'厚度',
            align:"center",
            dataIndex: 'thickDegree'
          },
          {
            title:'平整度',
            align:"center",
            dataIndex: 'flattenDegree'
          },
          {
            title:'库位',
            align:"center",
            dataIndex: 'wareSite'
          },
          {
            title:'RoHs标志',
            align:"center",
            dataIndex: 'rohsToken_dictText'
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
          list: "/chiefdata/mesChiefdataMaketool/list",
          delete: "/chiefdata/mesChiefdataMaketool/delete",
          deleteBatch: "/chiefdata/mesChiefdataMaketool/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataMaketool/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataMaketool/importExcel",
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