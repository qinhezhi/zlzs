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

        <a-form-item label="客户编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['clientCode', validatorRules.clientCode]" placeholder="请输入客户编号"></a-input>
        </a-form-item>
        <a-form-item label="客户名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['clientName', validatorRules.clientName]" placeholder="请输入客户名称"></a-input>
        </a-form-item>
        <a-form-item label="客户简称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['briefName', validatorRules.briefName]" placeholder="请输入客户简称"></a-input>
        </a-form-item>
        <a-form-item label="客户等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['clientGrade']" :trigger-change="true" dictCode="client_grade" placeholder="请选择客户等级"/>
        </a-form-item>
        <a-form-item label="客户LOGO" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-image-upload isMultiple v-decorator="['clientLogo']"></j-image-upload>
        </a-form-item>
        <a-form-item label="BOM格式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['bomFormat']" :trigger-change="true" dictCode="" placeholder="请选择BOM格式"/>
        </a-form-item>
        <a-form-item label="有效标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['ifValid']" :trigger-change="true" dictCode="yn" placeholder="请选择有效标志"/>
        </a-form-item>
        <a-form-item label="客户地址" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['clientAddress']" placeholder="请输入客户地址"></a-input>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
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
  import JImageUpload from '@/components/jeecg/JImageUpload'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesChiefdataClientModal",
    components: { 
      JImageUpload,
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
          clientCode: {
            rules: [
              { required: true, message: '请输入客户编号!'},
            ]
          },
          clientName: {
            rules: [
              { required: true, message: '请输入客户名称!'},
            ]
          },
          briefName: {
            rules: [
              { required: true, message: '请输入客户简称!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataClient/add",
          edit: "/chiefdata/mesChiefdataClient/edit",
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
          this.form.setFieldsValue(pick(this.model,'clientCode','clientName','briefName','clientGrade','clientLogo','bomFormat','ifValid','clientAddress','notes'))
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
        this.form.setFieldsValue(pick(row,'clientCode','clientName','briefName','clientGrade','clientLogo','bomFormat','ifValid','clientAddress','notes'))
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