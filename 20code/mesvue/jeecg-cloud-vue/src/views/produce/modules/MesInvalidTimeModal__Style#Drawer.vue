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

        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineType']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="制令单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandBill']" placeholder="请输入制令单"></a-input>
        </a-form-item>
        <a-form-item label="工单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['workBill']" placeholder="请输入工单"></a-input>
        </a-form-item>
        <a-form-item label="开始停线时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择开始停线时间" v-decorator="['startStayline']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="结束停线时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择结束停线时间" v-decorator="['endStayline']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="停线类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['staylineType']" placeholder="请输入停线类型"></a-input>
        </a-form-item>
        <a-form-item label="维护原因" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['repairReason']" rows="4" placeholder="请输入维护原因"/>
        </a-form-item>
        <a-form-item label="维护人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['repairPerson']" placeholder="请输入维护人"></a-input>
        </a-form-item>
        <a-form-item label="维护时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择维护时间" v-decorator="['repairTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="审核结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['verifyResult']" placeholder="请输入审核结果"></a-input>
        </a-form-item>
        <a-form-item label="审核意见" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['verifyOpinion']" rows="4" placeholder="请输入审核意见"/>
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
    name: "MesInvalidTimeModal",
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
          add: "/produce/mesInvalidTime/add",
          edit: "/produce/mesInvalidTime/edit",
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
          this.form.setFieldsValue(pick(this.model,'lineType','commandBill','workBill','startStayline','endStayline','staylineType','repairReason','repairPerson','repairTime','verifyResult','verifyOpinion'))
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
        this.form.setFieldsValue(pick(row,'lineType','commandBill','workBill','startStayline','endStayline','staylineType','repairReason','repairPerson','repairTime','verifyResult','verifyOpinion'))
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