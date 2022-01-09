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
          <j-date placeholder="请选择创建日期" v-decorator="['createTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="所属部门" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sysOrgCode']" placeholder="请输入所属部门"></a-input>
        </a-form-item>
        <a-form-item label="制令单id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandId']" placeholder="请输入制令单id"></a-input>
        </a-form-item>
        <a-form-item label="制令单代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandCode']" placeholder="请输入制令单代码"></a-input>
        </a-form-item>
        <a-form-item label="客户" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cusName']" placeholder="请输入客户"></a-input>
        </a-form-item>
        <a-form-item label="日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择日期" v-decorator="['inDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="工序" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['workType']" placeholder="请输入工序"></a-input>
        </a-form-item>
        <a-form-item label="机型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mecType']" placeholder="请输入机型"></a-input>
        </a-form-item>
        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineType']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="站别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['staType']" placeholder="请输入站别"></a-input>
        </a-form-item>
        <a-form-item label="检验数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkNum']" placeholder="请输入检验数量"></a-input>
        </a-form-item>
        <a-form-item label="检测项目" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkPro']" placeholder="请输入检测项目"></a-input>
        </a-form-item>
        <a-form-item label="结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['result']" placeholder="请输入结果"></a-input>
        </a-form-item>
        <a-form-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkType']" placeholder="请输入类型"></a-input>
        </a-form-item>
        <a-form-item label="人员id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['userId']" placeholder="请输入人员id"></a-input>
        </a-form-item>
        <a-form-item label="人员姓名" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['userName']" placeholder="请输入人员姓名"></a-input>
        </a-form-item>
        <a-form-item label="不良数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badNum']" placeholder="请输入不良数"></a-input>
        </a-form-item>
        <a-form-item label="处理结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['dealResult']" rows="4" placeholder="请输入处理结果"/>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['remark']" rows="4" placeholder="请输入备注"/>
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
    name: "MesChooseCheckLogModal",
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
          add: "/inspect/mesChooseCheckLog/add",
          edit: "/inspect/mesChooseCheckLog/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','sysOrgCode','commandId','commandCode','cusName','inDate','workType','mecType','lineType','staType','checkNum','checkPro','result','checkType','userId','userName','badNum','dealResult','remark'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','sysOrgCode','commandId','commandCode','cusName','inDate','workType','mecType','lineType','staType','checkNum','checkPro','result','checkType','userId','userName','badNum','dealResult','remark'))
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