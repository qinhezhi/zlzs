<template>
  <j-modal
    :title="title"
    :width="width"
    :visible="visible"
    :confirmLoading="confirmLoading"
    switchFullscreen
    @ok="handleOk"
    @cancel="handleCancel"
    cancelText="关闭">
    <a-spin :spinning="confirmLoading">
      <a-form :form="form">

        <a-form-item label="进货id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['purchaseId']" placeholder="请输入进货id"></a-input>
        </a-form-item>
        <a-form-item label="进货名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderName']" placeholder="请输入进货名称"></a-input>
        </a-form-item>
        <a-form-item label="进货类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderType']" placeholder="请输入进货类型"></a-input>
        </a-form-item>
        <a-form-item label="进货单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderCode']" placeholder="请输入进货单号"></a-input>
        </a-form-item>
        <a-form-item label="企业总价" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['totalPrice']" placeholder="请输入企业总价"></a-input>
        </a-form-item>
        <a-form-item label="币制" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['currency']" placeholder="请输入币制"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: "ImpApplyMainModal",
    components: { 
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
          add: "/order/impApplyMain/add",
          edit: "/order/impApplyMain/edit",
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
          this.form.setFieldsValue(pick(this.model,'purchaseId','orderName','orderType','orderCode','totalPrice','currency'))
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
        this.form.setFieldsValue(pick(row,'purchaseId','orderName','orderType','orderCode','totalPrice','currency'))
      },

      
    }
  }
</script>