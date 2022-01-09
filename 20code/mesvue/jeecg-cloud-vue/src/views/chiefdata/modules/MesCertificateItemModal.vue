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

        <a-form-item label="移动编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mobileCode']" placeholder="请输入移动编号"></a-input>
        </a-form-item>
        <a-form-item label="移动类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['mobileType']" placeholder="请输入移动类型"></a-input>
        </a-form-item>
        <a-form-item label="物料编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielCode']" placeholder="请输入物料编号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="录入数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inputNum']" placeholder="请输入录入数量"></a-input>
        </a-form-item>
        <a-form-item label="录入项单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inputUnit']" placeholder="请输入录入项单位"></a-input>
        </a-form-item>
        <a-form-item label="工厂" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['factory']" placeholder="请输入工厂"></a-input>
        </a-form-item>
        <a-form-item label="存储位置" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['storageSite']" placeholder="请输入存储位置"></a-input>
        </a-form-item>
        <a-form-item label="预留编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['reserveCode']" placeholder="请输入预留编号"></a-input>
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
    name: "MesCertificateItemModal",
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
        },
        url: {
          add: "/chiefdata/mesCertificatePerk/addMesCertificateItem",
          edit: "/chiefdata/mesCertificatePerk/editMesCertificateItem",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','updateBy','updateTime','sysOrgCode','mobileCode','mobileType','materielCode','materielName','inputNum','inputUnit','factory','storageSite','reserveCode','perkId','query1','query2','query3','query4','query5','query6'))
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
            formData['perkId'] = this.mainId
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','updateBy','updateTime','sysOrgCode','mobileCode','mobileType','materielCode','materielName','inputNum','inputUnit','factory','storageSite','reserveCode','perkId','query1','query2','query3','query4','query5','query6'))
      },


    }
  }
</script>
