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
              <j-date placeholder="请选择开始日期" class="query-group-cust" v-model="queryParam.createTime_begin"></j-date>
              <span class="query-group-split-cust"></span>
              <j-date placeholder="请选择结束日期" class="query-group-cust" v-model="queryParam.createTime_end"></j-date>
            </a-form-item>
          </a-col>
          <!-- <template v-if="toggleSearchStatus"> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="内部料号">
              <a-input placeholder="请输入内部料号" v-model="queryParam.machinesortCode"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="成品名称">
              <a-input placeholder="请输入成品名称" v-model="queryParam.materialName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <a-form-item label="成品规格">
              <a-input placeholder="请输入成品规格" v-model="queryParam.materialGauge"></a-input>
            </a-form-item>
          </a-col>
          <!-- </template> -->
          <a-col :xl="6" :lg="7" :md="8" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a @click="handleToggleSearch" style="margin-left: 8px">
                {{ toggleSearchStatus ? '收起' : '展开' }}
                <a-icon :type="toggleSearchStatus ? 'up' : 'down'" />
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
      <a-button type="primary" icon="download" @click="handleExportXls('主数据—BOM')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl"
                @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <a-button type="danger" :loading="btnLoading" @click="uploadCustoms" style="background:#ff4d4f">上传关务系统</a-button>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a
        style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table ref="table" size="middle" bordered rowKey="id" class="j-table-force-nowrap" :columns="columns"
               :dataSource="dataSource" :pagination="ipagination" :loading="loading"
               :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange, type:'radio'}"
               :customRow="clickThenSelect" @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt=""
               style="max-width:80px;font-size: 12px;font-style: italic;" />
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button v-else :ghost="true" type="primary" icon="download" size="small" @click="uploadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多
              <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
               <a-menu-item>
                <span @click="updateReplaceMaterial(record.id)">更新替代料</span>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <a-tabs defaultActiveKey="1">
      <a-tab-pane tab="BOM—数据项" key="1">
        <MesChiefdataBomitemList :mainId="selectedMainId" />
      </a-tab-pane>
    </a-tabs>

    <mesChiefdataBom-modal ref="modalForm" @ok="modalFormOk"></mesChiefdataBom-modal>
  </a-card>
</template>

<script>
import {
  JeecgListMixin
} from '@/mixins/JeecgListMixin'
import MesChiefdataBomModal from './modules/MesChiefdataBomModal'
import {
  getAction
} from '@/api/manage'
import MesChiefdataBomitemList from './MesChiefdataBomitemList'
import '@/assets/less/TableExpand.less'
import JDate from '@/components/jeecg/JDate.vue'
import {
  importBOMSqlServer
} from '@/api/api'

export default {
  name: 'MesChiefdataBomList',
  mixins: [JeecgListMixin],
  components: {
    JDate,
    MesChiefdataBomitemList,
    MesChiefdataBomModal
  },
  data() {
    return {
      description: '主数据—BOM管理页面',
      // 表头
      columns: [{
        title: '创建人',
        align: 'center',
        dataIndex: 'createBy'
      },
        {
          title: '创建日期',
          align: 'center',
          dataIndex: 'createTime',
          customRender: function(text) {
            return !text ? '' : (text.length > 10 ? text.substr(0, 10) : text)
          }
        },
        {
          title: '内部料号',
          align: 'center',
          dataIndex: 'machinesortCode'
        },
        {
          title: '商品编码',
          align: 'center',
          dataIndex: 'productCode'
        },
        {
          title: '品名',
          align: 'center',
          dataIndex: 'materialName'
        },
        {
          title: '成品规格',
          align: 'center',
          dataIndex: 'materialGauge'
        },
        {
          title: '类别',
          align: 'center',
          dataIndex: 'materialType'
        },
        {
          title: '单位',
          align: 'center',
          dataIndex: 'unit'
        },
        {
          title: '生产阶别',
          align: 'center',
          dataIndex: 'query2'
        },
        {
          title: 'BOM有效期',
          align: 'center',
          dataIndex: 'expiryDate'
        },
        {
          title: '版本',
          align: 'center',
          dataIndex: 'edition'
        },
        // {
        //   title:'批次号',
        //   align:"center",
        //   dataIndex: 'sectionNo'
        // },
        // {
        //   title:'公司编码',
        //   align:"center",
        //   dataIndex: 'companyCode'
        // },
        {
          title: 'Top文件',
          align: 'center',
          dataIndex: 'topFiles',
          scopedSlots: {
            customRender: 'fileSlot'
          }
        },
        {
          title: 'BOTTOM文件',
          align: 'center',
          dataIndex: 'bottomFiles',
          scopedSlots: {
            customRender: 'fileSlot'
          }
        },
        {
          title: '坐标文件',
          align: 'center',
          dataIndex: 'coordinateFiles',
          scopedSlots: {
            customRender: 'fileSlot'
          }
        },
        // {
        //   title:'备注',
        //   align:"center",
        //   dataIndex: 'notes'
        // },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          scopedSlots: {
            customRender: 'action'
          }
        }
      ],
      url: {
        list: '/chiefdata/mesChiefdataBom/list',
        delete: '/chiefdata/mesChiefdataBom/delete',
        deleteBatch: '/chiefdata/mesChiefdataBom/deleteBatch',
        exportXlsUrl: '/chiefdata/mesChiefdataBom/exportXls',
        importExcelUrl: 'chiefdata/mesChiefdataBom/importExcel'
      },
      dictOptions: {},
      /* 分页参数 */
      ipagination: {
        current: 1,
        pageSize: 5,
        pageSizeOptions: ['5', '10', '50'],
        showTotal: (total, range) => {
          return range[0] + '-' + range[1] + ' 共' + total + '条'
        },
        showQuickJumper: true,
        showSizeChanger: true,
        total: 0
      },
      selectedMainId: '',
      btnLoading: false
    }
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    updateReplaceMaterial(id) {
      this.$http.get('chiefdata/mesChiefdataBom/replacematerial', {
        params: {
          id: id
        }
      }).then(res => {
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.warning(res.message)
        }
      })
    },
    initDictConfig() {
    },
    clickThenSelect(record) {
      return {
        on: {
          click: () => {
            this.onSelectChange(record.id.split(','), [record])
          }
        }
      }
    },
    onClearSelected() {
      this.selectedRowKeys = []
      this.selectionRows = []
      this.selectedMainId = ''
    },
    onSelectChange(selectedRowKeys, selectionRows) {
      this.selectedMainId = selectedRowKeys[0]
      this.selectedRowKeys = selectedRowKeys
      this.selectionRows = selectionRows
    },
    loadData(arg) {
      if (!this.url.list) {
        this.$message.error('请设置url.list属性!')
        return
      }
      //加载数据 若传入参数1则加载第一页的内容
      if (arg === 1) {
        this.ipagination.current = 1
      }
      this.onClearSelected()
      var params = this.getQueryParams() //查询条件
      this.loading = true
      getAction(this.url.list, params).then((res) => {
        if (res.success) {
          this.dataSource = res.result.records
          this.ipagination.total = res.result.total
        }
        if (res.code === 510) {
          this.$message.warning(res.message)
        }
        this.loading = false
      })
    },
    uploadCustoms() {
      if (this.selectedRowKeys.length === 0) return this.$message.info('请选择需要上传的数据')
      this.btnLoading = true
      importBOMSqlServer({ id: this.selectedRowKeys[0] }).then(res => {
        console.log(res)
        this.btnLoading = false
        if (res.success) {
          this.$message.success(res.message)
        } else {
          this.$message.error(res.message)
        }
      })
    }

  }
}
</script>
<style scoped>
@import '~@assets/less/common.less'
</style>
