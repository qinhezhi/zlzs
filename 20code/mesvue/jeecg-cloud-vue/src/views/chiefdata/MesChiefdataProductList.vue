<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->
    
    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button @click="handleAdd" type="primary" icon="plus">新增</a-button>
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—商品')">导出</a-button>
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

    <mesChiefdataProduct-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataProduct-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import MesChiefdataProductModal from './modules/MesChiefdataProductModal'

  export default {
    name: "MesChiefdataProductList",
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      MesChiefdataProductModal
    },
    data () {
      return {
        description: '主数据—商品管理页面',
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
            title:'商品编码',
            align:"center",
            dataIndex: 'productCode'
          },
          {
            title:'商品名称',
            align:"center",
            dataIndex: 'productName'
          },
          {
            title:'配送点',
            align:"center",
            dataIndex: 'deliverSite'
          },
          {
            title:'英文名称',
            align:"center",
            dataIndex: 'englishName'
          },
          {
            title:'日文名称',
            align:"center",
            dataIndex: 'japaneseName'
          },
          {
            title:'客户商品编码',
            align:"center",
            dataIndex: 'clientProductcode'
          },
          {
            title:'商品规格',
            align:"center",
            dataIndex: 'productSize'
          },
          {
            title:'产品属性',
            align:"center",
            dataIndex: 'productAttribute'
          },
          {
            title:'存放温层',
            align:"center",
            dataIndex: 'lodgeLayer'
          },
          {
            title:'拆零控制',
            align:"center",
            dataIndex: 'defuseControl'
          },
          {
            title:'码盘单层数量',
            align:"center",
            dataIndex: 'plateSinglenum'
          },
          {
            title:'码盘层高',
            align:"center",
            dataIndex: 'plateHeight'
          },
          {
            title:'计费商品类',
            align:"center",
            dataIndex: 'payType'
          },
          {
            title:'商品条码',
            align:"center",
            dataIndex: 'productBarcode'
          },
          {
            title:'商品品牌',
            align:"center",
            dataIndex: 'productBrand'
          },
          {
            title:'保质期',
            align:"center",
            dataIndex: 'shelfLife'
          },
          {
            title:'单位',
            align:"center",
            dataIndex: 'unit'
          },
          {
            title:'拆零单位',
            align:"center",
            dataIndex: 'defuseUnit'
          },
          {
            title:'体积',
            align:"center",
            dataIndex: 'bulk'
          },
          {
            title:'重量',
            align:"center",
            dataIndex: 'weight'
          },
          {
            title:'允收天数',
            align:"center",
            dataIndex: 'admitReceivedays'
          },
          {
            title:'拆零数量',
            align:"center",
            dataIndex: 'defuseNum'
          },
          {
            title:'价格',
            align:"center",
            dataIndex: 'price'
          },
          {
            title:'长',
            align:"center",
            dataIndex: 'length'
          },
          {
            title:'宽',
            align:"center",
            dataIndex: 'wide'
          },
          {
            title:'高',
            align:"center",
            dataIndex: 'height'
          },
          {
            title:'单位组',
            align:"center",
            dataIndex: 'unitGroup'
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
          list: "/chiefdata/mesChiefdataProduct/list",
          delete: "/chiefdata/mesChiefdataProduct/delete",
          deleteBatch: "/chiefdata/mesChiefdataProduct/deleteBatch",
          exportXlsUrl: "/chiefdata/mesChiefdataProduct/exportXls",
          importExcelUrl: "chiefdata/mesChiefdataProduct/importExcel",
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
      initDictConfig(){
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>