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

        <a-form-item label="原制令单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillId']" placeholder="请输入原制令单id"></a-input>
        </a-form-item>
        <a-form-item label="原制令单code" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillCode']" placeholder="请输入原制令单code"></a-input>
        </a-form-item>
        <a-form-item label="原机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mechanismCode']" placeholder="请输入原机种料号"></a-input>
        </a-form-item>
        <a-form-item label="原机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mechanismName']" placeholder="请输入原机种名称"></a-input>
        </a-form-item>
        <a-form-item label="转产制令单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['zcommandbillId']" placeholder="请输入转产制令单id"></a-input>
        </a-form-item>
        <a-form-item label="转产制令单code" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['zcommandbillCode']" placeholder="请输入转产制令单code"></a-input>
        </a-form-item>
        <a-form-item label="转产机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['zmechanismCode']" placeholder="请输入转产机种料号"></a-input>
        </a-form-item>
        <a-form-item label="转产机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['zmechanismName']" placeholder="请输入转产机种名称"></a-input>
        </a-form-item>
        <a-form-item label="二维码编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['warehouseId']" placeholder="请输入二维码编号"></a-input>
        </a-form-item>
        <a-form-item label="物料料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productCode']" placeholder="请输入物料料号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="剩余数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['surplusNum']" placeholder="请输入剩余数量"></a-input>
        </a-form-item>
        <a-form-item label="去向（转产、退料）" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['state']" placeholder="请输入去向（转产、退料）"></a-input>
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
  
  export default {
    name: "TurnProduceRecordModal",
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
          add: "/produce/turnProduceRecord/add",
          edit: "/produce/turnProduceRecord/edit",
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
          this.form.setFieldsValue(pick(this.model,'commandbillId','commandbillCode','mechanismCode','mechanismName','zcommandbillId','zcommandbillCode','zmechanismCode','zmechanismName','warehouseId','productCode','productName','surplusNum','state'))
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
        this.form.setFieldsValue(pick(row,'commandbillId','commandbillCode','mechanismCode','mechanismName','zcommandbillId','zcommandbillCode','zmechanismCode','zmechanismName','warehouseId','productCode','productName','surplusNum','state'))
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