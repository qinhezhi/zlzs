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

        <a-form-item label="iqc物料id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['iqcMaterialId']" placeholder="请输入iqc物料id"></a-input>
        </a-form-item>
        <a-form-item label="类型名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['defectTypeName']" placeholder="请输入类型名称"></a-input>
        </a-form-item>
        <a-form-item label="缺陷描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['defectDesc']" placeholder="请输入缺陷描述"></a-input>
        </a-form-item>
        <a-form-item label="不良品数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['defectNum']" placeholder="请输入不良品数量"></a-input>
        </a-form-item>
        <a-form-item label="不良品-致命" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectsNum1']" placeholder="请输入不良品-致命"></a-input>
        </a-form-item>
        <a-form-item label="不良品-严重" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectsNum2']" placeholder="请输入不良品-严重"></a-input>
        </a-form-item>
        <a-form-item label="不良品-轻微" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectsNum3']" placeholder="请输入不良品-轻微"></a-input>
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
    name: "MesIqcDefectModal",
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
          add: "/iqc/mesIqcDefect/add",
          edit: "/iqc/mesIqcDefect/edit",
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
          this.form.setFieldsValue(pick(this.model,'iqcMaterialId','defectTypeName','defectDesc','defectNum','rejectsNum1','rejectsNum2','rejectsNum3'))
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
        this.form.setFieldsValue(pick(row,'iqcMaterialId','defectTypeName','defectDesc','defectNum','rejectsNum1','rejectsNum2','rejectsNum3'))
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