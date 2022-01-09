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

        <a-form-item label="公司编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['companyCode']" placeholder="请输入公司编号"></a-input>
        </a-form-item>
        <a-form-item label="公司名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['companyNameone']" placeholder="请输入公司名称"></a-input>
        </a-form-item>
        <a-form-item label="公司名称2" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['companyNametwo']" placeholder="请输入公司名称2"></a-input>
        </a-form-item>
        <a-form-item label="街区" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['address']" placeholder="请输入街区"></a-input>
        </a-form-item>
        <a-form-item label="邮政信箱" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['postalBox']" placeholder="请输入邮政信箱"></a-input>
        </a-form-item>
        <a-form-item label="邮政编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['postalCode']" placeholder="请输入邮政编码"></a-input>
        </a-form-item>
        <a-form-item label="城市" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['city']" placeholder="请输入城市"></a-input>
        </a-form-item>
        <a-form-item label="国家" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['countryKey']" placeholder="请输入国家"></a-input>
        </a-form-item>
        <a-form-item label="语言代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['languageCode']" placeholder="请输入语言代码"></a-input>
        </a-form-item>
        <a-form-item label="货币" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['currency']" :trigger-change="true" dictCode="current_money" placeholder="请选择货币"/>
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesOrganizeCompanyModal",
    components: { 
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
        },
        url: {
          add: "/organize/mesOrganizeCompany/add",
          edit: "/organize/mesOrganizeCompany/edit",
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
          this.form.setFieldsValue(pick(this.model,'companyCode','companyNameone','companyNametwo','address','postalBox','postalCode','city','countryKey','languageCode','currency'))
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
        this.form.setFieldsValue(pick(row,'companyCode','companyNameone','companyNametwo','address','postalBox','postalCode','city','countryKey','languageCode','currency'))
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