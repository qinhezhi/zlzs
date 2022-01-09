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

        <a-form-item label="物料编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productCode']" placeholder="请输入物料编码"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="物料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielGauge']" placeholder="请输入物料规格"></a-input>
        </a-form-item>
        <a-form-item label="物料来源" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['supplierName']" placeholder="请输入物料来源"></a-input>
        </a-form-item>
        <a-form-item label="打印时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择打印时间" v-decorator="['createTimeDy']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="打印人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createByDy']" placeholder="请输入打印人"></a-input>
        </a-form-item>
        <a-form-item label="收货时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择收货时间" v-decorator="['createTimeSh']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="收货人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createBySh']" placeholder="请输入收货人"></a-input>
        </a-form-item>
        <a-form-item label="收货数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inwareNumSh']" placeholder="请输入收货数量"></a-input>
        </a-form-item>
        <a-form-item label="入库时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择入库时间" v-decorator="['createTimeRk']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="入库人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createByRk']" placeholder="请输入入库人"></a-input>
        </a-form-item>
        <a-form-item label="入库数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inwareNumRk']" placeholder="请输入入库数量"></a-input>
        </a-form-item>
        <a-form-item label="发料时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择发料时间" v-decorator="['createTimeFl']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="发料人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createByFl']" placeholder="请输入发料人"></a-input>
        </a-form-item>
        <a-form-item label="发料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['outwareNum']" placeholder="请输入发料数量"></a-input>
        </a-form-item>
        <a-form-item label="物料结余" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productJc']" placeholder="请输入物料结余"></a-input>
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
    name: "MesMaterielTraceabilityModal",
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
          add: "/storage/mesMaterielTraceability/add",
          edit: "/storage/mesMaterielTraceability/edit",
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
          this.form.setFieldsValue(pick(this.model,'productCode','productName','materielGauge','supplierName','createTimeDy','createByDy','createTimeSh','createBySh','inwareNumSh','createTimeRk','createByRk','inwareNumRk','createTimeFl','createByFl','outwareNum','productJc'))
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
        this.form.setFieldsValue(pick(row,'productCode','productName','materielGauge','supplierName','createTimeDy','createByDy','createTimeSh','createBySh','inwareNumSh','createTimeRk','createByRk','inwareNumRk','createTimeFl','createByFl','outwareNum','productJc'))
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