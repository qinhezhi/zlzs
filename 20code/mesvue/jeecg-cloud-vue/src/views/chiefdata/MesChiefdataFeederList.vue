<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="FEEDERSN">
              <a-input placeholder="请输入FEEDERSN" v-model="queryParam.feederSn"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <!-- <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>
              </a> -->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->
    
    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—FEEDER建档')">导出</a-button>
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

    <mesChiefdataFeeder-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataFeeder-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataFeederModal from './modules/MesChiefdataFeederModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesChiefdataFeederList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataFeederModal
    },
    data () {
      return {
        description: '主数据—FEEDER建档管理页面',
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
            title:'FEEDER SN',
            align:"center",
            dataIndex: 'feederSn'
          },
          {
            title:'批次数量',
            align:"center",
            dataIndex: 'batchNum'
          },
          {
            title:'FEEDER规格',
            align:"center",
            dataIndex: 'feederGague'
          },
          {
            title:'FEEDER类型',
            align:"center",
            dataIndex: 'feederType_dictText'
          },
          {
            title:'FEEDER ID',
            align:"center",
            dataIndex: 'feederId'
          },
          {
            title:'左(单)通道SN',
            align:"center",
            dataIndex: 'leftSnpassage'
          },
          {
            title:'右通道SN',
            align:"center",
            dataIndex: 'rightSnpassage'
          },
          {
            title:'中通道SN',
            align:"center",
            dataIndex: 'middleSnpassage'
          },
          {
            title:'使用点数上限',
            align:"center",
            dataIndex: 'pointnumLimit'
          },
          {
            title:'保养点数',
            align:"center",
            dataIndex: 'maintainPointnum'
          },
          {
            title:'提醒点数',
            align:"center",
            dataIndex: 'remindPointnum'
          },
          {
            title:'使用周期上限',
            align:"center",
            dataIndex: 'cycleLimit'
          },
          {
            title:'保养周期',
            align:"center",
            dataIndex: 'maintainCycle'
          },
          {
            title:'提醒天数',
            align:"center",
            dataIndex: 'remindDays'
          },
          {
            title:'使用点数',
            align:"center",
            dataIndex: 'query1'
          },
          {
            title:'最近保养日期',
            align:"center",
            dataIndex: 'query2'
          },
          {
            title:'保养人',
            align:"center",
            dataIndex: 'query3'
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
          list: "/chiefdata/mesChiefdataFeeder/list",
          delete: "/chiefdata/mesChiefdataFeeder/delete",
          deleteBatch: "/chiefdata/mesChiefdataFeeder/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataFeeder/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataFeeder/importExcel",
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