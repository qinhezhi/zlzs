<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="制令单">
              <a-select style="width:100%" v-model="queryParam.query4" option-label-prop="label" allowClear showSearch  :filterOption="filterOption">
                <a-select-option v-for="d in instrlist" :value="d.id" :label="d.commandbillCode">
                  {{ d.commandbillCode }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="查询区间">
                <j-date placeholder="请选择开始时间" class="query-group-cust" v-model="queryParam.query1" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>
                <span class="query-group-split-cust"></span>
                <j-date placeholder="请选择结束时间" class="query-group-cust" v-model="queryParam.query2" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料二维码">
                <a-input placeholder="请输入物料二维码" v-model="queryParam.glazeId"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="物料代码">
                <a-input placeholder="请输入物料代码" v-model="queryParam.productCode"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="6" :lg="7" :md="8" :sm="24">
              <a-form-item label="类型">
                <a-select placeholder="请选择类型" v-model="queryParam.baseDockettype" allowClear>
                  <a-select-option value="扫描发料">扫描发料</a-select-option>
                  <a-select-option value="扫描上料">扫描上料</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a-button type="primary" icon="download" @click="handleExportXls('生产物料使用报表')" style="margin-left: 8px">导出</a-button>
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

        <span slot="productCode" slot-scope="text, record">
          <a @click="showMaterList(text)">{{text}}</a>
        </span>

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

    <StorageMaterList ref="modalForm1" ></StorageMaterList>
  </a-card>
</template>

<script>

  import { httpAction,getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import JDate from '@/components/jeecg/JDate.vue'
  import StorageMaterList from './StorageMaterList'

export default {
    name: 'MaterUseReportList',
    mixins: [JeecgListMixin],
    components: {
      JDate,
      StorageMaterList
    },
    data () {
        return {
          instrlist:{},
          showmodal:false,
            description: '生产物料使用报表',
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
                title: '制令单id',
                align: 'center',
                dataIndex: 'query4'
              },
                {
                    title: '操作类型',
                    align: 'center',
                    dataIndex: 'baseDockettype'
                },
                {
                    title: '物料代码',
                    align: 'center',
                    dataIndex: 'productCode',
                    scopedSlots: {
                      customRender: 'productCode'
                    },
                },
                {
                    title: '物料名称',
                    align: 'center',
                    dataIndex: 'productName'
                },
                {
                    title: '物料二维码',
                    align: 'center',
                    dataIndex: 'glazeId'
                },
                {
                    title: '仓库/通道',
                    align: 'center',
                    dataIndex: 'wareSite'
                },
                {
                    title: '数量',
                    align: 'center',
                    dataIndex: 'inwareNum'
                },
                {
                    title: '单位',
                    align: 'center',
                    dataIndex: 'unit'
                },
                {
                    title: '工厂/feeder',
                    align: 'center',
                    dataIndex: 'query2'
                },
                {
                    title: '操作时间',
                    align: 'center',
                    dataIndex: 'createTime'
                },
                {
                    title: '操作人',
                    align: 'center',
                    dataIndex: 'createBy'
                },
            ],
            url: {
                list: '/storage/reportapi/materUseReport',
              exportXlsUrl: "/storage/reportapi/exportXls",
                instrlist:'/produce/mesCommandbillInfo/list'
            },
            dictOptions: {}
        }
    },
    computed: {

    },
    methods: {
      initDictConfig () {
        let url = this.url.instrlist+"?pageSize=1000&pageNo=1";
        var data={};
        getAction(url,data).then((res)=>{
          if(res.success){
            this.instrlist = res.result.records;
          }else{
//              this.$message.warning(res.message);
          }
        })
      },
      filterOption(input, option) {
        return option.componentOptions.children[0].text.toLowerCase().indexOf(input.toLowerCase()) >= 0
      },
      showMaterList(matercode){
        console.log(matercode);
        this.$refs.modalForm1.init(matercode);
        this.$refs.modalForm1.title = "物料详情";
        this.$refs.modalForm1.disableSubmit = false;
      }
    }
}
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
