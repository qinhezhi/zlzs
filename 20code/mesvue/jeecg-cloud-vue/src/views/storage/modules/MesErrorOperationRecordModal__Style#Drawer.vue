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

        <a-form-item label="创建人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createBy']" placeholder="请输入创建人"></a-input>
        </a-form-item>
        <a-form-item label="创建日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择创建日期" v-decorator="['createTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="所属部门" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sysOrgCode']" placeholder="请输入所属部门"></a-input>
        </a-form-item>
        <a-form-item label="操作人ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['operatorId']" placeholder="请输入操作人ID"></a-input>
        </a-form-item>
        <a-form-item label="操作人账号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['operatorAccount']" placeholder="请输入操作人账号"></a-input>
        </a-form-item>
        <a-form-item label="操作人电话" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['phone']" placeholder="请输入操作人电话"></a-input>
        </a-form-item>
        <a-form-item label="操作步骤" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['operationSteps']" placeholder="请输入操作步骤"></a-input>
        </a-form-item>
        <a-form-item label="错误步骤" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wrongSteps']" placeholder="请输入错误步骤"></a-input>
        </a-form-item>
        <a-form-item label="错误原因" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['errorCause']" placeholder="请输入错误原因"></a-input>
        </a-form-item>
        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineType']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['produceGrade']" placeholder="请输入阶别"></a-input>
        </a-form-item>
        <a-form-item label="调用地址" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['callAddress']" placeholder="请输入调用地址"></a-input>
        </a-form-item>
        <a-form-item label="排查方案" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['investigationScheme']" placeholder="请输入排查方案"></a-input>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['remark']" placeholder="请输入备注"></a-input>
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
  import JDate from '@/components/jeecg/JDate'  
  
  export default {
    name: "MesErrorOperationRecordModal",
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
          add: "/storage/mesErrorOperationRecord/add",
          edit: "/storage/mesErrorOperationRecord/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','sysOrgCode','operatorId','operatorAccount','phone','operationSteps','wrongSteps','errorCause','lineType','produceGrade','callAddress','investigationScheme','remark'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','sysOrgCode','operatorId','operatorAccount','phone','operationSteps','wrongSteps','errorCause','lineType','produceGrade','callAddress','investigationScheme','remark'))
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