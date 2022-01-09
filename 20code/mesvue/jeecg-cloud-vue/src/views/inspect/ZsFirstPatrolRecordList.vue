<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="10" :lg="11" :md="12" :sm="24">
            <a-form-item label="创建日期">
              <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="产品名称/顾客">
              <a-input placeholder="请输入产品名称/顾客" v-model="queryParam.customer"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="状态号">
                <a-input placeholder="请输入状态号" v-model="queryParam.statusNum"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="判定（OK/NG）">
                <j-dict-select-tag placeholder="请选择判定（OK/NG）" v-model="queryParam.decide" dictCode="zs_inspect_decide"/>
              </a-form-item>
            </a-col>
          </template>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('宗申首、巡、末件检验记录表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button @click="showPrint" type="primary">打印</a-button>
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

    <zsFirstPatrolRecord-modal ref="modalForm" @ok="modalFormOk"></zsFirstPatrolRecord-modal>
    <a-modal v-model="visibleDetail" title="控制器首、巡、末件检验记录表" @ok="handleOk" width="80%" :footer="null">
      <zsReport :reportData="reportData"/>
    </a-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ZsFirstPatrolRecordModal from './modules/ZsFirstPatrolRecordModal'
  import JDictSelectTag from '@/components/dict/JDictSelectTag.vue'
  import JDate from '@/components/jeecg/JDate.vue'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import zsReport from '@/views/inspect/zsReport'

  export default {
    name: "ZsFirstPatrolRecordList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      JDictSelectTag,
      JDate,
      zsReport,
      ZsFirstPatrolRecordModal
    },
    data () {
      return {
        description: '宗申首、巡、末件检验记录表管理页面',
        visibleDetail:false,
        reportData:[],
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
            title:'创建日期',
            align:"center",
            dataIndex: 'createTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'产品名称/顾客',
            align:"center",
            dataIndex: 'customer'
          },
          {
            title:'状态号',
            align:"center",
            dataIndex: 'statusNum'
          },
          {
            title:'数量',
            align:"center",
            dataIndex: 'num'
          },
          {
            title:'分类（首件、巡检、末件）',
            align:"center",
            dataIndex: 'type_dictText'
          },
          {
            title:'物料确认-PCB板',
            align:"center",
            dataIndex: 'project01_dictText'
          },
          {
            title:'物料确认-物料',
            align:"center",
            dataIndex: 'project02_dictText'
          },
          {
            title:'物料确认-BOM表',
            align:"center",
            dataIndex: 'project03_dictText'
          },
          {
            title:'功能确认-焊接效果',
            align:"center",
            dataIndex: 'project04_dictText'
          },
          {
            title:'功能确认-程序烧写',
            align:"center",
            dataIndex: 'project05_dictText'
          },
          {
            title:'功能确认-功能检测',
            align:"center",
            dataIndex: 'project06_dictText'
          },
          {
            title:'功能确认-耐压绝缘',
            align:"center",
            dataIndex: 'project07_dictText'
          },
          {
            title:'功能确认-限流值',
            align:"center",
            dataIndex: 'project08_dictText'
          },
          {
            title:'功能确认-欠压值',
            align:"center",
            dataIndex: 'project09_dictText'
          },
          {
            title:'外观确认-外观尺寸',
            align:"center",
            dataIndex: 'project10_dictText'
          },
          {
            title:'外观确认-线束',
            align:"center",
            dataIndex: 'project11_dictText'
          },
          {
            title:'外观确认-密封效果',
            align:"center",
            dataIndex: 'project12_dictText'
          },
          {
            title:'外观确认-铭牌',
            align:"center",
            dataIndex: 'project13_dictText'
          },
          {
            title:'外观确认-刻字',
            align:"center",
            dataIndex: 'project14_dictText'
          },
          {
            title:'外观确认-包装',
            align:"center",
            dataIndex: 'project15_dictText'
          },
          {
            title:'判定（OK/NG）',
            align:"center",
            dataIndex: 'decide_dictText'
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
          list: "/inspect/zsFirstPatrolRecord/list",
          delete: "/inspect/zsFirstPatrolRecord/delete",
          deleteBatch: "/inspect/zsFirstPatrolRecord/deleteBatch",
          exportXlsUrl: "/inspect/zsFirstPatrolRecord/exportXls",
          importExcelUrl: "inspect/zsFirstPatrolRecord/importExcel",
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
      },
      showPrint(){
        console.log(111,this.selectionRows)
        this.reportData = this.selectionRows
        this.visibleDetail = true
      },
      handleOk(e) {
        this.visibleDetail = false;
      },
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>