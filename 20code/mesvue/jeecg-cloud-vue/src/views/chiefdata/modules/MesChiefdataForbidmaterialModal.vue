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

        <a-form-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['fobidType', validatorRules.fobidType]" :trigger-change="true" dictCode="fobid_type" placeholder="请选择类型"/>
        </a-form-item>
        <a-form-item label="有效标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['validToken']" :trigger-change="true" dictCode="yn" placeholder="请选择有效标志"/>
        </a-form-item>
        <a-form-item label="工单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['workDocket']"
            :trigger-change="true"
            org-fields="workbill_code,mechanism_name,mechanism_edition"
            dest-fields="workDocket,machineSort,machineEdition"
            code="workmechanism_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="机种" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineSort', validatorRules.machineSort]" placeholder="请输入机种"></a-input>
        </a-form-item>
        <a-form-item label="机种版本号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineEdition']" placeholder="请输入机种版本号"></a-input>
        </a-form-item>
        <a-form-item label="禁用料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['forbidCode', validatorRules.forbidCode]"
            :trigger-change="true"
            org-fields="materiel_code,product_name,gauge"
            dest-fields="forbidCode,materialName,materialGague"
            code="materiel_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="料号名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materialName']" placeholder="请输入料号名称"></a-input>
        </a-form-item>
        <a-form-item label="料号规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materialGague']" placeholder="请输入料号规格"></a-input>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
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


  export default {
    name: "MesChiefdataForbidmaterialModal",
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
          fobidType: {
            rules: [
              { required: true, message: '请输入类型!'},
            ]
          },
          machineSort: {
            rules: [
              { required: true, message: '请输入机种!'},
            ]
          },
          forbidCode: {
            rules: [
              { required: true, message: '请输入禁用料号!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataForbidmaterial/add",
          edit: "/chiefdata/mesChiefdataForbidmaterial/edit",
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
          this.form.setFieldsValue(pick(this.model,'fobidType','validToken','workDocket','machineSort','machineEdition','forbidCode','materialName','materialGague','notes'))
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
        this.form.setFieldsValue(pick(row,'fobidType','validToken','workDocket','machineSort','machineEdition','forbidCode','materialName','materialGague','notes'))
      },

      
    }
  }
</script>