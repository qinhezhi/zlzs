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

        <a-form-item label="序号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sequence']" placeholder="请输入序号"></a-input>
        </a-form-item>
        <a-form-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['providerName']" placeholder="请输入供应商名称"></a-input>
        </a-form-item>
        <a-form-item label="来料日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择来料日期" v-decorator="['receiveDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="物料编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielCode']" placeholder="请输入物料编号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="来料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['receiveNum']" placeholder="请输入来料数量"></a-input>
        </a-form-item>
        <a-form-item label="抽样数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sampleNum']" placeholder="请输入抽样数量"></a-input>
        </a-form-item>
        <a-form-item label="原值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['originalValue']" placeholder="请输入原值"></a-input>
        </a-form-item>
        <a-form-item label="测试值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['testValue']" placeholder="请输入测试值"></a-input>
        </a-form-item>
        <a-form-item label="来料批次" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['receiveBatch']" placeholder="请输入来料批次"></a-input>
        </a-form-item>
        <a-form-item label="检验结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectResult']" placeholder="请输入检验结果"></a-input>
        </a-form-item>
        <a-form-item label="IQC检验员" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['iqcPerson']" placeholder="请输入IQC检验员"></a-input>
        </a-form-item>
        <a-form-item label="检验日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择检验日期" v-decorator="['inspectDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="检验不良描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badContent']" placeholder="请输入检验不良描述"></a-input>
        </a-form-item>
        <a-form-item label="处理结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['dealResult']" placeholder="请输入处理结果"></a-input>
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
  import JDate from '@/components/jeecg/JDate'  
  
  export default {
    name: "MesIqcReceiveModal",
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
          add: "/inspect/mesIqcReceive/add",
          edit: "/inspect/mesIqcReceive/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','sequence','providerName','receiveDate','materielCode','materielName','receiveNum','sampleNum','originalValue','testValue','receiveBatch','inspectResult','iqcPerson','inspectDate','badContent','dealResult','notes'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','sequence','providerName','receiveDate','materielCode','materielName','receiveNum','sampleNum','originalValue','testValue','receiveBatch','inspectResult','iqcPerson','inspectDate','badContent','dealResult','notes'))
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