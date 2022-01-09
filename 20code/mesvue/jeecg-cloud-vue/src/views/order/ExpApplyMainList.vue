<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
       <div class="table-page-search-wrapper">
         <a-form layout="inline" @keyup.enter.native="searchQuery">
           <a-row :gutter="24">
             <!-- <a-col :xl="10" :lg="11" :md="12" :sm="24">
               <a-form-item label="创建日期">
                 <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
                 <span class="query-group-split-cust"></span>
                 <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
               </a-form-item>
             </a-col> -->
             <a-col :xl="6" :lg="7" :md="8" :sm="24">
               <a-form-item label="销售单编号">
                 <a-input placeholder="请输入销售单编号" v-model="queryParam.orderCode"></a-input>
               </a-form-item>
             </a-col>
             <a-col :xl="6" :lg="7" :md="8" :sm="24">
               <a-form-item label="上传状态">
                 <!-- <a-input placeholder="请输入上传状态" v-model="queryParam.state"></a-input> -->
                 <a-select v-model="queryParam.state"  placeholder="请选择上传状态" >
                   <a-select-option :key="index" value="">所有</a-select-option> 
                   <a-select-option value="已上传">已上传</a-select-option> 
                   <a-select-option value="未上传">未上传</a-select-option> 
                 </a-select>
               </a-form-item>
             </a-col>
             <!-- <template v-if="toggleSearchStatus">
              
             </template> -->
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
      <a-button type="primary" icon="download" @click="handleExportXls('出口申请单主表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button v-if="selectedRowKeys.length" type="danger" style="background:#ff4d4f" @click="uploadCustoms" :loading="btnLoading">上传关务系统</a-button>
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
      <a-tab-pane tab="出口申请单" key="1" >
        <ExpApplyBillList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <expApplyMain-modal ref="modalForm" @ok="modalFormOk"></expApplyMain-modal>
  </a-card>
</template>

<script>
  import {
    exportSqlServer
  } from '@/api/api'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ExpApplyMainModal from './modules/ExpApplyMainModal'
  import { getAction } from '@/api/manage'
  import ExpApplyBillList from './ExpApplyBillList'
  import '@/assets/less/TableExpand.less'

  export default {
    name: "ExpApplyMainList",
    mixins:[JeecgListMixin],
    components: {
      ExpApplyBillList,
      ExpApplyMainModal
    },
    data () {
      return {
        description: '出口申请单主表管理页面',
        // 表头
        columns: [
         /* {
            title:'销售单id',
            align:"center",
            dataIndex: 'saleId'
          }, */
          {
            title:'销售单编号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'订单类型',
            align:"center",
            dataIndex: 'orderType'
          },
          {
            title:'订单名称',
            align:"center",
            dataIndex: 'orderName'
          },
          {
            title:'企业总价',
            align:"center",
            dataIndex: 'grossPrice'
          },
          {
            title:'币制',
            align:"center",
            dataIndex: 'currency'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'state'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/order/expApplyMain/list",
          delete: "/order/expApplyMain/delete",
          deleteBatch: "/order/expApplyMain/deleteBatch",
          exportXlsUrl: "/order/expApplyMain/exportXls",
          importExcelUrl: "order/expApplyMain/importExcel",
        },
        dictOptions:{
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
        selectedMainId:'',
        btnLoading: false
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
      },
      uploadCustoms(){
        this.btnLoading = true
        exportSqlServer({
          id: this.selectedMainId
        }).then(res =>{
          console.log(res)
          this.btnLoading = false
          if(res.success){
            this.$message.success(res.message);
            this.loadData()
          }else{
            this.$message.error(res.message);
          }
        })
      }

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>