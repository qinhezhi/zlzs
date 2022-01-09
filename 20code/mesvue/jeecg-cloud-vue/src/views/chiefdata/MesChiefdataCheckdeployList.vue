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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—检验配置')">导出</a-button>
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

    <mesChiefdataCheckdeploy-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataCheckdeploy-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataCheckdeployModal from './modules/MesChiefdataCheckdeployModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataCheckdeployList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataCheckdeployModal
    },
    data () {
      return {
        description: '主数据—检验配置管理页面',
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
            title:'检测阶别',
            align:"center",
            dataIndex: 'checkGrade_dictText'
          },
          {
            title:'检验类型',
            align:"center",
            dataIndex: 'examineType'
          },
          {
            title:'不良品处理',
            align:"center",
            dataIndex: 'badgoodDeal_dictText'
          },
          {
            title:'生成方式',
            align:"center",
            dataIndex: 'createManner_dictText'
          },
          {
            title:'批次划分方式',
            align:"center",
            dataIndex: 'batchDivide'
          },
          {
            title:'对应值(pcs/h)',
            align:"center",
            dataIndex: 'relativeValue'
          },
          {
            title:'判定方式',
            align:"center",
            dataIndex: 'judgeManner_dictText'
          },
          {
            title:'默认标志',
            align:"center",
            dataIndex: 'defaultToken_dictText'
          },
          {
            title:'自动审核',
            align:"center",
            dataIndex: 'autoCheck_dictText'
          },
          {
            title:'加严放宽标志',
            align:"center",
            dataIndex: 'strictWidetoken_dictText'
          },
          {
            title:'加严—>正常',
            align:"center",
            dataIndex: 'strictNormal'
          },
          {
            title:'正常—>放宽',
            align:"center",
            dataIndex: 'normalWide'
          },
          {
            title:'放宽—>正常',
            align:"center",
            dataIndex: 'wideNormal'
          },
          {
            title:'加严不合格批次',
            align:"center",
            dataIndex: 'failedBatch'
          },
          {
            title:'加严计算批次',
            align:"center",
            dataIndex: 'figureBatch'
          },
          {
            title:'单号生成规则',
            align:"center",
            dataIndex: 'codeCreaterule'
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
          list: "/chiefdata/mesChiefdataCheckdeploy/list",
          delete: "/chiefdata/mesChiefdataCheckdeploy/delete",
          deleteBatch: "/chiefdata/mesChiefdataCheckdeploy/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataCheckdeploy/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataCheckdeploy/importExcel",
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