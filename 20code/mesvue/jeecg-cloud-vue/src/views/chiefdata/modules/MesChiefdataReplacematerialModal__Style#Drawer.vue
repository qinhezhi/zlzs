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

        <a-form-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['type']" :trigger-change="true" dictCode="fobid_type" placeholder="请选择类型"/>
        </a-form-item>
        <a-form-item label="有效标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['validToken']" :trigger-change="true" dictCode="yn" placeholder="请选择有效标志"/>
        </a-form-item>
        <a-form-item label="工单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['workDocket']" placeholder="请输入工单"></a-input>
        </a-form-item>
        <a-form-item label="机种" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineSort']" placeholder="请输入机种"></a-input>
        </a-form-item>
        <a-form-item label="机种版本号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineEdition']" placeholder="请输入机种版本号"></a-input>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
        </a-form-item>
        <a-form-item label="主料料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mainCode']" placeholder="请输入主料料号"></a-input>
        </a-form-item>
        <a-form-item label="主料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mainName']" placeholder="请输入主料名称"></a-input>
        </a-form-item>
        <a-form-item label="主料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mainGague']" placeholder="请输入主料规格"></a-input>
        </a-form-item>
        <a-form-item label="替代料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['replaceCode']" placeholder="请输入替代料号"></a-input>
        </a-form-item>
        <a-form-item label="替代料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['replaceName']" placeholder="请输入替代料名称"></a-input>
        </a-form-item>
        <a-form-item label="替代料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['replaceGague']" placeholder="请输入替代料规格"></a-input>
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
    name: "MesChiefdataReplacematerialModal",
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
          add: "/chiefdata/mesChiefdataReplacematerial/add",
          edit: "/chiefdata/mesChiefdataReplacematerial/edit",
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
          this.form.setFieldsValue(pick(this.model,'type','validToken','workDocket','machineSort','machineEdition','notes','mainCode','mainName','mainGague','replaceCode','replaceName','replaceGague'))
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
        this.form.setFieldsValue(pick(row,'type','validToken','workDocket','machineSort','machineEdition','notes','mainCode','mainName','mainGague','replaceCode','replaceName','replaceGague'))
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