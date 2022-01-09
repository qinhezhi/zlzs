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
            <a-form-item label="规则代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['ruleCode']" placeholder="请输入规则代码"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="规则名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['ruleName']" placeholder="请输入规则名称"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="暴露时限(H)" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['exposedTimelimit']" placeholder="请输入暴露时限(H)"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="烘烤总时长" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['toastGrosstime']" placeholder="请输入烘烤总时长"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="烘烤次数上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['toastUplimit']" placeholder="请输入烘烤次数上限"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="烘烤衰减(%)" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['toastDecline']" placeholder="请输入烘烤衰减(%)"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-dict-select-tag type="radio" v-decorator="['defaultToken']" :trigger-change="true" dictCode="yn" placeholder="请选择默认标志"/>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="备注" :labelCol="labelCol2" :wrapperCol="wrapperCol2">
              <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="主数据—MSD管控规则明细" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesMsdcontrolruleItemTable.loading"
            :columns="mesMsdcontrolruleItemTable.columns"
            :dataSource="mesMsdcontrolruleItemTable.dataSource"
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
    name: 'MesChiefdataMsdcontrolruleModal',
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
        },
        refKeys: ['mesMsdcontrolruleItem', ],
        tableKeys:['mesMsdcontrolruleItem', ],
        activeKey: 'mesMsdcontrolruleItem',
        // 主数据—MSD管控规则明细
        mesMsdcontrolruleItemTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '烘烤温度(°C)',
              key: 'toastTemp',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '烘烤下限(H)',
              key: 'toastDownlimit',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '烘烤上限(H)',
              key: 'toastUplimit',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '偏差温度(°C)',
              key: 'tempGap',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/chiefdata/mesChiefdataMsdcontrolrule/add",
          edit: "/chiefdata/mesChiefdataMsdcontrolrule/edit",
          mesMsdcontrolruleItem: {
            list: '/chiefdata/mesChiefdataMsdcontrolrule/queryMesMsdcontrolruleItemByMainId'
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
        let fieldval = pick(this.model,'ruleCode','ruleName','exposedTimelimit','toastGrosstime','toastUplimit','toastDecline','defaultToken','notes')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesMsdcontrolruleItem.list, params, this.mesMsdcontrolruleItemTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesMsdcontrolruleItemList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'ruleCode','ruleName','exposedTimelimit','toastGrosstime','toastUplimit','toastDecline','defaultToken','notes'))
     },

    }
  }
</script>

<style scoped>
</style>