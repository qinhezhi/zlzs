<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="客户名称">
              <a-input placeholder="请输入客户名称" v-model="queryParam.customerName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <!--<a-form-item label="检验日期">-->
              <!--<a-input placeholder="请输入检验日期" v-model="queryParam.inspectDay"></a-input>-->
            <!--</a-form-item>-->
            <a-form-item label="检验日期">
              <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.inspectDay_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.inspectDay_end"></j-date>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
                <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
                  <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
                  <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
                  <!--                  <a @click="handleToggleSearch" style="margin-left: 8px">-->
                  <!--                    {{ toggleSearchStatus ? '收起' : '展开' }}-->
                  <!--                    <a-icon :type="toggleSearchStatus ? 'up' : 'down'"/>-->
                  <!--                  </a>-->
                </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('出货检验报告')">导出</a-button>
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
        <template slot="image" slot-scope="text, record">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else @click="showImage(text)" :src="text" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
              <a-menu-item @click="showModal(record.id)">
                 <a>详情</a>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <mesInspectionOut-modal ref="modalForm" @ok="modalFormOk"></mesInspectionOut-modal>
    <a-modal v-model="visibleDetail" title="出货检验报告" @ok="visibleDetail = false" width="50%" :footer="null">
      <OutgoingInspectionReport :reportData="reportData"/>
    </a-modal>
    <a-modal v-model="image" title="" @ok="image = false" width="50%" :footer="null">
      <div style="width: 100%;height: auto;padding-top: 20px">
        <img :src="imageUrl" width="100%" height="auto"  style="max-height: 500px"/>
      </div>
    </a-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesInspectionOutModal from './modules/MesInspectionOutModal'
  import OutgoingInspectionReport from '@views/inspect/OutgoingInspectionReport'
  import JDate from '@/components/jeecg/JDate'
  export default {
    name: "MesInspectionOutList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesInspectionOutModal,
      OutgoingInspectionReport,
      JDate
    },
    data () {
      return {
        image: false,
        imageUrl: '',
        visibleDetail: false,
        reportData: {},
        description: '出货检验报告管理页面',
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
            title:'客户名称',
            align:"center",
            dataIndex: 'customerName'
          },
          {
            title:'订单号',
            align:"center",
            dataIndex: 'orderNum'
          },
          {
            title:'产品型号',
            align:"center",
            dataIndex: 'productNum'
          },
          {
            title:'本批数量',
            align:"center",
            dataIndex: 'orderCount'
          },
          {
            title:'生产阶别',
            align:"center",
            dataIndex: 'productLevel'
          },
          {
            title:'订单数量',
            align:"center",
            dataIndex: 'thisCount'
          },
          {
            title:'抽验数量',
            align:"center",
            dataIndex: 'samplingCount'
          },
          {
            title:'检验日期',
            align:"center",
            dataIndex: 'inspectDay',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'检验依据',
            align:"center",
            dataIndex: 'inspectBasis'
          },
          {
            title:'抽样方案',
            align:"center",
            dataIndex: 'samplingPlan'
          },
          // {
          //   title:'不良现象-极反',
          //   align:"center",
          //   dataIndex: 'badCause1'
          // },
          // {
          //   title:'不良现象-短路',
          //   align:"center",
          //   dataIndex: 'badCause2'
          // },
          // {
          //   title:'不良现象-缺件',
          //   align:"center",
          //   dataIndex: 'badCause3'
          // },
          // {
          //   title:'不良现象-错件',
          //   align:"center",
          //   dataIndex: 'badCause4'
          // },
          // {
          //   title:'不良现象-空焊',
          //   align:"center",
          //   dataIndex: 'badCause5'
          // },
          // {
          //   title:'不良现象-冷焊',
          //   align:"center",
          //   dataIndex: 'badCause6'
          // },
          // {
          //   title:'不良现象-假焊',
          //   align:"center",
          //   dataIndex: 'badCause7'
          // },
          // {
          //   title:'不良现象-刮伤',
          //   align:"center",
          //   dataIndex: 'badCause8'
          // },
          // {
          //   title:'不良现象-脏污',
          //   align:"center",
          //   dataIndex: 'badCause9'
          // },
          // {
          //   title:'不良现象-高翘',
          //   align:"center",
          //   dataIndex: 'badCause10'
          // },
          // {
          //   title:'不良现象-侧立',
          //   align:"center",
          //   dataIndex: 'badCause11'
          // },
          // {
          //   title:'不良现象-浮高',
          //   align:"center",
          //   dataIndex: 'badCause12'
          // },
          // {
          //   title:'不良现象-损件',
          //   align:"center",
          //   dataIndex: 'badCause13'
          // },
          // {
          //   title:'不良现象-偏移',
          //   align:"center",
          //   dataIndex: 'badCause14'
          // },
          // {
          //   title:'不良现象-少锡',
          //   align:"center",
          //   dataIndex: 'badCause15'
          // },
          // {
          //   title:'不良现象-多件',
          //   align:"center",
          //   dataIndex: 'badCause16'
          // },
          // {
          //   title:'不良现象-变形',
          //   align:"center",
          //   dataIndex: 'badCause17'
          // },
          // {
          //   title:'不良现象-针孔',
          //   align:"center",
          //   dataIndex: 'badCause18'
          // },
          // {
          //   title:'不良现象-锡珠',
          //   align:"center",
          //   dataIndex: 'badCause19'
          // },
          // {
          //   title:'不良现象-立碑',
          //   align:"center",
          //   dataIndex: 'badCause20'
          // },
          {
            title:'外观检验',
            align:"center",
            dataIndex: 'inspectExterior'
          },
          {
            title:'功能测试',
            align:"center",
            dataIndex: 'inspectFunction'
          },
          {
            title:'尺寸规格与包装',
            align:"center",
            dataIndex: 'inspectSpec'
          },
          // {
          //   title:'其他不良现象及数量',
          //   align:"center",
          //   dataIndex: 'badCauseNum'
          // },
          {
            title:'备注说明',
            align:"center",
            dataIndex: 'badDesc'
          },
          {
            title:'不良品数量',
            align:"center",
            dataIndex: 'badNum'
          },
          {
            title:'不良率',
            align:"center",
            dataIndex: 'badRate'
          },
          {
            title:'检验结论',
            align:"center",
            dataIndex: 'inspectVerdict'
          },
          {
            title:'检验员',
            align:"center",
            dataIndex: 'inspectMan'
          },
          {
            title:'审核',
            align:"center",
            dataIndex: 'inspectExamine'
          },
          {
            title:'确认受理人',
            align:"center",
            dataIndex: 'acceptMan'
          },
          {
            title:'确认受理时间',
            align:"center",
            dataIndex: 'acceptTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'原因分析及处理措施',
            align:"center",
            dataIndex: 'causeAnalysis'
          },
          {
            title:'效果确认及描述',
            align:"center",
            dataIndex: 'effectDesc'
          },
          {
            title:'确认人',
            align:"center",
            dataIndex: 'confirmedBy'
          },
          {
            title:'确认时间',
            align:"center",
            dataIndex: 'confirmedTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title: '质检图片',
            dataIndex: 'imglist',
            align:"center",
            scopedSlots: { customRender: 'image' },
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
          list: "/inspect/mesInspectionOut/list",
          delete: "/inspect/mesInspectionOut/delete",
          deleteBatch: "/inspect/mesInspectionOut/deleteBatch",
          exportXlsUrl: "/inspect/mesInspectionOut/exportXls",
          importExcelUrl: "inspect/mesInspectionOut/importExcel",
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
      showImage(imageUrl){
        this.image = true
        this.imageUrl = imageUrl
      },
      initDictConfig(){
      },
      showModal(id) {
        this.$http.get('/inspect/mesInspectionOut/queryById',{
          params:{
            id:id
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