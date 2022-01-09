<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
        <div class="table-page-search-wrapper">
          <a-form layout="inline" @keyup.enter.native="searchQuery">
            <a-row :gutter="24">
              <!-- <a-col :xl="6" :lg="7" :md="8" :sm="24">
                <a-form-item label="创建人">
                  <a-input placeholder="请输入创建人" v-model="queryParam.createBy"></a-input>
                </a-form-item>
              </a-col> -->
              <a-col :xl="10" :lg="11" :md="12" :sm="24">
                <a-form-item label="创建日期">
                  <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
                  <span class="query-group-split-cust"></span>
                  <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
                </a-form-item>
              </a-col>
              <!-- <template v-if="toggleSearchStatus"> -->
                <a-col :xl="6" :lg="7" :md="8" :sm="24">
                  <a-form-item label="成品料号">
                      <a-input placeholder="请输入成品料号" v-model="queryParam.machineSort"></a-input>
                  </a-form-item>
                </a-col>
                <a-col :xl="6" :lg="7" :md="8" :sm="24">
                  <a-form-item label="主料料号">
                    <a-input placeholder="请输入主料料号" v-model="queryParam.mainCode"></a-input>
                  </a-form-item>
                </a-col>
                <a-col :xl="6" :lg="7" :md="8" :sm="24">
                  <a-form-item label="替代料料号">
                    <a-input placeholder="请输入替代料料号" v-model="queryParam.replaceCode"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—替代料')">导出</a-button>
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

    <mesChiefdataReplacematerial-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataReplacematerial-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataReplacematerialModal from './modules/MesChiefdataReplacematerialModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import JDate from '@/components/jeecg/JDate.vue'

  export default {
    name: "MesChiefdataReplacematerialList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      JDate,
      MesChiefdataReplacematerialModal
    },
    data () {
      return {
        description: '主数据—替代料管理页面',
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
            dataIndex: 'createTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          /* {
            title:'类型',
            align:"center",
            dataIndex: 'type_dictText'
          },
          {
            title:'有效标志',
            align:"center",
            dataIndex: 'validToken_dictText'
          },
          {
            title:'工单',
            align:"center",
            dataIndex: 'workDocket'
          }, */
          {
            title:'成品料号',
            align:"center",
            dataIndex: 'machineSort'
          },
          {
            title:'成品规格',
            align:"center",
            dataIndex: 'machineEdition'
          },
          /* {
            title:'备注',
            align:"center",
            dataIndex: 'notes'
          }, */
          {
            title:'主料料号',
            align:"center",
            dataIndex: 'mainCode'
          },
          {
            title:'主料品名',
            align:"center",
            dataIndex: 'mainName'
          },
          {
            title:'主料规格',
            align:"center",
            dataIndex: 'mainGague'
          },
          {
            title:'替代料号',
            align:"center",
            dataIndex: 'replaceCode'
          },
          {
            title:'替代料品名',
            align:"center",
            dataIndex: 'replaceName'
          },
          {
            title:'替代料规格',
            align:"center",
            dataIndex: 'replaceGague'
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
          list: "/chiefdata/mesChiefdataReplacematerial/list",
          delete: "/chiefdata/mesChiefdataReplacematerial/delete",
          deleteBatch: "/chiefdata/mesChiefdataReplacematerial/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataReplacematerial/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataReplacematerial/importExcel",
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