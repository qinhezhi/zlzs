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
            <a-form-item label="方案代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['formulaCode', validatorRules.formulaCode]" placeholder="请输入方案代码"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="方案名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['formulaName', validatorRules.formulaName]" placeholder="请输入方案名称"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-dict-select-tag type="radio" v-decorator="['defaultToken']" :trigger-change="true" dictCode="yn" placeholder="请选择默认标志"/>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="方案描述" :labelCol="labelCol2" :wrapperCol="wrapperCol2">
              <a-textarea v-decorator="['formulaContent']" rows="4" placeholder="请输入方案描述"/>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="主数据—拣货方案策略" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesSortformulaStrategyinfoTable.loading"
            :columns="mesSortformulaStrategyinfoTable.columns"
            :dataSource="mesSortformulaStrategyinfoTable.dataSource"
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"

  export default {
    name: 'MesChiefdataSortformulaModal',
    mixins: [JEditableTableMixin],
    components: {
      JDictSelectTag,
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
          formulaCode: {
            rules: [
              { required: true, message: '请输入方案代码!'},
            ]
          },
          formulaName: {
            rules: [
              { required: true, message: '请输入方案名称!'},
            ]
          },
        },
        refKeys: ['mesSortformulaStrategyinfo', ],
        tableKeys:['mesSortformulaStrategyinfo', ],
        activeKey: 'mesSortformulaStrategyinfo',
        // 主数据—拣货方案策略
        mesSortformulaStrategyinfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '策略代码',
              key: 'strategyCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '发货策略',
              key: 'sendStrategy',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '策略顺序',
              key: 'strategySequence',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '备注',
              key: 'notes',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/chiefdata/mesChiefdataSortformula/add",
          edit: "/chiefdata/mesChiefdataSortformula/edit",
          mesSortformulaStrategyinfo: {
            list: '/chiefdata/mesChiefdataSortformula/queryMesSortformulaStrategyinfoByMainId'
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
        let fieldval = pick(this.model,'formulaCode','formulaName','defaultToken','formulaContent')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesSortformulaStrategyinfo.list, params, this.mesSortformulaStrategyinfoTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesSortformulaStrategyinfoList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'formulaCode','formulaName','defaultToken','formulaContent'))
     },

    }
  }
</script>

<style scoped>
</style>