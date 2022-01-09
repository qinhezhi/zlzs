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
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择开始时间" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" placeholder="请选择结束时间" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="制令单号">
                <a-input placeholder="请输入制令单号" v-model="queryParam.commandbillCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="机种料号">
                <a-input placeholder="请输入机种料号" v-model="queryParam.mechanismCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="机种名称">
                <a-input placeholder="请输入机种名称" v-model="queryParam.mechanismName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="规格">
                <a-input placeholder="请输入规格" v-model="queryParam.gague"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="阶别">
                <a-input placeholder="请输入阶别" v-model="queryParam.produceGrade_dictText"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="线别">
                <a-input placeholder="请输入线别" v-model="queryParam.lineType"></a-input>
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
      <a-button type="primary" icon="download" @click="handleExportXls('制造中心-制令单信息')">导出</a-button>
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
        :scroll="{ x: 2500,y: 500  }"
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
              <a-menu-item>
                <a @click="showModal(record)">确认单</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定打印吗?" @confirm="() => handprint(record)">
                  <a>打印</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="制令单BOM项目" key="1" >
        <MesCommandbillPitemList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>
    <a-modal title="打印" :visible="visible" :confirm-loading="confirmLoading" @ok="handleOk" @cancel="handleCancel">
      <div>
        <span>打印张数：</span>
        <a-input placeholder="请输入打印张数" v-model="printNum" type="number" style="width: 200px;"/>
      </div>
    </a-modal>
    <mesCommandbillInfo-modal ref="modalForm" @ok="modalFormOk"></mesCommandbillInfo-modal>
    <a-modal v-model="visibleDetail" title="生产制令信息确认单" @ok="visibleDetail = false" width="50%" :footer="null">
      <ProductionConfirmation :reportData="reportData"/>
    </a-modal>
  </a-card>
</template>

<script>

  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesCommandbillInfoModal from './modules/MesCommandbillInfoModal'
  import { getAction } from '@/api/manage'
  import MesCommandbillPitemList from './MesCommandbillPitemList'
  import JDate from '@/components/jeecg/JDate.vue'
  import {initDictOptions,filterMultiDictText} from '@/components/dict/JDictSelectUtil'
  import '@/assets/less/TableExpand.less'
  import ProductionConfirmation from './modules/ProductionConfirmation'
  import {
    commandbillPrint
  } from '@api/api'

  export default {
    name: "MesCommandbillInfoList",
    mixins:[JeecgListMixin],
    components: {
      JDate,
      ProductionConfirmation,
      MesCommandbillPitemList,
      MesCommandbillInfoModal
    },
    data () {
      return {
        visibleDetail: false,
        reportData: {},
        printNum: 1,
        printId:'',
        visible: false,
        confirmLoading: false,
        description: '制造中心-制令单信息管理页面',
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
            dataIndex: 'createTime'
          },
          {
            title:'制令单号',
            align:"center",
            dataIndex: 'commandbillCode'
          },
          {
            title:'工单号',
            align:"center",
            dataIndex: 'workbillCode'
          },
          {
            title:'生产阶别',
            align:"center",
            dataIndex: 'produceGrade_dictText',
          },
          {
            title:'线别',
            align:"center",
            dataIndex: 'lineType'
          },
          {
            title:'加工面别',
            align:"center",
            dataIndex: 'processFace_dictText',
          },
          {
            title:'PCB料号',
            align:"center",
            dataIndex: 'pcbCode'
          },
          {
            title:'机种料号',
            align:"center",
            dataIndex: 'mechanismCode'
          },
          {
            title:'机种名称',
            align:"center",
            dataIndex: 'mechanismName'
          },
          {
            title:'规格',
            align:"center",
            dataIndex: 'gague'
          },
          {
            title:'工艺',
            align:"center",
            dataIndex: 'progress'
          },
          {
            title:'起始工序',
            align:"center",
            dataIndex: 'startProgress'
          },
          {
            title:'结束工序',
            align:"center",
            dataIndex: 'endProgress'
          },
          {
            title:'预计开工时间',
            align:"center",
            dataIndex: 'expectBegintime'
          },
          {
            title:'预计完工时间',
            align:"center",
            dataIndex: 'expectFinishtime'
          },
          {
            title:'下达时间',
            align:"center",
            dataIndex: 'arriveTime'
          },
          {
            title:'计划数量',
            align:"center",
            dataIndex: 'plantNum'
          },
          {
            title:'联板数',
            align:"center",
            dataIndex: 'linkBoardnum'
          },
          {
            title:'条码拼板数',
            align:"center",
            dataIndex: 'barcodeBoardnum'
          },
          {
            title:'产品条码规则',
            align:"center",
            dataIndex: 'productCoderule'
          },
          {
            title:'小板条码规则',
            align:"center",
            dataIndex: 'smallCoderule'
          },
          {
            title:'中转条码规则',
            align:"center",
            dataIndex: 'transitCoderule'
          },
          {
            title:'不良报废',
            align:"center",
            dataIndex: 'badWriteoff_dictText',
          },
          {
            title:'管控类型',
            align:"center",
            dataIndex: 'controlType'
          },
          {
            title:'维修上限次数',
            align:"center",
            dataIndex: 'repairLimit'
          },
          {
            title:'客户名称',
            align:"center",
            dataIndex: 'clientName'
          },
          {
            title:'备注',
            align:"center",
            dataIndex: 'notes'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:'right',
            width:146,
            scopedSlots: { customRender: 'action' },
          }
        ],
        url: {
          list: "/produce/mesCommandbillInfo/list",
          delete: "/produce/mesCommandbillInfo/delete",
          deleteBatch: "/produce/mesCommandbillInfo/deleteBatch",
          exportXlsUrl: "/produce/mesCommandbillInfo/exportXls",
          importExcelUrl: "produce/mesCommandbillInfo/importExcel",
        },
        dictOptions:{
         produceGrade:[],
         processFace:[],
         badWriteoff:[],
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
      showModal(record) {
        this.visibleDetail = true;
        this.reportData = record
      },
      handprint(e) {
        this.printId = e.id
        this.visible = true
      },
      handleOk(e) {
        this.visible = false;
        let data = {
          id: this.printNum,
          printNum: this.printId
        }
        commandbillPrint({
          id:this.printId,
          printNum:this.printNum
        }).then((res) => {
          console.log(res)
        })
      },
      handleCancel(e) {
        this.visible = false;
      },
      initDictConfig(){
        initDictOptions('produce_grade').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'produceGrade', res.result)
          }
        })
        initDictOptions('process_face').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'processFace', res.result)
          }
        })
        initDictOptions('yn').then((res) => {
          if (res.success) {
            this.$set(this.dictOptions, 'badWriteoff', res.result)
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