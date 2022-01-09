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
            <a-form-item label="料车SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['ebusSn', validatorRules.ebusSn]" placeholder="请输入料车SN"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="料车名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['ebusName']" placeholder="请输入料车名称"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="服务IP" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['serviceIp']" placeholder="请输入服务IP"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="购买时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <j-date placeholder="请选择购买时间" v-decorator="['purchaseTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="使用部门" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['usedDepart']" placeholder="请输入使用部门"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xs="24" :sm="12">
            <a-form-item label="责任人" :labelCol="labelCol" :wrapperCol="wrapperCol">
              <a-input v-decorator="['principal']" placeholder="请输入责任人"></a-input>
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
        <a-tab-pane tab="主数据—电子料车基本信息" :key="refKeys[0]" :forceRender="true">
          <j-editable-table
            :ref="refKeys[0]"
            :loading="mesElectronicbusBaseinfoTable.loading"
            :columns="mesElectronicbusBaseinfoTable.columns"
            :dataSource="mesElectronicbusBaseinfoTable.dataSource"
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
  import JDate from '@/components/jeecg/JDate'  

  export default {
    name: 'MesChiefdataElectronicbusModal',
    mixins: [JEditableTableMixin],
    components: {
      JDate,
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
          ebusSn: {
            rules: [
              { required: true, message: '请输入料车SN!'},
            ]
          },
        },
        refKeys: ['mesElectronicbusBaseinfo', ],
        tableKeys:['mesElectronicbusBaseinfo', ],
        activeKey: 'mesElectronicbusBaseinfo',
        // 主数据—电子料车基本信息
        mesElectronicbusBaseinfoTable: {
          loading: false,
          dataSource: [],
          columns: [
            {
              title: '货位编码',
              key: 'productCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '硬体编码',
              key: 'hardtoyCode',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '料盘尺寸',
              key: 'plateSize',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '货位容量',
              key: 'productBulk',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
            {
              title: '说明',
              key: 'notes',
              type: FormTypes.input,
              width:"200px",
              placeholder: '请输入${title}',
              defaultValue: '',
            },
          ]
        },
        url: {
          add: "/chiefdata/mesChiefdataElectronicbus/add",
          edit: "/chiefdata/mesChiefdataElectronicbus/edit",
          mesElectronicbusBaseinfo: {
            list: '/chiefdata/mesChiefdataElectronicbus/queryMesElectronicbusBaseinfoByMainId'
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
        let fieldval = pick(this.model,'ebusSn','ebusName','serviceIp','purchaseTime','usedDepart','principal','notes')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
        // 加载子表数据
        if (this.model.id) {
          let params = { id: this.model.id }
          this.requestSubTableData(this.url.mesElectronicbusBaseinfo.list, params, this.mesElectronicbusBaseinfoTable)
        }
      },
      /** 整理成formData */
      classifyIntoFormData(allValues) {
        let main = Object.assign(this.model, allValues.formValue)
        return {
          ...main, // 展开
          mesElectronicbusBaseinfoList: allValues.tablesValue[0].values,
        }
      },
      validateError(msg){
        this.$message.error(msg)
      },
     popupCallback(row){
       this.form.setFieldsValue(pick(row,'ebusSn','ebusName','serviceIp','purchaseTime','usedDepart','principal','notes'))
     },

    }
  }
</script>

<style scoped>
</style>