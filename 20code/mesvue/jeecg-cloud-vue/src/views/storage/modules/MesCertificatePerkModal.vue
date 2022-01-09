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

        <a-form-item label="凭证日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择凭证日期" v-decorator="['cerDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="物料凭证年度" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cerYear']" placeholder="请输入物料凭证年度"></a-input>
        </a-form-item>
        <a-form-item label="录入日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择录入日期" v-decorator="['enrollDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="过账日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择过账日期" v-decorator="['accountDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="输入时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择输入时间" v-decorator="['inputTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="事件编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['affairCode']" placeholder="请输入事件编号"></a-input>
        </a-form-item>
        <a-form-item label="事件类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['affairType']" placeholder="请输入事件类型"></a-input>
        </a-form-item>
        <!-- <a-form-item label="事件名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['affairName']" placeholder="请输入事件名称"></a-input>
        </a-form-item> -->
        <a-form-item label="事件描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['affairContent']" placeholder="请输入事件描述"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'
  import JDate from '@/components/jeecg/JDate'  

  export default {
    name: "MesCertificatePerkModal",
    components: { 
      JDate,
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
          add: "/storage/mesCertificatePerk/add",
          edit: "/storage/mesCertificatePerk/edit",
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
          this.form.setFieldsValue(pick(this.model,'cerDate','cerYear','enrollDate','accountDate','inputTime','affairCode','affairType','affairName','affairContent'))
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
        this.form.setFieldsValue(pick(row,'cerDate','cerYear','enrollDate','accountDate','inputTime','affairCode','affairType','affairName','affairContent'))
      },

      
    }
  }
</script>