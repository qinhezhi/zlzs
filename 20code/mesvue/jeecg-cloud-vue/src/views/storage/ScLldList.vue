<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="物料料号">
              <a-input placeholder="请输入物料料号" v-model="queryParam.materid"></a-input>
            </a-form-item>
          </a-col>

          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
               <a-button @click="print" type="primary" style="margin-left: 8px">打印</a-button>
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
        :scroll="{ x: 1500,y: 500  }"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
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
      <a-modal v-model="visibleDetail" title="生产领料单" @ok="visibleDetail = false" width="90%" :footer="null">
        <ProductionPicking :total3="total3" :reportData="printData"/>
      </a-modal>
    </div>
  </a-card>
</template>

<script>

  import { httpAction,getAction } from '@/api/manage'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import '@/assets/less/TableExpand.less'
import JDate from '@/components/jeecg/JDate.vue'
  import ProductionPicking from '@views/inspect/ProductionPicking'

export default {
    name: 'ScLldList',
    mixins: [JeecgListMixin],
    components: {
      JDate,
      ProductionPicking
    },
    data () {
        return {
          total1:0,
          total2:0,
          total3:0,
          printData:[],
          visibleDetail:false,
          instrlist:{},
            description: '入库单',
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
                    title: '料号',
                    align: 'center',
                    dataIndex: 'attr1'
                },
              {
                title: '客户料号',
                align: 'center',
                dataIndex: 'attr2'
              },
                {
                    title: '产品名称',
                    align: 'center',
                    dataIndex: 'attr3'
                },
                {
                    title: '规格',
                    align: 'center',
                    dataIndex: 'attr4'
                },
              {
                title: '单机用量',
                align: 'center',
                dataIndex: 'attr5'
              },
              {
                title: '应发数量',
                align: 'center',
                dataIndex: 'attr6'
              },
              {
                title: '实发数量',
                align: 'center',
                dataIndex: 'attr7'
              },
              {
                title: '制令单号',
                align: 'center',
                dataIndex: 'attr8'
              },
              {
                title: '客户',
                align: 'center',
                dataIndex: 'attr9'
              },
            ],
            url: {
                list: '/storage/reportapi/selectCpRkd',
            },
            dictOptions: {}
        }
    },
    computed: {

    },
    methods: {
      initDictConfig () {

      },
      print(){
        this.total3 = 0
        this.printData = this.selectionRows
        this.printData.forEach(item=>{
          this.total3 += Number(item.attr7)
        })
        this.visibleDetail = true
        console.log(11,this.printData)
      }
    }
}
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>
