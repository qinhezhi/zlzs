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

        <a-form-item label="单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['askCode']" placeholder="请输入单号"></a-input>
        </a-form-item>
        <a-form-item label="请购部门" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['askDepart']" placeholder="请输入请购部门"></a-input>
        </a-form-item>
        <a-form-item label="请购人员" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['askPerson']" placeholder="请输入请购人员"></a-input>
        </a-form-item>
        <a-form-item label="请购日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择请购日期" v-decorator="['askDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="必须日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择必须日期" v-decorator="['necessaryDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="请购原因" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['askReason']" placeholder="请输入请购原因"></a-input>
        </a-form-item>
        <a-form-item label="审批人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['verifyPerson']" placeholder="请输入审批人"></a-input>
        </a-form-item>
        <a-form-item label="审批状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['verifyState']" placeholder="请输入审批状态"></a-input>
        </a-form-item>
        <a-form-item label="单据状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['docketState']" placeholder="请输入单据状态"></a-input>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'
  import JDate from '@/components/jeecg/JDate'  

  export default {
    name: "MesOrderAskpurchaseModal",
    components: { 
      JDate,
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
          add: "/order/mesOrderAskpurchase/add",
          edit: "/order/mesOrderAskpurchase/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','askCode','askDepart','askPerson','askDate','necessaryDate','askReason','verifyPerson','verifyState','docketState','notes'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','askCode','askDepart','askPerson','askDate','necessaryDate','askReason','verifyPerson','verifyState','docketState','notes'))
      },

      
    }
  }
</script>