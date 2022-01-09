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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—费用设置')">导出</a-button>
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

    <mesChiefdataFundset-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataFundset-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataFundsetModal from './modules/MesChiefdataFundsetModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataFundsetList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataFundsetModal
    },
    data () {
      return {
        description: '主数据—费用设置管理页面',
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
            title:'费用编号',
            align:"center",
            dataIndex: 'fundCode'
          },
          {
            title:'费用名称',
            align:"center",
            dataIndex: 'fundName'
          },
          {
            title:'费用计算公式',
            align:"center",
            dataIndex: 'fundFormula'
          },
          {
            title:'费用科目编码',
            align:"center",
            dataIndex: 'fundSubjectcode'
          },
          {
            title:'费用类型',
            align:"center",
            dataIndex: 'fundType_dictText'
          },
          {
            title:'计费标准',
            align:"center",
            dataIndex: 'payStandard_dictText'
          },
          {
            title:'计费方式',
            align:"center",
            dataIndex: 'payManner_dictText'
          },
          {
            title:'最低费用',
            align:"center",
            dataIndex: 'minFund'
          },
          {
            title:'最高费用',
            align:"center",
            dataIndex: 'maxFund'
          },
          {
            title:'周期单位',
            align:"center",
            dataIndex: 'cycleUnit'
          },
          {
            title:'计费周期',
            align:"center",
            dataIndex: 'payCycle'
          },
          {
            title:'固定计费日',
            align:"center",
            dataIndex: 'settingPayday'
          },
          {
            title:'计费阶梯方式',
            align:"center",
            dataIndex: 'payLadder'
          },
          {
            title:'级差类型',
            align:"center",
            dataIndex: 'gradeType'
          },
          {
            title:'计费条件的SQL语句',
            align:"center",
            dataIndex: 'paySql'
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
          list: "/chiefdata/mesChiefdataFundset/list",
          delete: "/chiefdata/mesChiefdataFundset/delete",
          deleteBatch: "/chiefdata/mesChiefdataFundset/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataFundset/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataFundset/importExcel",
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