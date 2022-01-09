<template>
  <div>
    <a-form :form="form">
      <a-row>

        <a-col :xs="24" :sm="12">
          <a-form-item label="回温时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['heatTime']" placeholder="请输入回温时间(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="回温上限时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['heatLimit']" placeholder="请输入回温上限时间(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="搅拌时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['stirTime']" placeholder="请输入搅拌时间(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="搅拌上限时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['stirLimit']" placeholder="请输入搅拌上限时间(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="回温次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['heatNum']" placeholder="请输入回温次数"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="过炉时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['crossStove']" placeholder="请输入过炉时间(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="保质期(天)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['shelfDay']" placeholder="请输入保质期(天)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="开罐保质期(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['openShelfday']" placeholder="请输入开罐保质期(分钟)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="回温衰减(%)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['heatReduce']" placeholder="请输入回温衰减(%)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="RoHS" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['rohs']" :trigger-change="true" dictCode="yn" placeholder="请选择RoHS"/>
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"

  export default {
    name: 'MesMaterielRedgumForm',
    components: {
      JDictSelectTag,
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
          heatTime: {
            rules: [
              { required: true, message: '请输入回温时间(分钟)!'},
            ]
          },
          heatLimit: {
            rules: [
              { required: true, message: '请输入回温上限时间(分钟)!'},
            ]
          },
          stirTime: {
            rules: [
              { required: true, message: '请输入搅拌时间(分钟)!'},
            ]
          },
          stirLimit: {
            rules: [
              { required: true, message: '请输入搅拌上限时间(分钟)!'},
            ]
          },
          heatNum: {
            rules: [
              { required: true, message: '请输入回温次数!'},
            ]
          },
          crossStove: {
            rules: [
              { required: true, message: '请输入过炉时间(分钟)!'},
            ]
          },
          shelfDay: {
            rules: [
              { required: true, message: '请输入保质期(天)!'},
            ]
          },
          openShelfday: {
            rules: [
              { required: true, message: '请输入开罐保质期(分钟)!'},
            ]
          },
          heatReduce: {
            rules: [
              { required: true, message: '请输入回温衰减(%)!'},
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
        console.log("MesMaterielRedgumForm-edit",this.model);
        let fieldval = pick(this.model,'heatTime','heatLimit','stirTime','stirLimit','heatNum','crossStove','shelfDay','openShelfday','heatReduce','rohs')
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
            this.$emit("validateError","主数据—辅料-红胶/锡膏表单校验未通过");
          }
        })
        console.log("主数据—辅料-红胶/锡膏表单数据集",formdata_arr);
        return formdata_arr;
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'heatTime','heatLimit','stirTime','stirLimit','heatNum','crossStove','shelfDay','openShelfday','heatReduce','rohs'))
      },
      clearFormData(){
        this.form.resetFields()
        this.model={}
      }

    }
  }
</script>
