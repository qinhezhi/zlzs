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
        <a-form-item label="客户" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['client']" placeholder="请输入客户"></a-input>
        </a-form-item>
        <a-form-item label="日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择日期" v-decorator="['checkDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="班别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['classSort']" placeholder="请输入班别"></a-input>
        </a-form-item>
        <a-form-item label="工序" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['produceProcedure']" placeholder="请输入工序"></a-input>
        </a-form-item>
        <a-form-item label="机型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineSize']" placeholder="请输入机型"></a-input>
        </a-form-item>
        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineSort']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="站别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['stationSort']" placeholder="请输入站别"></a-input>
        </a-form-item>
        <a-form-item label="工单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['workbillCode']" placeholder="请输入工单号"></a-input>
        </a-form-item>
        <a-form-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['controlNum']" placeholder="请输入数量"></a-input>
        </a-form-item>
        <a-form-item label="不良现象" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badPhenomenon']" placeholder="请输入不良现象"></a-input>
        </a-form-item>
        <a-form-item label="处理方法" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['dealWay']" placeholder="请输入处理方法"></a-input>
        </a-form-item>
        <a-form-item label="验证结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectResult']" placeholder="请输入验证结果"></a-input>
        </a-form-item>
        <a-form-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['state']" placeholder="请输入状态"></a-input>
        </a-form-item>
        <a-form-item label="批准人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['confirmPerson']" placeholder="请输入批准人"></a-input>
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
    name: "MesAbnormalControlModal",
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
          add: "/inspect/mesAbnormalControl/add",
          edit: "/inspect/mesAbnormalControl/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','sequence','client','checkDate','classSort','produceProcedure','machineSize','lineSort','stationSort','workbillCode','controlNum','badPhenomenon','dealWay','inspectResult','state','confirmPerson','notes'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','sequence','client','checkDate','classSort','produceProcedure','machineSize','lineSort','stationSort','workbillCode','controlNum','badPhenomenon','dealWay','inspectResult','state','confirmPerson','notes'))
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