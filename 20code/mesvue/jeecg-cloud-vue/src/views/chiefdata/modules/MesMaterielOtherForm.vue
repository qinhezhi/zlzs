<template>
  <div>
    <a-form :form="form">
      <a-row>

        <a-col :xs="24" :sm="12">
          <a-form-item label="MSD管控标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['msdSymbol']" :trigger-change="true" dictCode="yn" placeholder="请选择MSD管控标志"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="ROHS" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['rohs']" :trigger-change="true" dictCode="yn" placeholder="请选择ROHS"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="MSD规则" :labelCol="labelCol" :wrapperCol="wrapperCol">
<!--            <j-dict-select-tag type="list" v-decorator="['msdRule']" :trigger-change="true" dictCode="" placeholder="请选择MSD规则"/>-->
            <a-input v-decorator="['msdRule']" placeholder="请输入MSD规则"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="客户料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['clientCode']" placeholder="请输入客户料号"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="料盘尺寸" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['plateSize']" placeholder="请输入料盘尺寸"></a-input>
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
    name: 'MesMaterielOtherForm',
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
        console.log("MesMaterielOtherForm-edit",this.model);
        let fieldval = pick(this.model,'msdSymbol','rohs','msdRule','clientCode','plateSize')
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
            this.$emit("validateError","物料—其他表单校验未通过");
          }
        })
        console.log("物料—其他表单数据集",formdata_arr);
        return formdata_arr;
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'msdSymbol','rohs','msdRule','clientCode','plateSize'))
      },
      clearFormData(){
        this.form.resetFields()
        this.model={}
      }

    }
  }
</script>
