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
          <!-- <template v-if="toggleSearchStatus"> -->
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料/产品SN">
                <a-input placeholder="请输入物料/产品SN" v-model="queryParam.matproSn"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料料号">
                <a-input placeholder="请输入物料料号" v-model="queryParam.materielCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料名称">
                <a-input placeholder="请输入物料名称" v-model="queryParam.materielName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料规格">
                <a-input placeholder="请输入物料规格" v-model="queryParam.materielGague"></a-input>
              </a-form-item>
            </a-col>
          <!-- </template> -->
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
      <a-button type="primary" icon="download" @click="handleExportXls('质检中心-不良处理')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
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
        class="j-table-force-nowrap"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
        :customRow="clickThenSelect"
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

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="检验不良信息" key="1" >
        <MesBadnessInfoList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <mesBadnessHandle-modal ref="modalForm" @ok="modalFormOk"></mesBadnessHandle-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesBadnessHandleModal from './modules/MesBadnessHandleModal'
  import { getAction } from '@/api/manage'
  import MesBadnessInfoList from './MesBadnessInfoList'
  import JDate from '@/components/jeecg/JDate.vue'
  import {initDictOptions,filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'

  export default {
    name: "MesBadnessHandleList",
    mixins:[JeecgListMixin],
    components: {
      JDate,
      MesBadnessInfoList,
      MesBadnessHandleModal
    },
    data () {
      return {
        description: '质检中心-不良处理管理页面',
        // 表头
        columns: [
          {
            title:'创建人',
            align:"center",
            dataIndex: 'createBy'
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
            title:'检验单号',
            align:"center",
            dataIndex: 'inspectCode'
          },
          {
            title:'单号名称',
            align:"center",
            dataIndex: 'matproSn'
          },
          {
            title:'检测阶别',
            align:"center",
            dataIndex: 'inspectGrade'
          },
          {
            title:'物料料号',
            align:"center",
            dataIndex: 'materielCode'
          },
          {
            title:'物料名称',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'物料规格',
            align:"center",
            dataIndex: 'materielGague'
          },
          {
            title:'检测数量',
            align:"center",
            dataIndex: 'inspectNum'
          },
          {
            title:'不良数量',
            align:"center",
            dataIndex: 'badNum'
          },
          {
            title:'不良率',
            align:"center",
            dataIndex: 'badRate'
          },
          {
            title:'检验合格',
            align:"center",
            dataIndex: 'inspectQualify',
          },
          {
            title:'处理方式',
            align:"center",
            dataIndex: 'handleWay'
          },
          // {
          //   title:'关联单号',
          //   align:"center",
          //   dataIndex: 'relatedCode'
          // },
          {
            title:'替换SN',
            align:"center",
            dataIndex: 'replaceSn'
          },
          {
            title:'维修内容',
            align:"center",
            dataIndex: 'repairContent'
          },
          {
            title:'检验员',
            align:"center",
            dataIndex: 'inspectPerson'
          },
          {
            title:'审核',
            align:"center",
            dataIndex: 'verify'
          },
          {
            title:'受理人',
            align:"center",
            dataIndex: 'dealPerosn'
          },
          {
            title:'受理时间',
            align:"center",
            dataIndex: 'dealTime'
          },
          {
            title:'原因分析及处理措施',
            align:"center",
            dataIndex: 'reasonAnalyze'
          },
          {
            title:'效果确认及描述',
            align:"center",
            dataIndex: 'effectConfirm'
          },
          {
            title:'确认人',
            align:"center",
            dataIndex: 'confirmPerson'
          },
          {
            title:'确认时间',
            align:"center",
            dataIndex: 'confirmTime'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/inspect/mesBadnessHandle/list",
          delete: "/inspect/mesBadnessHandle/delete",
          deleteBatch: "/inspect/mesBadnessHandle/deleteBatch",
          exportXlsUrl: "/inspect/mesBadnessHandle/exportXls",
          importExcelUrl: "inspect/mesBadnessHandle/importExcel",
        },
        dictOptions:{
         inspectQualify:[],
        },
        /* 分页参数 */
        ipagination:{
          current: 1,
          pageSize: 5,
          pageSizeOptions: ['5', '10', '50'],
          showTotal: (total, range) => {
            return range[0] + "-" + range[1] + " 共" + total + "条"
          },
          showQuickJumper: true,
          showSizeChanger: true,
          total: 0
        },
        selectedMainId:''

      }
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      initDictConfig(){
        initDictOptions('yn').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'inspectQualify', res.result)
          }
        })
      },
      clickThenSelect(record) {
        return {
          on: {
            click: () => {
              this.onSelectChange(record.id.split(","), [record]);
            }
          }
        }
      },
      onClearSelected() {
        this.selectedRowKeys = [];
        this.selectionRows = [];
        this.selectedMainId=''
      },
      onSelectChange(selectedRowKeys, selectionRows) {
        this.selectedMainId=selectedRowKeys[0]
        this.selectedRowKeys = selectedRowKeys;
        this.selectionRows = selectionRows;
      },
      loadData(arg) {
        if(!this.url.list){
          this.$message.error("请设置url.list属性!")
          return
        }
        //加载数据 若传入参数1则加载第一页的内容
        if (arg === 1) {
          this.ipagination.current = 1;
        }
        this.onClearSelected()
        var params = this.getQueryParams();//查询条件
        this.loading = true;
        getAction(this.url.list, params).then((res) => {
          if (res.success) {
            this.dataSource = res.result.records;
            this.ipagination.total = res.result.total;
          }
          if(res.code===510){
            this.$message.warning(res.message)
          }
          this.loading = false;
        })
      }

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>