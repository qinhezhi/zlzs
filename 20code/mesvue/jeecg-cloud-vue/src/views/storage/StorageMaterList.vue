<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="关闭">
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
            <a-col :xl="12" :lg="14" :md="16" :sm="24">
              <a-form-item label="查询区间">
                <j-date placeholder="请选择开始时间" class="query-group-cust" v-model="queryParam.createBy" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date placeholder="请选择结束时间" class="query-group-cust" v-model="queryParam.updateBy" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料二维码">
                <a-input placeholder="请输入物料二维码" v-model="queryParam.id"></a-input>
              </a-form-item>
            </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="客户物料号">
              <a-input placeholder="请输入客户物料号" v-model="queryParam.clientCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="批次号">
              <a-input placeholder="请输入批次号" v-model="queryParam.batchNum"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="仓库">
              <a-input placeholder="请输入仓库" v-model="queryParam.wareSite"></a-input>
            </a-form-item>
          </a-col>


          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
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

    <!-- table区域-begin -->
    <div>
      <!--<div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">-->
        <!--<i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项-->
        <!--<a style="margin-left: 24px" @click="onClearSelected">清空</a>-->
      <!--</div>-->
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
        :scroll="{ x:true}"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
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
          <a @click="handleDetail(record)">查看</a>
          <!--<a @click="handleEdit(record)">编辑</a>-->

          <!--<a-divider type="vertical" />-->
          <!--<a-dropdown>-->
            <!--<a class="ant-dropdown-link">更多 <a-icon type="down" /></a>-->
            <!--<a-menu slot="overlay">-->
              <!--<a-menu-item>-->
                <!--<a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">-->
                  <!--<a>删除</a>-->
                <!--</a-popconfirm>-->
              <!--</a-menu-item>-->
            <!--</a-menu>-->
          <!--</a-dropdown>-->
        </span>

      </a-table>
    </div>
  </a-card>
  </j-modal>
</template>

<script>

  import { httpAction,getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import JDate from '@/components/jeecg/JDate.vue'

export default {
    name: 'StorageMaterList',
    mixins: [JeecgListMixin],
    components: {
      JDate
    },
    data () {
        return {
          title:"操作",
          width:1200,
          visible: false,
          confirmLoading: false,
          instrlist:{},
            description: '物料详情',
            // 表头
            columns: [
                {
                    title: '序号',
                    dataIndex: '',
                    key: 'rowIndex',
                    width: 60,
                    align: 'center',
                    customRender: function (t, r, index) {
                        return parseInt(index) + 1
                    }
                },
                {
                    title: '物料代码',
                    align: 'center',
                    dataIndex: 'productCode'
                },
                {
                    title: '物料名称',
                    align: 'center',
                    dataIndex: 'productName'
                },
              {
                title: '仓库',
                align: 'center',
                dataIndex: 'wareSite'
              },
                {
                    title: '数量',
                    align: 'center',
                    dataIndex: 'inwareNum'
                },
                {
                    title: '客户物料号',
                    align: 'center',
                    dataIndex: 'clientCode'
                },
                {
                    title: '批次号',
                    align: 'center',
                    dataIndex: 'batchNum'
                },
              {
                title: '货架代码',
                align: 'center',
                dataIndex: 'shelfCode'
              },
              {
                title: '状态',
                align: 'center',
                dataIndex: 'shelfState'
              },
                {
                    title: '最后操作时间',
                    align: 'center',
                    dataIndex: 'updateTime'
                },
                {
                    title: '最后操作人',
                    align: 'center',
                    dataIndex: 'updateBy'
                },
            ],
            url: {
                list: '/storage/reportapi/MaterWareList',
            },
            dictOptions: {}
        }
    },
    computed: {

    },
    methods: {
      initDictConfig () {

      },
      handleCancel () {
        this.visible=false;
      },
      handleOk () {
        this.visible=false;
      },
      init(matercode){
          this.queryParam.productCode = matercode;
          this.loadData();
          this.visible=true;
      }
    }
}
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
