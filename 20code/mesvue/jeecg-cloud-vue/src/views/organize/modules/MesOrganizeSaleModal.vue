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

        <a-form-item label="销售组织编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['saleCode']" placeholder="请输入销售组织编号"></a-input>
        </a-form-item>
        <a-form-item label="销售组织名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['saleName']" placeholder="请输入销售组织名称"></a-input>
        </a-form-item>
        <a-form-item label="地址文本名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['address']" placeholder="请输入地址文本名称"></a-input>
        </a-form-item>
        <a-form-item label="统计货币" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['currency']" :trigger-change="true" dictCode="current_money" placeholder="请选择统计货币"/>
        </a-form-item>
        <a-form-item label="销售日历" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['saleCalendar']"
            :trigger-change="true"
            org-fields="id,cal_name"
            dest-fields="calId,saleCalendar"
            code="calendar_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="销售渠道" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-multi-select-tag type="list_multi" v-decorator="['saleChannel']" :trigger-change="true" dictCode="sale_channel" placeholder="请选择销售渠道"/>
        </a-form-item>
        <a-form-item v-show="false" label="日历ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-show="false" v-decorator="['calId']" placeholder="请输入日历ID"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  import JMultiSelectTag from "@/components/dict/JMultiSelectTag"


  export default {
    name: "MesOrganizeSaleModal",
    components: { 
      JDictSelectTag,
      JMultiSelectTag,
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
          add: "/organize/mesOrganizeSale/add",
          edit: "/organize/mesOrganizeSale/edit",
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
          this.form.setFieldsValue(pick(this.model,'saleCode','saleName','address','currency','saleCalendar','saleChannel','calId'))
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
        this.form.setFieldsValue(pick(row,'saleCode','saleName','address','currency','saleCalendar','saleChannel','calId'))
      },

      
    }
  }
</script>