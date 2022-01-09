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
                  <a-form-item label="供应商编码">
                    <a-input placeholder="请输入供应商编码" v-model="queryParam.supplierCode"></a-input>
                  </a-form-item>
                </a-col>
                <a-col :xl="6" :lg="7" :md="8" :sm="24">
                  <a-form-item label="供应商名称">
                    <a-input placeholder="请输入供应商名称" v-model="queryParam.supplierName"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—供应商')">导出</a-button>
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

    <mesChiefdataSupplier-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataSupplier-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataSupplierModal from './modules/MesChiefdataSupplierModal'
  import JDate from '@/components/jeecg/JDate.vue'

  export default {
    name: "MesChiefdataSupplierList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      JDate,
      MesChiefdataSupplierModal
    },
    data () {
      return {
        description: '主数据—供应商管理页面',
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
          {
            title:'供应商编码',
            align:"center",
            dataIndex: 'supplierCode'
          },
          {
            title:'供应商名称',
            align:"center",
            dataIndex: 'supplierName'
          },
          {
            title:'供应商组',
            align:"center",
            dataIndex: 'supplierGroup'
          },
          {
            title:'外文名称',
            align:"center",
            dataIndex: 'englishName'
          },
          {
            title:'企业属性',
            align:"center",
            dataIndex: 'companyAttribute'
          },
          {
            title:'供应商户属性',
            align:"center",
            dataIndex: 'supplierAttribute'
          },
          {
            title:'地址',
            align:"center",
            dataIndex: 'address'
          },
          {
            title:'负责人',
            align:"center",
            dataIndex: 'principal'
          },
          {
            title:'电话',
            align:"center",
            dataIndex: 'phone'
          },
          {
            title:'联系人',
            align:"center",
            dataIndex: 'contactPerson'
          },
          {
            title:'联系人电话',
            align:"center",
            dataIndex: 'contactPhone'
          },
          {
            title:'Email地址',
            align:"center",
            dataIndex: 'emailAddress'
          },
          {
            title:'备注',
            align:"center",
            dataIndex: 'notes'
          },
          {
            title:'社会信用代码',
            align:"center",
            dataIndex: 'socialCode'
          },
          {
            title:'开票地址',
            align:"center",
            dataIndex: 'drawAddress'
          },
          {
            title:'开户银行',
            align:"center",
            dataIndex: 'openBank'
          },
          {
            title:'银行账号',
            align:"center",
            dataIndex: 'bankAccount'
          },
          {
            title:'信用额度',
            align:"center",
            dataIndex: 'creditLimits'
          },
          {
            title:'付款条款',
            align:"center",
            dataIndex: 'payItem'
          },
          {
            title:'未清出货金额',
            align:"center",
            dataIndex: 'overdueMoney'
          },
          {
            title:'应收余额',
            align:"center",
            dataIndex: 'receiveableMoney'
          },
          {
            title:'上级渠道',
            align:"center",
            dataIndex: 'superiorChannel'
          },
          {
            title:'上级公司',
            align:"center",
            dataIndex: 'superiorCompany'
          },
          {
            title:'税率',
            align:"center",
            dataIndex: 'taxRate'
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
          list: "/chiefdata/mesChiefdataSupplier/list",
          delete: "/chiefdata/mesChiefdataSupplier/delete",
          deleteBatch: "/chiefdata/mesChiefdataSupplier/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataSupplier/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataSupplier/importExcel",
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