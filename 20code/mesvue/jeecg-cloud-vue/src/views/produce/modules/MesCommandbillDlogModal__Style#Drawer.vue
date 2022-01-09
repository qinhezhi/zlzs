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

        <a-form-item label="制令单bom编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['pitemId', validatorRules.pitemId]" placeholder="请输入制令单bom编号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielName', validatorRules.materielName]" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="发料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input-number v-decorator="['materielNum', validatorRules.materielNum]" placeholder="请输入发料数量" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="发料类型 " :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielType', validatorRules.materielType]" placeholder="请输入发料类型 "></a-input>
        </a-form-item>
        <a-form-item label="制令单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillId', validatorRules.commandbillId]" placeholder="请输入制令单id"></a-input>
        </a-form-item>
        <a-form-item label="制令单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillCode', validatorRules.commandbillCode]" placeholder="请输入制令单号"></a-input>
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
    name: "MesCommandbillDlogModal",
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
          pitemId: {
            rules: [
              { required: true, message: '请输入制令单bom编号!'},
            ]
          },
          materielName: {
            rules: [
              { required: true, message: '请输入物料名称!'},
            ]
          },
          materielNum: {
            rules: [
              { required: true, message: '请输入发料数量!'},
            ]
          },
          materielType: {
            rules: [
              { required: true, message: '请输入发料类型 !'},
            ]
          },
          commandbillId: {
            rules: [
              { required: true, message: '请输入制令单id!'},
            ]
          },
          commandbillCode: {
            rules: [
              { required: true, message: '请输入制令单号!'},
            ]
          },
        },
        url: {
          add: "/produce/mesCommandbillDlog/add",
          edit: "/produce/mesCommandbillDlog/edit",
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
          this.form.setFieldsValue(pick(this.model,'pitemId','materielName','materielNum','materielType','commandbillId','commandbillCode'))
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
        this.form.setFieldsValue(pick(row,'pitemId','materielName','materielNum','materielType','commandbillId','commandbillCode'))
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