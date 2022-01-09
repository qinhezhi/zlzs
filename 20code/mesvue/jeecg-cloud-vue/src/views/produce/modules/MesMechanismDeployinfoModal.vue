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
            <a-form-item label="机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['mechanismCode']" placeholder="请输入机种料号"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['mechanismName']" placeholder="请输入机种名称"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="机种规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['mechanismGague']" placeholder="请输入机种规格"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="项目模版" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['projectModel']" placeholder="请输入项目模版"></a-input>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="机种项目配置-检查项目" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesMechanismCheckprojectTable.loading"
            :columns="mesMechanismCheckprojectTable.columns"
            :dataSource="mesMechanismCheckprojectTable.dataSource"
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
    name: 'MesMechanismDeployinfoModal',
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
        refKeys: ['mesMechanismCheckproject', ],
        tableKeys:['mesMechanismCheckproject', ],
        activeKey: 'mesMechanismCheckproject',
        // 机种项目配置-检查项目
        mesMechanismCheckprojectTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '项目编码',
              key: 'projectCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '项目名称',
              key: 'projectName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '项目类型',
              key: 'projectType',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '生产阶别',
              key: 'produceGrade',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '影响因素',
              key: 'affectFactor',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/produce/mesMechanismDeployinfo/add",
          edit: "/produce/mesMechanismDeployinfo/edit",
          mesMechanismCheckproject: {
            list: '/produce/mesMechanismDeployinfo/queryMesMechanismCheckprojectByMainId'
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
        let fieldval = pick(this.model,'mechanismCode','mechanismName','mechanismGague','projectModel')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesMechanismCheckproject.list, params, this.mesMechanismCheckprojectTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesMechanismCheckprojectList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'mechanismCode','mechanismName','mechanismGague','projectModel'))
     },

    }
  }
</script>

<style scoped>
</style>