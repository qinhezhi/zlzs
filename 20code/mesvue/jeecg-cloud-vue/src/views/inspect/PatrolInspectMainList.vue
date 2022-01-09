<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="巡检类型">
              <a-input placeholder="请输入巡检类型" v-model="queryParam.patrolInspectType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="线别">
              <a-input placeholder="请输入线别" v-model="queryParam.lineType"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="班别">
              <a-input placeholder="请输入班别" v-model="queryParam.inspectFrequen"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="巡检日期">
              <j-date placeholder="请选择巡检日期" class="query-group-cust" v-model="queryParam.inspectDate"
                      style="width: 200px"></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
<!--              <a @click="handleToggleSearch" style="margin-left: 8px">-->
<!--                {{ toggleSearchStatus ? '收起' : '展开' }}-->
<!--                <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>-->
<!--              </a>-->
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('巡检模块主表')">导出</a-button>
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
              <a-menu-item @click="showModal(record,record.patrolInspectType)">
                 <a>详情</a>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <patrolInspectMain-modal ref="modalForm" @ok="modalFormOk"></patrolInspectMain-modal>
    <a-modal v-model="visibleDetail" title="巡检记录报告" @ok="visibleDetail = false" width="70%" :footer="null">
      <SMTInspectionRecords :type="type" :reportData="reportData"/>
    </a-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import PatrolInspectMainModal from './modules/PatrolInspectMainModal'
  import SMTInspectionRecords from '@views/inspect/SMTInspectionRecords'
  import JDate from '@comp/jeecg/JDate'

  export default {
    name: "PatrolInspectMainList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      JDate,
      PatrolInspectMainModal,
      SMTInspectionRecords,
      // DIPInspectionRecords,
      // ProductInspectionRecords
    },
    data () {
      return {
        type: '',
        visibleDetail: false,
        reportData: {},
        description: '巡检模块主表管理页面',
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
            title:'创建人',
            align:"center",
            dataIndex: 'createBy'
          },
          {
            title:'创建日期',
            align:"center",
            dataIndex: 'createTime'
          },
          {
            title:'巡检日期',
            align:"center",
            dataIndex: 'inspectDate',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'班别',
            align:"center",
            dataIndex: 'inspectFrequen'
          },
          {
            title:'线别',
            align:"center",
            dataIndex: 'lineType'
          },
          {
            title:'巡检类型',
            align:"center",
            dataIndex: 'patrolInspectType'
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
          list: "/inspect/patrolInspectMain/list",
          delete: "/inspect/patrolInspectMain/delete",
          deleteBatch: "/inspect/patrolInspectMain/deleteBatch",
          exportXlsUrl: "/inspect/patrolInspectMain/exportXls",
          importExcelUrl: "inspect/patrolInspectMain/importExcel",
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
      showModal(record,type) {
        this.type = type
        this.$http.get('/inspect/patrolInspectMain/queryByIds',{
          params:{
            inspectDate:record.inspectDate,
            inspectFrequen:record.inspectFrequen,
            lineType:record.lineType,
          }
        }).then(res=>{
          if (res.success) {
            this.reportData = res.result
            console.log(this.reportData)
          }else{
            this.$message.error(res.message)
          }
          console.log(res)
        })
        this.visibleDetail = true;
      },
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>