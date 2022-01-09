<template>
  <div>
    <a-form :form="form">
      <a-row>

        <a-col :xs="24" :sm="12">
          <a-form-item label="保质期(天)" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['shelfLife']" placeholder="请输入保质期(天)"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="过期提醒时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['duedateRemind']" placeholder="请输入过期提醒时间"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="FQC送检" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['fqcCheck']" :trigger-change="true" dictCode="yn" placeholder="请选择FQC送检"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="送检数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['checkNum']" placeholder="请输入送检数量"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="不良报废" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['writeOff']" :trigger-change="true" dictCode="yn" placeholder="请选择不良报废"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="封样测试" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="radio" v-decorator="['demoTest']" :trigger-change="true" dictCode="yn" placeholder="请选择封样测试"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="维修上限次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['fixNum']" placeholder="请输入维修上限次数"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="阻容上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['upperLimit']" placeholder="请输入阻容上限"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="阻容下限" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['downLimit']" placeholder="请输入阻容下限"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="阻容单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="list" v-decorator="['resistanceUnit']" :trigger-change="true" dictCode="resistance_unit" placeholder="请选择阻容单位"/>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="库存复检周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['checkCycle']" placeholder="请输入库存复检周期"></a-input>
          </a-form-item>
        </a-col>
        <a-col :xs="24" :sm="12">
          <a-form-item label="复检提醒天数" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <a-input v-decorator="['remindDays']" placeholder="请输入复检提醒天数"></a-input>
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
    name: 'MesMaterielQualityForm',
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
        console.log("MesMaterielQualityForm-edit",this.model);
        let fieldval = pick(this.model,'shelfLife','duedateRemind','fqcCheck','checkNum','writeOff','demoTest','fixNum','upperLimit','downLimit','resistanceUnit','checkCycle','remindDays')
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
            this.$emit("validateError","物料—品质表单校验未通过");
          }
        })
        console.log("物料—品质表单数据集",formdata_arr);
        return formdata_arr;
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'shelfLife','duedateRemind','fqcCheck','checkNum','writeOff','demoTest','fixNum','upperLimit','downLimit','resistanceUnit','checkCycle','remindDays'))
      },
      clearFormData(){
        this.form.resetFields()
        this.model={}
      }
    
    }
  }
</script>
