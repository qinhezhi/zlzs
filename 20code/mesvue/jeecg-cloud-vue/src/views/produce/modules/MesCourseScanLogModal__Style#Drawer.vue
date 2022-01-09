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

        <a-form-item label="FEEDER SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['feederSn']" placeholder="请输入FEEDER SN"></a-input>
        </a-form-item>
        <a-form-item label="使用通道" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['passage']" placeholder="请输入使用通道"></a-input>
        </a-form-item>
        <a-form-item label="物料id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielId']" placeholder="请输入物料id"></a-input>
        </a-form-item>
        <a-form-item label="料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielCode']" placeholder="请输入料号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="工厂编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareCode']" placeholder="请输入工厂编号"></a-input>
        </a-form-item>
        <a-form-item label="工厂名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareName']" placeholder="请输入工厂名称"></a-input>
        </a-form-item>
        <a-form-item label="存储位置" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareSite']" placeholder="请输入存储位置"></a-input>
        </a-form-item>
        <a-form-item label="用量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['quantity']" placeholder="请输入用量"></a-input>
        </a-form-item>
        <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unit']" placeholder="请输入单位"></a-input>
        </a-form-item>
        <a-form-item label="制令单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillId']" placeholder="请输入制令单id"></a-input>
        </a-form-item>
        <a-form-item label="制令单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandbillCode']" placeholder="请输入制令单号"></a-input>
        </a-form-item>
        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineType']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="二维码编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['storageId']" placeholder="请输入二维码编号"></a-input>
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
    name: "MesCourseScanLogModal",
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
          add: "/produce/mesCourseScanLog/add",
          edit: "/produce/mesCourseScanLog/edit",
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
          this.form.setFieldsValue(pick(this.model,'feederSn','passage','materielId','materielCode','materielName','wareCode','wareName','wareSite','quantity','unit','commandbillId','commandbillCode','lineType','storageId'))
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
        this.form.setFieldsValue(pick(row,'feederSn','passage','materielId','materielCode','materielName','wareCode','wareName','wareSite','quantity','unit','commandbillId','commandbillCode','lineType','storageId'))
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