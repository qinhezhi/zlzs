<template>
  <a-drawer
    :title="title"
    :width="width"
    placement="right"
    :closable="false"
    @close="close"
    :visible="visible">
  
    <a-spin :spinning="confirmLoading">
      <a-form :form="form">

        <a-form-item label="费用编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fundCode']" placeholder="请输入费用编号"></a-input>
        </a-form-item>
        <a-form-item label="费用名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fundName']" placeholder="请输入费用名称"></a-input>
        </a-form-item>
        <a-form-item label="费用计算公式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fundFormula']" placeholder="请输入费用计算公式"></a-input>
        </a-form-item>
        <a-form-item label="费用科目编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fundSubjectcode']" placeholder="请输入费用科目编码"></a-input>
        </a-form-item>
        <a-form-item label="费用类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['fundType']" :trigger-change="true" dictCode="fund_type" placeholder="请选择费用类型"/>
        </a-form-item>
        <a-form-item label="计费标准" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['payStandard']" :trigger-change="true" dictCode="pay_standard" placeholder="请选择计费标准"/>
        </a-form-item>
        <a-form-item label="计费方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['payManner']" :trigger-change="true" dictCode="pay_manner" placeholder="请选择计费方式"/>
        </a-form-item>
        <a-form-item label="最低费用" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['minFund']" placeholder="请输入最低费用"></a-input>
        </a-form-item>
        <a-form-item label="最高费用" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maxFund']" placeholder="请输入最高费用"></a-input>
        </a-form-item>
        <a-form-item label="周期单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cycleUnit']" placeholder="请输入周期单位"></a-input>
        </a-form-item>
        <a-form-item label="计费周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['payCycle']" placeholder="请输入计费周期"></a-input>
        </a-form-item>
        <a-form-item label="固定计费日" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['settingPayday']" placeholder="请输入固定计费日"></a-input>
        </a-form-item>
        <a-form-item label="计费阶梯方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['payLadder']" placeholder="请输入计费阶梯方式"></a-input>
        </a-form-item>
        <a-form-item label="级差类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['gradeType']" placeholder="请输入级差类型"></a-input>
        </a-form-item>
        <a-form-item label="计费条件的SQL语句" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['paySql']" rows="4" placeholder="请输入计费条件的SQL语句"/>
        </a-form-item>
        
      </a-form>
    </a-spin>
    <a-button type="primary" @click="handleOk">确定</a-button>
    <a-button type="primary" @click="handleCancel">取消</a-button>
  </a-drawer>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesChiefdataFundsetModal",
    components: { 
      JDictSelectTag,
    },
    data () {
      return {
        form: this.$form.createForm(this),
        title:"操作",
        width:800,
        visible: false,
        model: {},
        labelCol: {
          xs: { span: 24 },
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/chiefdata/mesChiefdataFundset/add",
          edit: "/chiefdata/mesChiefdataFundset/edit",
        }
      }
    },
    created () {
    },
    methods: {
      add () {
        this.edit({});
      },
      edit (record) {
        this.form.resetFields();
        this.model = Object.assign({}, record);
        this.visible = true;
        this.$nextTick(() => {
          this.form.setFieldsValue(pick(this.model,'fundCode','fundName','fundFormula','fundSubjectcode','fundType','payStandard','payManner','minFund','maxFund','cycleUnit','payCycle','settingPayday','payLadder','gradeType','paySql'))
        })
      },
      close () {
        this.$emit('close');
        this.visible = false;
      },
      handleOk () {
        const that = this;
        // 触发表单验证
        this.form.validateFields((err, values) => {
          if (!err) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            let formData = Object.assign(this.model, values);
            console.log("表单提交数据",formData)
            httpAction(httpurl,formData,method).then((res)=>{
              if(res.success){
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
              that.close();
            })
          }
         
        })
      },
      handleCancel () {
        this.close()
      },
      popupCallback(row){
        this.form.setFieldsValue(pick(row,'fundCode','fundName','fundFormula','fundSubjectcode','fundType','payStandard','payManner','minFund','maxFund','cycleUnit','payCycle','settingPayday','payLadder','gradeType','paySql'))
      }
      
    }
  }
</script>

<style lang="less" scoped>
/** Button按钮间距 */
  .ant-btn {
    margin-left: 30px;
    margin-bottom: 30px;
    float: right;
  }
</style>