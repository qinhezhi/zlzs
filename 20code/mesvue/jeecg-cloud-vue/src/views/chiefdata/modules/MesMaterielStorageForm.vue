<template>
  <div>
    <a-form :form="form">
      <a-row>

        <a-col :xs="24" :sm="12">
          <a-form-item label="最小安全库存" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['minStorenum']" placeholder="请输入最小安全库存"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="最大安全库存" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['maxStorenum']" placeholder="请输入最大安全库存"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="产标标准重量" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['standardWeight']" placeholder="请输入产标标准重量"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="满箱重量" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['fullWeight']" placeholder="请输入满箱重量"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="最小包装量" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['minPacknum']" placeholder="请输入最小包装量"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="list" v-decorator="['unit']" :trigger-change="true" dictCode="unit" placeholder="请选择单位"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="体积" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['bulk']" placeholder="请输入体积"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="超收、超发标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['excessToken']" :trigger-change="true" dictCode="yn" placeholder="请选择超收、超发标志"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="呆滞周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['haltDate']" placeholder="请输入呆滞周期"></a-input>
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
    name: 'MesMaterielStorageForm',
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
        console.log("MesMaterielStorageForm-edit",this.model);
        let fieldval = pick(this.model,'minStorenum','maxStorenum','standardWeight','fullWeight','minPacknum','unit','bulk','excessToken','haltDate')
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
            this.$emit("validateError","物料—仓储表单校验未通过");
          }
        })
        console.log("物料—仓储表单数据集",formdata_arr);
        return formdata_arr;
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'minStorenum','maxStorenum','standardWeight','fullWeight','minPacknum','unit','bulk','excessToken','haltDate'))
      },
      clearFormData(){
        this.form.resetFields()
        this.model={}
      }
    
    }
  }
</script>
