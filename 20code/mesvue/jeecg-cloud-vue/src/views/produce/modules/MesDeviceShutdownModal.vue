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

        <a-form-item label="设备SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['deviceSn']"
            :trigger-change="true"
            org-fields="id,device_sn,device_name,device_type"
            dest-fields="deviceId,deviceSn,deviceName,deviceType"
            code="device_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="设备名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['deviceName']" placeholder="请输入设备名称"></a-input>
        </a-form-item>
        <a-form-item label="设备类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['deviceType']" placeholder="请输入设备类型"></a-input>
        </a-form-item>
        <a-form-item label="停机类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
            <j-dict-select-tag type="list" v-decorator="['shutdownType']" :trigger-change="true" dictCode="shutdown_type" placeholder="请选择停机类型"/>
          </a-form-item>
        <a-form-item label="开始时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择开始时间" v-decorator="['startTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="结束时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择结束时间" v-decorator="['endTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="停机原因" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['shutdownReason']" placeholder="请输入停机原因"></a-input>
        </a-form-item>
        <a-form-item label="临时处理方法" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['tempHandleway']" rows="4" placeholder="请输入临时处理方法"/>
        </a-form-item>
        <a-form-item label="长期处理方法" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['longtimeHandleway']" rows="4" placeholder="请输入长期处理方法"/>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
        </a-form-item>
        <a-form-item v-show="false" label="设备ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-show="false" v-decorator="['deviceId']" placeholder="请输入设备ID"></a-input>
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"


  export default {
    name: "MesDeviceShutdownModal",
    components: { 
      JDate,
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
          add: "/produce/mesDeviceShutdown/add",
          edit: "/produce/mesDeviceShutdown/edit",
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
          this.form.setFieldsValue(pick(this.model,'deviceSn','deviceName','deviceType','shutdownType','startTime','endTime','shutdownReason','tempHandleway','longtimeHandleway','notes','deviceId'))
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
        this.form.setFieldsValue(pick(row,'deviceSn','deviceName','deviceType','shutdownType','startTime','endTime','shutdownReason','tempHandleway','longtimeHandleway','notes','deviceId'))
      },

      
    }
  }
</script>