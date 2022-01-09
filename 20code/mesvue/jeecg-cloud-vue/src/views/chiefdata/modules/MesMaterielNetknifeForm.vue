<template>
  <div>
    <a-form :form="form">
      <a-row>

        <a-col :xs="24" :sm="12">
          <a-form-item label="最大印刷次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maxPrintnum']" placeholder="请输入最大印刷次数"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="印刷周期上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['printCyclelimit']" placeholder="请输入印刷周期上限"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="保养次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maintainNum']" placeholder="请输入保养次数"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="保养周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maintainCycle']" placeholder="请输入保养周期"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="保养提醒次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maintainRemindnum']" placeholder="请输入保养提醒次数"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="保养提醒天数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maintainReminddays']" placeholder="请输入保养提醒天数"></a-input>
          </a-form-item>
        </a-col>
      </a-row>
    </a-form>
  </div>
</template>
<script>
  import pick from 'lodash.pick'
  import { getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'MesMaterielNetknifeForm',
    components: {
    },
    data () {
      return {
        form: this.$form.createForm(this),
        model: {},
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
        validatorRules: {
          maxPrintnum: {
            rules: [
              { required: true, message: '请输入最大印刷次数!'},
            ]
          },
          printCyclelimit: {
            rules: [
              { required: true, message: '请输入印刷周期上限!'},
            ]
          },
          maintainNum: {
            rules: [
              { required: true, message: '请输入保养次数!'},
            ]
          },
          maintainCycle: {
            rules: [
              { required: true, message: '请输入保养周期!'},
            ]
          },
          maintainRemindnum: {
            rules: [
              { required: true, message: '请输入保养提醒次数!'},
            ]
          },
          maintainReminddays: {
            rules: [
              { required: true, message: '请输入保养提醒天数!'},
            ]
          },
        },
        confirmLoading: false,
      }
    },
    methods:{
      initFormData(url,id){
        this.clearFormData()
        if(!id){
          this.edit({})
        }else{
          getAction(url,{id:id}).then(res=>{
            if(res.success){
              let records = res.result
              if(records && records.length>0){
                this.edit(records[0])
              }
            }
          })
        }
      },
      edit(record){
        this.model = Object.assign({}, record)
        console.log("MesMaterielNetknifeForm-edit",this.model);
        let fieldval = pick(this.model,'maxPrintnum','printCyclelimit','maintainNum','maintainCycle','maintainRemindnum','maintainReminddays')
        this.$nextTick(() => {
          this.form.setFieldsValue(fieldval)
        })
      },
      getFormData(){
        let formdata_arr = []
        this.form.validateFields((err, values) => {
          if (!err) {
            let formdata = Object.assign(this.model, values)
            let isNullObj = true
            Object.keys(formdata).forEach(key=>{
              if(formdata[key]){
                isNullObj = false
              }
            })
            if(!isNullObj){
              formdata_arr.push(formdata)
            }
          }else{
            this.$emit("validateError","主数据—辅料-钢网/刮刀表单校验未通过");
          }
        })
        console.log("主数据—辅料-钢网/刮刀表单数据集",formdata_arr);
        return formdata_arr;
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'maxPrintnum','printCyclelimit','maintainNum','maintainCycle','maintainRemindnum','maintainReminddays'))
      },
      clearFormData(){
        this.form.resetFields()
        this.model={}
      }

    }
  }
</script>
