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

        <a-form-item label="新增方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <!-- <a-input v-decorator="['newgainManner']" placeholder="请输入新增方式"></a-input> -->
          <j-dict-select-tag type="list" v-decorator="['newgainManner']" :trigger-change="true" dictCode="gain_manner" placeholder="请选择新增方式"/>
        </a-form-item>
        <a-form-item label="检测类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkType']" placeholder="请输入检测类型"></a-input>
        </a-form-item>
        <a-form-item label="检测阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['checkGrade']" :trigger-change="true" dictCode="inspect_grade" placeholder="请选择检测阶别"/>
          <!-- <a-input v-decorator="['checkGrade']" placeholder="请输入检测阶别"></a-input> -->
        </a-form-item>
        <a-form-item label="机种/物料" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <!-- <a-input v-decorator="['matOrMac']" placeholder="请输入机种/物料"></a-input> -->
		  <j-popup
		    v-decorator="['matOrMac']"
		    :trigger-change="true"
		    org-fields="materiel_code,product_name,gauge,materiel_type"
		    dest-fields="matOrMac,machineName,machineGague,materielGrade"
		    code="materiel_search"
		    @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="物料类别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielGrade']" placeholder="请输入物料类别"></a-input>
        </a-form-item>
        <a-form-item label="机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineName']" placeholder="请输入机种名称"></a-input>
        </a-form-item>
        <a-form-item label="机种规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineGague']" placeholder="请输入机种规格"></a-input>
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
    name: "MesMaterielCheckprojrctModal",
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
          add: "/inspect/mesMaterielCheckprojrct/add",
          edit: "/inspect/mesMaterielCheckprojrct/edit",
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
          this.form.setFieldsValue(pick(this.model,'newgainManner','checkGrade','matOrMac','materielGrade','checkType','machineName','machineGague'))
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
        this.form.setFieldsValue(pick(row,'newgainManner','checkGrade','matOrMac','materielGrade','checkType','machineName','machineGague'))
      },

      
    }
  }
</script>