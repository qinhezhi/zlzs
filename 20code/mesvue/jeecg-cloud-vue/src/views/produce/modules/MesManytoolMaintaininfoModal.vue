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
            <a-form-item label="操作类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['operationType']" placeholder="请输入操作类型"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="报修人" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['reportFixperson']" placeholder="请输入报修人"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="保养/维修人" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['maintainPerson']" placeholder="请输入保养/维修人"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="确认人" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['confirmPerson']" placeholder="请输入确认人"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="不良代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['badCode']" placeholder="请输入不良代码"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="不良描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['badDescription']" placeholder="请输入不良描述"></a-input>
            </a-form-item>
          </a-col>
          <a-col :span="24">
            <a-form-item label="保养/维修内容" :labelCol="labelCol2" :wrapperCol="wrapperCol2">
              <a-textarea v-decorator="['maintainContent']" rows="4" placeholder="请输入保养/维修内容"/>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="多个制具维保-制具信息" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesManytoolInfoTable.loading"
            :columns="mesManytoolInfoTable.columns"
            :dataSource="mesManytoolInfoTable.dataSource"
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
    name: 'MesManytoolMaintaininfoModal',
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
        refKeys: ['mesManytoolInfo', ],
        tableKeys:['mesManytoolInfo', ],
        activeKey: 'mesManytoolInfo',
        // 多个制具维保-制具信息
        mesManytoolInfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '制具SN',
              key: 'maketoolSn',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '制具类型',
              key: 'maketoolType',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '制具料号',
              key: 'maketoolCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '制具名称',
              key: 'maketoolName',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '最后保养时间',
              key: 'lastMaintaintime',
              type: FormTypes.datetime,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/produce/mesManytoolMaintaininfo/add",
          edit: "/produce/mesManytoolMaintaininfo/edit",
          mesManytoolInfo: {
            list: '/produce/mesManytoolMaintaininfo/queryMesManytoolInfoByMainId'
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
        let fieldval = pick(this.model,'operationType','reportFixperson','maintainPerson','confirmPerson','badCode','badDescription','maintainContent')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesManytoolInfo.list, params, this.mesManytoolInfoTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesManytoolInfoList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'operationType','reportFixperson','maintainPerson','confirmPerson','badCode','badDescription','maintainContent'))
     },

    }
  }
</script>

<style scoped>
</style>