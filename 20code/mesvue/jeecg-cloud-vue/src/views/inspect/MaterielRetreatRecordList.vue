<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
        <div class="table-page-search-wrapper">
          <a-form layout="inline" @keyup.enter.native="searchQuery">
            <a-row :gutter="24">
              <a-col :xl="6" :lg="7" :md="8" :sm="24">
                <a-form-item label="订单号">
                  <a-input placeholder="请输入订单号" v-model="queryParam.orderCode"></a-input>
                </a-form-item>
              </a-col>
              <a-col :xl="6" :lg="7" :md="8" :sm="24">
                <a-form-item label="日期">
                  <j-date placeholder="请选择日期" v-model="queryParam.birDay"></j-date>
                </a-form-item>
              </a-col>
<!--              <a-col :xl="6" :lg="7" :md="8" :sm="24">-->
<!--                <a-form-item label="状态">-->
<!--                  <a-select v-model="queryParam.state">-->
<!--                    <a-select-option value="0">质检前</a-select-option>-->
<!--                    <a-select-option value="1">质检后</a-select-option>-->
<!--                  </a-select>-->
<!--                </a-form-item>-->
<!--              </a-col>-->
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
      <a-button type="primary" icon="download" @click="handleExportXls('物料退料记录表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button @click="print" type="primary" style="margin-left: 8px">打印</a-button>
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
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
        <template slot="status" slot-scope="text">
          <span style="font-size: 12px;">{{text === '0' ? '质检前' : '质检后'}}</span>
        </template>
        <span slot="action" slot-scope="text, record">
          <a @click="edit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
<!--               <a-menu-item>-->
<!--                <span @click="showTurnModal(record)">转线</span>-->
<!--              </a-menu-item>-->
            </a-menu>
          </a-dropdown>
        </span>


      </a-table>
    </div>

<!--    <a-tabs defaultActiveKey="1">-->
<!--      <a-tab-pane tab="退料原因表" key="1" >-->
<!--        <MaterielRetreatReasonList :mainId="selectedMainId" />-->
<!--      </a-tab-pane>-->
<!--    </a-tabs>-->

    <materielRetreatRecord-modal :showMore="showMore" ref="modalForm" @ok="modalFormOk"></materielRetreatRecord-modal>
    <a-modal v-model="visibleDetail" title="成品入库单" @ok="visibleDetail = false" width="100%" :footer="null">
      <ReturnMaterial :total1="total1" :reportData="printData" />
    </a-modal>
    <a-modal v-model="turnVisible" title="转产" @ok="turnVisible = false" width="50%" :footer="null">
      <a-table
        :columns="turncolumns"
        :dataSource="turndataSource"
      >
        <template slot="actions" slot-scope="text, record">
          <span @click="sureTurn(record)">转产</span>
        </template>
      </a-table>
    </a-modal>
  </a-card>
</template>

<script>
  import JDate from '@/components/jeecg/JDate.vue'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MaterielRetreatRecordModal from './modules/MaterielRetreatRecordModal'
  import { getAction } from '@/api/manage'
  import MaterielRetreatReasonList from './MaterielRetreatReasonList'
  import '@/assets/less/TableExpand.less'
  import ReturnMaterial from '@views/inspect/ReturnMaterial'

  export default {
    name: "MaterielRetreatRecordList",
    mixins:[JeecgListMixin],
    components: {
      MaterielRetreatReasonList,
      MaterielRetreatRecordModal,
      ReturnMaterial,
      JDate
    },
    data () {
      return {
        showMore:false,
        total1: 0,
        total2: 0,
        printData: [],
        visibleDetail: false,
        description: '物料退料记录表管理页面',
        // 表头
        columns: [
          {
            title:'订单号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'日期',
            align:"center",
            dataIndex: 'birDay',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'客户料号',
            align:"center",
            dataIndex: 'clientCode'
          },
          {
            title:'物料料号',
            align:"center",
            dataIndex: 'materielCode'
          },
          {
            title:'品名',
            align:"center",
            dataIndex: 'materielName'
          },
          {
            title:'规格',
            align:"center",
            dataIndex: 'materielSpecs'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit'
          },
          {
            title:'退料数量',
            align:"center",
            dataIndex: 'retreatNum'
          },
          {
            title:'实收数量',
            align:"center",
            dataIndex: 'uretreatNum'
          },
          {
            title:'箱数',
            align:"center",
            dataIndex: 'xsNum'
          },
          {
            title:'毛重（KG）',
            align:"center",
            dataIndex: 'mzNum'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'state',
            scopedSlots: {customRender: 'status'}
          },
          {
            title:'备注',
            align:"center",
            dataIndex: 'remarks'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/inspect/materielRetreatRecord/list",
          delete: "/inspect/materielRetreatRecord/delete",
          deleteBatch: "/inspect/materielRetreatRecord/deleteBatch",
          exportXlsUrl: "/inspect/materielRetreatRecord/exportXls",
          importExcelUrl: "inspect/materielRetreatRecord/importExcel",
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
        turnVisible:false,
        turncolumns:[
          {
            title:'订单号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'订单号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'订单号',
            align:"center",
            dataIndex: 'orderCode'
          },
          {
            title:'操作',
            align:"center",
            dataIndex: 'actions',
            scopedSlots: { customRender: 'actions' },
          },
        ],
        turndataSource:[],

      }
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      }
    },
    methods: {
      showTurnModal(row){
        console.log(111,row)
        this.turndataSource = []
        this.$http.get('/chiefdata/mesChiefdataProductline/getListByType',{
          params:{
            type:''
          }
        }).then(res=>{
          if (res.success){
            this.turndataSource = res.data.result
          }else{
            this.$message.error(res.message)
          }
        })
        this.turnVisible = true
      },
      sureTurn(row){
        this.$confirm({
          title: '转线确定',
          content: '确定转线吗?',
          onOk() {
            // this.$http.
          },
          onCancel() {
          },
        })
      },
      print(){
        this.total1 = 0
        this.total2 = 0
        this.printData = this.selectionRows
        this.printData.forEach(item=>{
          this.total1 += Number(item.retreatNum)
          this.total2 += Number(item.uretreatNum)
        })
        this.visibleDetail = true
      },
      edit(record){
        this.showMore = true
        // if (record.state === '1'){
        //   this.showMore = true
        // }else{
        //   this.showMore = false
        // }
        this.handleEdit(record)
      },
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
      }

    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less'
</style>