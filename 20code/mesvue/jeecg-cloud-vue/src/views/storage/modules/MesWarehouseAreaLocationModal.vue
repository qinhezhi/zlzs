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

        <a-form-item label="位置名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['locationName']" placeholder="请输入位置名称"></a-input>
        </a-form-item>
        <a-form-item label="位置编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['locationCode']" placeholder="请输入位置编码"></a-input>
        </a-form-item>
        <a-form-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['status']" :trigger-change="true" dictCode="location_status" placeholder="请选择状态"/>
        </a-form-item>
<!--        <a-form-item label="区域ID" :labelCol="labelCol" :wrapperCol="wrapperCol">-->
<!--          <a-input v-decorator="['areaId']" placeholder="请输入区域ID"></a-input>-->
<!--        </a-form-item>-->
        <a-form-item label="客户名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['clientName',validatorRules.clientName]"
            :trigger-change="true"
            org-fields="client_name"
            dest-fields="clientName"
            code="client_search"
            @callback="popupCallback"/>
          <!--<a-input v-decorator="['clientName']" placeholder="请输入客户名称"></a-input>-->
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['remark']" placeholder="请输入备注"></a-input>
        </a-form-item>
<!--        <a-form-item label="备用1" :labelCol="labelCol" :wrapperCol="wrapperCol">-->
<!--          <a-input v-decorator="['query1']" placeholder="请输入备用1"></a-input>-->
<!--        </a-form-item>-->
<!--        <a-form-item label="备用2" :labelCol="labelCol" :wrapperCol="wrapperCol">-->
<!--          <a-input v-decorator="['query2']" placeholder="请输入备用2"></a-input>-->
<!--        </a-form-item>-->
<!--        <a-form-item label="备用3" :labelCol="labelCol" :wrapperCol="wrapperCol">-->
<!--          <a-input v-decorator="['query3']" placeholder="请输入备用3"></a-input>-->
<!--        </a-form-item>-->

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: "MesWarehouseAreaLocationModal",
    components: {
    },
    props:{
      mainId:{
        type:String,
        required:false,
        default:''
      }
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
          clientName: {
            rules: [{
              required: true,
              message: '请选择客户!'
            }, ]
          }
        },
        url: {
          add: "/storage/mesWarehouseArea/addMesWarehouseAreaLocation",
          edit: "/storage/mesWarehouseArea/editMesWarehouseAreaLocation",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','updateBy','updateTime','sysOrgCode','locationName','locationCode','status','areaId','clientName','remark','query1','query2','query3'))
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
            formData['areaId'] = this.mainId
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','updateBy','updateTime','sysOrgCode','locationName','locationCode','status','areaId','clientName','remark','query1','query2','query3'))
      },


    }
  }
</script>
