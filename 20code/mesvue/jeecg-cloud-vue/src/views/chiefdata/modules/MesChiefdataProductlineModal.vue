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

        <a-form-item label="产线编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productlineCode', validatorRules.productlineCode]" placeholder="请输入产线编号"></a-input>
        </a-form-item>
        <a-form-item label="产线类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['productlineType']" :trigger-change="true" dictCode="productline_type" placeholder="请选择产线类型"/>
        </a-form-item>
        <a-form-item label="产线名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productlineName', validatorRules.productlineName]" placeholder="请输入产线名称"></a-input>
        </a-form-item>
        <a-form-item label="产线负责人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <!--<a-input v-decorator="['productlineOfficer']" placeholder="请输入产线负责人"></a-input>-->
          <j-select-multi-user
            v-decorator="['productlineOfficer']"
            :buttons="false"
            :multiple="true"
            placeholder="请选择用户"
            :returnKeys="['id', 'username']"
          />
        </a-form-item>
        <a-form-item label="PCB电脑IP" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query1']" placeholder="请输入PCB电脑IP"></a-input>
        </a-form-item>
        <a-form-item label="产能" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query3']" placeholder="请输入产能"></a-input>
        </a-form-item>
      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'
  import JSelectMultiUser from '@/components/jeecgbiz/JSelectMultiUser'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"


  export default {
    name: "MesChiefdataProductlineModal",
    components: { 
      JDictSelectTag,JSelectMultiUser,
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
          productlineCode: {
            rules: [
              { required: true, message: '请输入产线编号!'},
            ]
          },
          productlineName: {
            rules: [
              { required: true, message: '请输入产线名称!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataProductline/add",
          edit: "/chiefdata/mesChiefdataProductline/edit",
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
          this.form.setFieldsValue(pick(this.model,'productlineCode','productlineType','productlineName','productlineOfficer','query1','query3'))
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
        this.form.setFieldsValue(pick(row,'productlineCode','productlineType','productlineName','productlineOfficer','query1','query3'))
      },

      
    }
  }
</script>