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

        <a-form-item label="辅料SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillarySn']" placeholder="请输入辅料SN"></a-input>
        </a-form-item>
        <a-form-item label="辅料料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryCode']" placeholder="请输入辅料料号"></a-input>
        </a-form-item>
        <a-form-item label="辅料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryName']" placeholder="请输入辅料名称"></a-input>
        </a-form-item>
        <a-form-item label="辅料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryGague']" placeholder="请输入辅料规格"></a-input>
        </a-form-item>
        <a-form-item label="供应商" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['provider']" placeholder="请输入供应商"></a-input>
        </a-form-item>
        <a-form-item label="报废类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['writeoffType']" placeholder="请输入报废类型"></a-input>
        </a-form-item>
        <a-form-item label="报废原因" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['writeoffReason']" rows="4" placeholder="请输入报废原因"/>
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
    name: "MesAncillarytoolWriteoffModal",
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
          add: "/produce/mesAncillarytoolWriteoff/add",
          edit: "/produce/mesAncillarytoolWriteoff/edit",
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
          this.form.setFieldsValue(pick(this.model,'ancillarySn','ancillaryCode','ancillaryName','ancillaryGague','provider','writeoffType','writeoffReason'))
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
        this.form.setFieldsValue(pick(row,'ancillarySn','ancillaryCode','ancillaryName','ancillaryGague','provider','writeoffType','writeoffReason'))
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