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
            <a-form-item label="班组编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['batchCode', validatorRules.batchCode]" placeholder="请输入班组编号"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="班组类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['batchType']" placeholder="请输入班组类型"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="班组名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['batchName', validatorRules.batchName]" placeholder="请输入班组名称"></a-input>
            </a-form-item>
          </a-col>

        </a-row>
      </a-form>

      <!-- 子表单区域 -->
      <a-tabs v-model="activeKey" @change="handleChangeTabs">
        <a-tab-pane tab="班组—时间" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesClassbatchTimetableTable.loading"
            :columns="mesClassbatchTimetableTable.columns"
            :dataSource="mesClassbatchTimetableTable.dataSource"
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
    name: 'MesChiefdataClassbatchModal',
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
          batchCode: {
            rules: [
              { required: true, message: '请输入班组编号!'},
            ]
          },
          batchName: {
            rules: [
              { required: true, message: '请输入班组名称!'},
            ]
          },
        },
        refKeys: ['mesClassbatchTimetable', ],
        tableKeys:['mesClassbatchTimetable', ],
        activeKey: 'mesClassbatchTimetable',
        // 班组—时间
        mesClassbatchTimetableTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '上班开始时间',
              key: 'startTime',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '上班结束时间',
              key: 'endTime',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '是否跨日',
              key: 'crossDay',
              type: FormTypes.select,
              dictCode:"yn",
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '休息时间',
              key: 'restTime',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/chiefdata/mesChiefdataClassbatch/add",
          edit: "/chiefdata/mesChiefdataClassbatch/edit",
          mesClassbatchTimetable: {
            list: '/chiefdata/mesChiefdataClassbatch/queryMesClassbatchTimetableByMainId'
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
        let fieldval = pick(this.model,'batchCode','batchType','batchName')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesClassbatchTimetable.list, params, this.mesClassbatchTimetableTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesClassbatchTimetableList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'batchCode','batchType','batchName'))
     },

    }
  }
</script>

<style scoped>
</style>