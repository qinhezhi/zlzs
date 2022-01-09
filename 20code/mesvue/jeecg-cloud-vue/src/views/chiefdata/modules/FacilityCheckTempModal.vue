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

        <a-form-item label="设备名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['facilityName', validatorRules.facilityName]" :trigger-change="true" dictCode="facility_name_temp" placeholder="请选择设备名称"/>
        </a-form-item>
        <a-form-item label="模板类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['tempType', validatorRules.tempType]" :trigger-change="true" dictCode="facility_temp_type" placeholder="请选择模板类型"/>
        </a-form-item>
        <!--<a-form-item label="模板分类" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['tempSort', validatorRules.tempSort]" placeholder="请输入模板分类"></a-input>
        </a-form-item>-->
        <a-form-item label="模板分类" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['tempSort', validatorRules.tempSort]" :trigger-change="true" dictCode="maintenance_cycle" placeholder="请选择模板分类"/>
        </a-form-item>
        <a-form-item label="项目" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['project', validatorRules.project]" placeholder="请输入项目"></a-input>
        </a-form-item>
        <a-form-item label="标准" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['standard']" placeholder="请输入标准"></a-input>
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
    name: "FacilityCheckTempModal",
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
          facilityName: {
            rules: [
              { required: true, message: '请输入设备名称!'},
            ]
          },
          tempType: {
            rules: [
              { required: true, message: '请输入模板类型!'},
            ]
          },
          tempSort: {
            rules: [
              { required: true, message: '请输入模板分类!'},
            ]
          },
          project: {
            rules: [
              { required: true, message: '请输入项目!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/facilityCheckTemp/add",
          edit: "/chiefdata/facilityCheckTemp/edit",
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
          this.form.setFieldsValue(pick(this.model,'facilityName','tempType','tempSort','project','standard'))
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
        this.form.setFieldsValue(pick(row,'facilityName','tempType','tempSort','project','standard'))
      },

      
    }
  }
</script>