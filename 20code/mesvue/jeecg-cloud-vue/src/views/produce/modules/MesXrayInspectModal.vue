<template>
  <j-modal
    :title="title"
    :width="1200"
    :visible="visible"
    :maskClosable="false"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel">
    <a-spin :spinning="confirmLoading">
      <!-- 主表单区域 -->
      <a-form :form="form">
        <a-row>

          <a-col :xs="24" :sm="12">
            <a-form-item label="工作中心" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['workCenter']" placeholder="请输入工作中心"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="产品SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['productSn']" placeholder="请输入产品SN"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="检测结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['inspectResult']" placeholder="请输入检测结果"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="工单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['workBill']" placeholder="请输入工单号"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="制令单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['commandBill']" placeholder="请输入制令单号"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['mechanismCode']" placeholder="请输入机种料号"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="备注详情" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['noteDetails']" placeholder="请输入备注详情"></a-input>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="X-Ray检测-不良信息" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesXrayBadinfoTable.loading"
            :columns="mesXrayBadinfoTable.columns"
            :dataSource="mesXrayBadinfoTable.dataSource"
            :maxHeight="300"
            :rowNumber="true"
            :rowSelection="true"
            :actionButton="true"/>
        </a-tab-pane>
        
      </a-tabs>

    </a-spin>
  </j-modal>
</template>

<script>

  import pick from 'lodash.pick'
  import { FormTypes,getRefPromise } from '@/utils/JEditableTableUtil'
  import { JEditableTableMixin } from '@/mixins/JEditableTableMixin'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'MesXrayInspectModal',
    mixins: [JEditableTableMixin],
    components: {
    },
    data() {
      return {
        labelCol: {
          xs: { span: 24 },
          sm: { span: 6 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        labelCol2: {
          xs: { span: 24 },
          sm: { span: 3 },
        },
        wrapperCol2: {
          xs: { span: 24 },
          sm: { span: 20 },
        },
        // 新增时子表默认添加几行空数据
        addDefaultRowNum: 1,
        validatorRules: {
        },
        refKeys: ['mesXrayBadinfo', ],
        tableKeys:['mesXrayBadinfo', ],
        activeKey: 'mesXrayBadinfo',
        // X-Ray检测-不良信息
        mesXrayBadinfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '不良代码',
              key: 'badCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '不良名称',
              key: 'badName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '不良现象',
              key: 'badPhomenon',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/produce/mesXrayInspect/add",
          edit: "/produce/mesXrayInspect/edit",
          mesXrayBadinfo: {
            list: '/produce/mesXrayInspect/queryMesXrayBadinfoByMainId'
          },
        }
      }
    },
    methods: {
      getAllTable() {
        let values = this.tableKeys.map(key => getRefPromise(this, key))
        return Promise.all(values)
      },
      /** 调用完edit()方法之后会自动调用此方法 */
      editAfter() {
        let fieldval = pick(this.model,'workCenter','productSn','inspectResult','workBill','commandBill','mechanismCode','noteDetails')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesXrayBadinfo.list, params, this.mesXrayBadinfoTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesXrayBadinfoList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'workCenter','productSn','inspectResult','workBill','commandBill','mechanismCode','noteDetails'))
     },

    }
  }
</script>

<style scoped>
</style>