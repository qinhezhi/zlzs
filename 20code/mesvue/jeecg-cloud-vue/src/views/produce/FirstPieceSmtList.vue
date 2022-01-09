<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="线别">
              <a-input placeholder="请输入线别" v-model="queryParam.lineType"></a-input>
            </a-form-item>
          </a-col>
          <template v-if="toggleSearchStatus">
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="客户名称">
                <a-input placeholder="请输入客户名称" v-model="queryParam.customerName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="产品名称">
                <a-input placeholder="请输入产品名称" v-model="queryParam.productName"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="制令单号">
                <a-input placeholder="请输入制令单号" v-model="queryParam.productNum"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="内部料号">
                <a-input placeholder="请输入内部料号" v-model="queryParam.productBom"></a-input>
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
<!--      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>-->
      <a-button type="primary" icon="download" @click="handleExportXls('SMT首件确认表')">导出</a-button>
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
          <img v-else @click="showImage(text)" :src="text.split(',')[0]" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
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
          <a @click="showModal(record.id)">详情</a>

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

    <firstPieceSmt-modal ref="modalForm" @ok="modalFormOk"></firstPieceSmt-modal>
    <a-modal v-model="visibleDetail" title="SMT首件确认表" @ok="visibleDetail = false" width="50%" :footer="null">
      <SMTFirstInspectionConfirm :reportData="reportData"/>
    </a-modal>
    <a-modal v-model="image" title="" @ok="image = false" width="50%" :footer="null">
      <div style="display: flex;align-items: center">
        <div @click="activeImgIndex = index" v-for="(item,index) in imageList" style="width: 25%;padding: 0 10px" :class="index === activeImgIndex ? 'select' : ''">
          <img :src="item" width="100%" height="80px"/>
        </div>
      </div>
      <div style="width: 100%;height: auto;padding-top: 20px">
        <img :src="imageList[activeImgIndex]" width="100%" height="auto"  style="max-height: 500px"/>
      </div>
    </a-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import FirstPieceSmtModal from './modules/FirstPieceSmtModal'
  import SMTFirstInspectionConfirm from '@views/inspect/SMTFirstInspectionConfirm'
  import JDate from '@comp/jeecg/JDate'

  export default {
    name: "FirstPieceSmtList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      JDate,
      FirstPieceSmtModal,
      SMTFirstInspectionConfirm
    },
    data () {
      return {
        image: false,
        imageList:[],
        imageUrl: '',
        activeImgIndex:0,
        visibleDetail: false,
        reportData: {},
        description: 'SMT首件确认表管理页面',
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
            title:'线别',
            align:"center",
            dataIndex: 'lineType'
          },
          {
            title:'日期/班别',
            align:"center",
            dataIndex: 'createTime'
          },
          {
            title:'客户名称',
            align:"center",
            dataIndex: 'customerName'
          },
          {
            title:'产品名称',
            align:"center",
            dataIndex: 'productName'
          },
          {
            title:'软件版本',
            align:"center",
            dataIndex: 'softwareVersion'
          },
          {
            title:'制令单号',
            align:"center",
            dataIndex: 'productNum'
          },
          {
            title:'内部料号',
            align:"center",
            dataIndex: 'productBom'
          },
          {
            title:'芯片型号',
            align:"center",
            dataIndex: 'chipType'
          },
          {
            title:'LED灯颜色',
            align:"center",
            dataIndex: 'ledColor'
          },
          {
            title:'批量/样本数',
            align:"center",
            dataIndex: 'samplesNum'
          },
          {
            title:'PCB周期/版本',
            align:"center",
            dataIndex: 'pcbCycle'
          },
          {
            title:'工艺要求',
            align:"center",
            dataIndex: 'techReq'
          },
          {
            title:'首件类型',
            align:"center",
            dataIndex: 'firstType'
          },
          {
            title:'判断结果',
            align:"center",
            dataIndex: 'judgeResult'
          },
          // {
          //   title:'备用1',
          //   align:"center",
          //   dataIndex: 'query1'
          // },
          // {
          //   title:'备用2',
          //   align:"center",
          //   dataIndex: 'query2'
          // },
          // {
          //   title:'备用3',
          //   align:"center",
          //   dataIndex: 'query3'
          // },
          // {
          //   title:'备用4',
          //   align:"center",
          //   dataIndex: 'query4'
          // },
          // {
          //   title:'备用5',
          //   align:"center",
          //   dataIndex: 'query5'
          // },
          {
            title: '质检图片',
            dataIndex: 'query1',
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
          list: "/produce/firstPieceSmt/list",
          delete: "/produce/firstPieceSmt/delete",
          deleteBatch: "/produce/firstPieceSmt/deleteBatch",
          exportXlsUrl: "/produce/firstPieceSmt/exportXls",
          importExcelUrl: "produce/firstPieceSmt/importExcel",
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
        this.imageList = []
        this.imageList = imageUrl.split(',')
        this.activeImgIndex = 0
        console.log(111,this.imageList)
        // this.imageUrl = imageUrl
      },
      initDictConfig(){
      },
      showModal(id) {
        this.$http.get('/produce/firstPieceSmt/queryById',{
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
  .select {
    position: relative;
    /*width:81px;*/
    height:110px;
    /*margin: 0 auto;*/
    display: flex;
    align-items: center;
    text-align: center;
    line-height: 110px;
    color: #4ABE84;
    background-color: #fff;
    box-shadow:0px 2px 7px 0px rgba(85,110,97,0.35);
    border-radius:7px;
    border:1px solid rgba(74,190,132,1);
  }
  .select:before {
    content: '';
    position: absolute;
    right: 0;
    bottom: 0;
    border: 17px solid #4ABE84;
    border-top-color: transparent;
    border-left-color: transparent;
  }
  .select:after {
    content: '';
    width: 5px;
    height: 12px;
    position: absolute;
    right: 6px;
    bottom: 6px;
    border: 2px solid #fff;
    border-top-color: transparent;
    border-left-color: transparent;
    transform: rotate(45deg);
  }
</style>