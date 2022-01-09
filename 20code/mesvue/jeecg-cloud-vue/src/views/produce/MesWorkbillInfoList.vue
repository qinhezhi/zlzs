<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="创建人">
              <a-input placeholder="请输入创建人" v-model="queryParam.createBy"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="10" :lg="11" :md="12" :sm="24">
            <a-form-item label="创建日期">
              <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="工单号">
              <a-input placeholder="请输入工单号" v-model="queryParam.workbillCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="机种料号">
              <a-input placeholder="请输入物料料号" v-model="queryParam.mechanismCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="机种名称">
              <a-input placeholder="请输入机种名称" v-model="queryParam.mechanismName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料规格">
              <a-input placeholder="请输入物料规格" v-model="queryParam.gague"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
              </a>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button> -->
      <a-button type="primary" icon="download" @click="handleExportXls('制造中心-工单信息')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
        @change="handleImportExcel">
        <!-- <a-button type="primary" icon="import">导入</a-button> -->
      </a-upload>
      <!-- <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel">
            <a-icon type="delete" />删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作
          <a-icon type="down" />
        </a-button>
      </a-dropdown> -->
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table ref="table" size="middle" bordered rowKey="id" :columns="columns" :dataSource="dataSource" :pagination="ipagination"
        :loading="loading" :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}" class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="uploadFile(text)">
            下载
          </a-button>
        </template>

        <!-- <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多
              <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span> -->

      </a-table>
    </div>

    <mesWorkbillInfo-modal ref="modalForm" @ok="modalFormOk"></mesWorkbillInfo-modal>
  </a-card>
</template>

<script>
  import '@/assets/less/TableExpand.less'
  import {
    mixinDevice
  } from '@/utils/mixin'
  import {
    JeecgListMixin
  } from '@/mixins/JeecgListMixin'
  import MesWorkbillInfoModal from './modules/MesWorkbillInfoModal'
  import JDate from '@/components/jeecg/JDate.vue'
  import {
    filterMultiDictText
  } from '@/components/dict/JDictSelectUtil'

  export default {
    name: "MesWorkbillInfoList",
    mixins: [JeecgListMixin, mixinDevice],
    components: {
      JDate,
      MesWorkbillInfoModal
    },
    data() {
      return {
        description: '制造中心-工单信息管理页面',
        // 表头
        columns: [{
            title: '#',
            dataIndex: '',
            key: 'rowIndex',
            width: 60,
            align: "center",
            customRender: function(t, r, index) {
              return parseInt(index) + 1;
            }
          },
          {
            title: '创建人',
            align: "center",
            dataIndex: 'createBy'
          },
          {
            title: '创建日期',
            align: "center",
            dataIndex: 'createTime',
            customRender: function(text) {
              return !text ? "" : (text.length > 10 ? text.substr(0, 10) : text)
            }
          },
          {
            title: '生产单号',
            align: "center",
            dataIndex: 'produceCode'
          },
          {
            title: '工单号',
            align: "center",
            dataIndex: 'workbillCode'
          },
          // {
          //   title:'线别',
          //   align:"center",
          //   dataIndex: 'lineType'
          // },
          {
            title:'客户',
            align:"center",
            dataIndex: 'client'
          },
          {
            title: '机种料号',
            align: "center",
            dataIndex: 'mechanismCode'
          },
          {
            title: '机种名称',
            align: "center",
            dataIndex: 'mechanismName'
          },
          {
            title: '规格',
            align: "center",
            dataIndex: 'gague'
          },
          {
            title: '机种版本号',
            align: "center",
            dataIndex: 'mechanismEdition'
          },
          {
            title: '工单类型',
            align: "center",
            dataIndex: 'workbillType'
          },
          {
            title: '生产阶别',
            align: "center",
            dataIndex: 'produceGrade'
          },
          {
            title: '计划数量',
            align: "center",
            dataIndex: 'plantNum'
          },
          {
            title: '自动下达制令单',
            align: "center",
            dataIndex: 'automaticCommandbill_dictText'
          },
          {
            title: '首件检测数量',
            align: "center",
            dataIndex: 'firstChecknum'
          },
          {
            title: '预计开工时间',
            align: "center",
            dataIndex: 'expectBegintime'
          },
          {
            title: '实际开工时间',
            align: "center",
            dataIndex: 'realBegintime'
          },
          {
            title: '计划交货时间',
            align: "center",
            dataIndex: 'plantDelivertime'
          },
          {
            title: '预计完工时间',
            align: "center",
            dataIndex: 'expectFinishtime'
          },
          {
            title: '实际完工时间',
            align: "center",
            dataIndex: 'realFinishtime'
          },
          {
            title: '包装顺序管控',
            align: "center",
            dataIndex: 'parcelSequence_dictText'
          },
          {
            title: '号段管控',
            align: "center",
            dataIndex: 'paraControl_dictText'
          },
          {
            title: '号段条码规则',
            align: "center",
            dataIndex: 'paraBarcode'
          },
          {
            title: '固定字符',
            align: "center",
            dataIndex: 'fixedCharacter'
          },
          // {
          //   title:'备注',
          //   align:"center",
          //   dataIndex: 'notes'
          // },
          // {
          //   title: '操作',
          //   dataIndex: 'action',
          //   align: "center",
          //   // fixed:"right",
          //   width: 147,
          //   scopedSlots: {
          //     customRender: 'action'
          //   }
          // }
        ],
        url: {
          list: "/produce/mesWorkbillInfo/list",
          delete: "/produce/mesWorkbillInfo/delete",
          deleteBatch: "/produce/mesWorkbillInfo/deleteBatch",
          exportXlsUrl: "/produce/mesWorkbillInfo/exportXls",
          importExcelUrl: "produce/mesWorkbillInfo/importExcel",
        },
        dictOptions: {},
      }
    },
    computed: {
      importExcelUrl: function() {
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig() {}
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
