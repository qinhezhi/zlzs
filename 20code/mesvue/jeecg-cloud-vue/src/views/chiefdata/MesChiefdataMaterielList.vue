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
               <a-form-item label="客户料号">
                 <a-input placeholder="请输入客户料号" v-model="queryParam.query2"></a-input>
               </a-form-item>
             </a-col>
               <a-col :xl="6" :lg="7" :md="8" :sm="24">
                 <a-form-item label="料号">
                   <a-input placeholder="请输入料号" v-model="queryParam.materielCode"></a-input>
                 </a-form-item>
               </a-col>
               <a-col :xl="6" :lg="7" :md="8" :sm="24">
                 <a-form-item label="品名">
                   <a-input placeholder="请输入品名" v-model="queryParam.productName"></a-input>
                 </a-form-item>
               </a-col>
			   <a-col :xl="6" :lg="7" :md="8" :sm="24">
			     <a-form-item label="规格">
			       <a-input placeholder="请输入规格" v-model="queryParam.gauge"></a-input>
			     </a-form-item>
			   </a-col>
               <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="线别">
              <j-dict-select-tag placeholder="请选择线别" v-model="queryParam.mgroupCode" dictCode="mgroup_code"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料类型">
              <j-dict-select-tag placeholder="请选择物料类型" v-model="queryParam.materielType" dictCode="materiel_type"/>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="客户">
              <a-input placeholder="请输入客户" v-model="queryParam.client"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—物料')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
      <a-button type="danger" @click="uploadCustoms" :loading="btnLoading" style="background:#ff4d4f">上传关务系统</a-button>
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

    <mesChiefdataMateriel-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataMateriel-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataMaterielModal from './modules/MesChiefdataMaterielModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'
  import JDate from '@/components/jeecg/JDate.vue'
  import {importMaterielSqlServer} from '@/api/api'

  export default {
    name: "MesChiefdataMaterielList",
    mixins:[JeecgListMixin],
    components: {
      JDate,
      MesChiefdataMaterielModal
    },
    data () {
      return {
        description: '主数据—物料管理页面',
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
            title:'客户料号',
            align:"center",
            dataIndex: 'query2'
          },
          {
            title:'料号',
            align:"center",
            dataIndex: 'materielCode'
          },
           {
            title:'商品编码',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'品名',
            align:"center",
            dataIndex: 'productName'
          },
          {
            title:'规格',
            align:"center",
            dataIndex: 'gauge'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit'
          },
          {
            title:'物料类型',
            align:"center",
            dataIndex: 'materielType_dictText'
          },
          // {
          //   title:'物料组编号',
          //   align:"center",
          //   dataIndex: 'mgroupCode_dictText'
          // },
          // {
          //   title:'线别',
          //   align:"center",
          //   dataIndex: 'mgroupCode_dictText'
          // },
          // {
          //   title:'物料类别',
          //   align:"center",
          //   dataIndex: 'materielSort_dictText'
          // },

          // {
          //   title:'物料来源',
          //   align:"center",
          //   dataIndex: 'materielSource_dictText'
          // },
          // {
          //   title:'产品条码规则',
          //   align:"center",
          //   dataIndex: 'barcodeRule'
          // },
          // {
          //   title:'客户',
          //   align:"center",
          //   dataIndex: 'client'
          // },
          // {
          //   title:'供应商',
          //   align:"center",
          //   dataIndex: 'supplier'
          // },
          // {
          //   title:'单重',
          //   align:"center",
          //   dataIndex: 'unitWeight'
          // },
          // {
          //   title:'批次号',
          //   align:"center",
          //   dataIndex: 'sectionNo'
          // },
          // {
          //   title:'公司编码',
          //   align:"center",
          //   dataIndex: 'companyCode'
          // },
          // {
          //   title:'是否锁定',
          //   align:"center",
          //   dataIndex: 'ifLock_dictText'
          // },
          // {
          //   title:'备注',
          //   align:"center",
          //   dataIndex: 'note'
          // },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/chiefdata/mesChiefdataMateriel/list",
          delete: "/chiefdata/mesChiefdataMateriel/delete",
          deleteBatch: "/chiefdata/mesChiefdataMateriel/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataMateriel/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataMateriel/importExcel",
        },
        dictOptions:{},
        btnLoading:false
      }
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      initDictConfig(){
      },
      uploadCustoms(){
        if (this.selectedRowKeys.length === 0) return this.$message.info('请选择需要上传的数据')
        this.btnLoading = true
        importMaterielSqlServer({ id: this.selectedRowKeys[0] }).then(res =>{
          console.log(res)
          this.btnLoading = false
          if(res.success){
             this.$message.success(res.message);
          }else{
             this.$message.error(res.message);
          }
        })
      }

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>