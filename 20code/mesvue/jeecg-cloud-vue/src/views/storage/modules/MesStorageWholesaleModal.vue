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

       <!-- <a-form-item label="行号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rowNum']" placeholder="请输入行号"></a-input>
        </a-form-item> -->
        <!-- <a-form-item label="基本行号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['baseRownum']" placeholder="请输入基本行号"></a-input>
        </a-form-item>
        <a-form-item label="基本单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['baseCode']" placeholder="请输入基本单号"></a-input>
        </a-form-item> -->
        <a-form-item label="基本单据类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['baseDockettype']" placeholder="请输入基本单据类型"></a-input>
        </a-form-item>
        <a-form-item label="产品编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productCode']" placeholder="请输入产品编号"></a-input>
        </a-form-item>
        <a-form-item label="产品名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productName']" placeholder="请输入产品名称"></a-input>
        </a-form-item>
        <a-form-item label="工厂编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareCode']" placeholder="请输入工厂编号"></a-input>
        </a-form-item>
        <a-form-item label="工厂名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query2']" placeholder="请输入工厂名称"></a-input>
        </a-form-item>
        <a-form-item label="存储位置" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareSite']" placeholder="请输入存储位置"></a-input>
        </a-form-item>
        <a-form-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inwareNum']" placeholder="请输入入库数量"></a-input>
        </a-form-item>
        <!-- <a-form-item label="出库数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['outwareNum']" placeholder="请输入出库数量"></a-input>
        </a-form-item> -->
        <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unit']" placeholder="请输入单位"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'


  export default {
    name: "MesStorageWholesaleModal",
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
          add: "/storage/mesStorageWholesale/add",
          edit: "/storage/mesStorageWholesale/edit",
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
          this.form.setFieldsValue(pick(this.model,'rowNum','baseRownum','baseCode','baseDockettype','productCode','productName','wareCode','query2','wareSite','inwareNum','outwareNum','unit'))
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
        this.form.setFieldsValue(pick(row,'rowNum','baseRownum','baseCode','baseDockettype','productCode','productName','wareCode','query2','wareSite','inwareNum','outwareNum','unit'))
      },

      
    }
  }
</script>