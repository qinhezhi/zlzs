<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="来料单号">
              <a-input placeholder="请输入来料单号" v-model="queryParam.inMaterialNum"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <!--<a-form-item label="检验日期">-->
            <!--<a-input placeholder="请输入检验日期" v-model="queryParam.inspectDay"></a-input>-->
            <!--</a-form-item>-->
            <a-form-item label="检验日期">
              <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.inspectionDate_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.inspectionDate_end"></j-date>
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
      <a-button type="primary" icon="download" @click="handleExportXls('来料检验报告')">导出</a-button>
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

    <mesIqcInfo-modal ref="modalForm" @ok="modalFormOk"></mesIqcInfo-modal>
    <a-modal v-model="visibleDetail" title="IQC来料检验报告" @ok="handleOk" width="50%" :footer="null">
      <IQCIncomingInspectionReport :reportData="reportData"/>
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
  import MesIqcInfoModal from './modules/MesIqcInfoModal'
  import IQCIncomingInspectionReport from '@/views/inspect/IQCIncomingInspectionReport'
  import JDate from '@/components/jeecg/JDate'

  export default {
    name: "MesIqcInfoList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesIqcInfoModal,
      IQCIncomingInspectionReport,
      JDate
    },
    data () {
      return {
        image: false,
        imageUrl: '',
        visibleDetail: false,
        reportData: {},
        description: '来料检验报告管理页面',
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
            title:'来料日期',
            align:"center",
            dataIndex: 'inDate',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'检验日期',
            align:"center",
            dataIndex: 'inspectionDate',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'来料单号',
            align:"center",
            dataIndex: 'inMaterialNum'
          },
          {
            title:'来料类型',
            align:"center",
            dataIndex: 'inMaterialType'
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
          list: "/iqc/mesIqcInfo/list",
          delete: "/iqc/mesIqcInfo/delete",
          deleteBatch: "/iqc/mesIqcInfo/deleteBatch",
          exportXlsUrl: "/iqc/mesIqcInfo/exportXls",
          importExcelUrl: "iqc/mesIqcInfo/importExcel",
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
        this.$http.get('/iqc/mesIqcInfo/queryById',{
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
      handleOk(e) {
        console.log(e);
        this.visibleDetail = false;
      },
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>