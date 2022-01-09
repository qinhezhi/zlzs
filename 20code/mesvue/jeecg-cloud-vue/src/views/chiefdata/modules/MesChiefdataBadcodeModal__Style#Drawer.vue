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

        <a-form-item label="故障代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['faultCode', validatorRules.faultCode]" placeholder="请输入故障代码"></a-input>
        </a-form-item>
        <a-form-item label="故障名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['faultName', validatorRules.faultName]" placeholder="请输入故障名称"></a-input>
        </a-form-item>
        <a-form-item label="故障类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['faultType', validatorRules.faultType]" :trigger-change="true" dictCode="fault_type" placeholder="请选择故障类型"/>
        </a-form-item>
        <a-form-item label="不良等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['badGrade', validatorRules.badGrade]" :trigger-change="true" dictCode="bad_grade" placeholder="请选择不良等级"/>
        </a-form-item>
        <a-form-item label="故障描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['faultContent']" rows="4" placeholder="请输入故障描述"/>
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
    name: "MesChiefdataBadcodeModal",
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
          faultCode: {
            rules: [
              { required: true, message: '请输入故障代码!'},
            ]
          },
          faultName: {
            rules: [
              { required: true, message: '请输入故障名称!'},
            ]
          },
          faultType: {
            rules: [
              { required: true, message: '请输入故障类型!'},
            ]
          },
          badGrade: {
            rules: [
              { required: true, message: '请输入不良等级!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataBadcode/add",
          edit: "/chiefdata/mesChiefdataBadcode/edit",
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
          this.form.setFieldsValue(pick(this.model,'faultCode','faultName','faultType','badGrade','faultContent'))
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
        this.form.setFieldsValue(pick(row,'faultCode','faultName','faultType','badGrade','faultContent'))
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