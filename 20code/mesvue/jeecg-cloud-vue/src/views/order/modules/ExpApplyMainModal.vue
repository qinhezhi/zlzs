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

        <a-form-item label="销售单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['saleId']" placeholder="请输入销售单id"></a-input>
        </a-form-item>
        <a-form-item label="销售单编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderCode']" placeholder="请输入销售单编号"></a-input>
        </a-form-item>
        <a-form-item label="订单类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderType']" placeholder="请输入订单类型"></a-input>
        </a-form-item>
        <a-form-item label="订单名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderName']" placeholder="请输入订单名称"></a-input>
        </a-form-item>
        <a-form-item label="企业总价" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['grossPrice']" placeholder="请输入企业总价"></a-input>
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
    name: "ExpApplyMainModal",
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
          add: "/order/expApplyMain/add",
          edit: "/order/expApplyMain/edit",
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
          this.form.setFieldsValue(pick(this.model,'saleId','orderCode','orderType','orderName','grossPrice','currency'))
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
        this.form.setFieldsValue(pick(row,'saleId','orderCode','orderType','orderName','grossPrice','currency'))
      },

      
    }
  }
</script>