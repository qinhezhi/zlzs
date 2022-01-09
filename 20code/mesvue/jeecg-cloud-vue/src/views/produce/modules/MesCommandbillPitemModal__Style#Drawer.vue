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

        <a-form-item label="物料类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielType']" placeholder="请输入物料类型"></a-input>
        </a-form-item>
        <a-form-item label="料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielCode']" placeholder="请输入料号"></a-input>
        </a-form-item>
        <a-form-item label="物料" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielName']" placeholder="请输入物料"></a-input>
        </a-form-item>
        <a-form-item label="物料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielGauge']" placeholder="请输入物料规格"></a-input>
        </a-form-item>
        <a-form-item label="需求数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['requireNum']" placeholder="请输入需求数量"></a-input>
        </a-form-item>
        <a-form-item label="计量单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['countUnit']" placeholder="请输入计量单位"></a-input>
        </a-form-item>
        <a-form-item label="提货数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['pickupNum']" placeholder="请输入提货数量"></a-input>
        </a-form-item>
        <a-form-item label="承诺数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commitNum']" placeholder="请输入承诺数量"></a-input>
        </a-form-item>
        <a-form-item label="工厂编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['factoryCode']" placeholder="请输入工厂编号"></a-input>
        </a-form-item>
        <a-form-item label="工厂名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['factoryName']" placeholder="请输入工厂名称"></a-input>
        </a-form-item>
        <a-form-item label="库存地点" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['storageSite']" placeholder="请输入库存地点"></a-input>
        </a-form-item>
        <a-form-item label="正面用量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['frontQuantity']" placeholder="请输入正面用量"></a-input>
        </a-form-item>
        <a-form-item label="库存数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['stockNum']" placeholder="请输入库存数量"></a-input>
        </a-form-item>
        <a-form-item label="已发料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['deliveryNum']" placeholder="请输入已发料数量"></a-input>
        </a-form-item>
        <a-form-item label="未上料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unglazeNum']" placeholder="请输入未上料数量"></a-input>
        </a-form-item>
        <a-form-item label="发料状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ifDelivery']" placeholder="请输入发料状态"></a-input>
        </a-form-item>
        <a-form-item label="上料状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ifGlaze']" placeholder="请输入上料状态"></a-input>
        </a-form-item>
        <a-form-item label="真实数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['realNum']" placeholder="请输入真实数量"></a-input>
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
    name: "MesCommandbillPitemModal",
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
          add: "/produce/mesCommandbillPitem/add",
          edit: "/produce/mesCommandbillPitem/edit",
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
          this.form.setFieldsValue(pick(this.model,'materielType','materielCode','materielName','materielGauge','requireNum','countUnit','pickupNum','commitNum','factoryCode','factoryName','storageSite','frontQuantity','stockNum','deliveryNum','unglazeNum','ifDelivery','ifGlaze','realNum'))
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
        this.form.setFieldsValue(pick(row,'materielType','materielCode','materielName','materielGauge','requireNum','countUnit','pickupNum','commitNum','factoryCode','factoryName','storageSite','frontQuantity','stockNum','deliveryNum','unglazeNum','ifDelivery','ifGlaze','realNum'))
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