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

        <a-form-item label="返工制令单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['reworkCommandbill']" placeholder="请输入返工制令单"></a-input>
        </a-form-item>
        <a-form-item label="返工工艺" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['reworkCraft']" placeholder="请输入返工工艺"></a-input>
        </a-form-item>
        <a-form-item label="投入工序" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inputProcess']" placeholder="请输入投入工序"></a-input>
        </a-form-item>
        <a-form-item label="返工机种" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['reworkMechanism']" placeholder="请输入返工机种"></a-input>
        </a-form-item>
        <a-form-item label="计划数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['plantNum']" placeholder="请输入计划数量"></a-input>
        </a-form-item>
        <a-form-item label="返工数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['reworkNum']" placeholder="请输入返工数量"></a-input>
        </a-form-item>
        <a-form-item label="原单返工" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-multi-select-tag type="checkbox" v-decorator="['originalRework']" :trigger-change="true" dictCode="yn" placeholder="请选择原单返工"/>
        </a-form-item>
        <a-form-item label="文件名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-upload v-decorator="['fileName']" :trigger-change="true"></j-upload>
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
  import JUpload from '@/components/jeecg/JUpload'
  import JMultiSelectTag from "@/components/dict/JMultiSelectTag"
  
  export default {
    name: "MesReworkDocketModal",
    components: { 
      JUpload,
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
          add: "/produce/mesReworkDocket/add",
          edit: "/produce/mesReworkDocket/edit",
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
          this.form.setFieldsValue(pick(this.model,'reworkCommandbill','reworkCraft','inputProcess','reworkMechanism','plantNum','reworkNum','originalRework','fileName','notes'))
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
        this.form.setFieldsValue(pick(row,'reworkCommandbill','reworkCraft','inputProcess','reworkMechanism','plantNum','reworkNum','originalRework','fileName','notes'))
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