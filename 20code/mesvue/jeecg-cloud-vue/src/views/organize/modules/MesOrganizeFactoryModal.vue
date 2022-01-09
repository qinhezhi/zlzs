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

        <a-form-item label="工厂编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['facCode']" placeholder="请输入工厂编号"></a-input>
        </a-form-item>
        <a-form-item label="名称1" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['facNameone']" placeholder="请输入名称1"></a-input>
        </a-form-item>
        <a-form-item label="名称2" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['facNametwo']" placeholder="请输入名称2"></a-input>
        </a-form-item>
        <a-form-item label="语言代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['languageCode']" placeholder="请输入语言代码"></a-input>
        </a-form-item>
        <a-form-item label="门牌号/街" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['address']" placeholder="请输入门牌号/街"></a-input>
        </a-form-item>
        <a-form-item label="邮政信箱" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['postalBox']" placeholder="请输入邮政信箱"></a-input>
        </a-form-item>
        <a-form-item label="邮政编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['postalCode']" placeholder="请输入邮政编码"></a-input>
        </a-form-item>
        <a-form-item label="城市" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['city']" placeholder="请输入城市"></a-input>
        </a-form-item>
        <a-form-item label="国家键值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['countryKey']" placeholder="请输入国家键值"></a-input>
        </a-form-item>
        <a-form-item label="地区" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['region']" placeholder="请输入地区"></a-input>
        </a-form-item>
        <a-form-item label="县代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['countyCode']" placeholder="请输入县代码"></a-input>
        </a-form-item>
        <a-form-item label="城市代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cityCode']" placeholder="请输入城市代码"></a-input>
        </a-form-item>
        <a-form-item label="地区税务代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['regionTaxCode']" placeholder="请输入地区税务代码"></a-input>
        </a-form-item>
        <a-form-item label="工厂日历" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['facCalendar']"
            :trigger-change="true"
            org-fields="id,cal_name"
            dest-fields="calId,facCalendar"
            code="calendar_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item v-show="false" label="日历ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-show="false" v-decorator="['calId']" placeholder="请输入日历ID"></a-input>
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
    name: "MesOrganizeFactoryModal",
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
          add: "/organize/mesOrganizeFactory/add",
          edit: "/organize/mesOrganizeFactory/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','facCode','facNameone','facNametwo','languageCode','address','postalBox','postalCode','city','countryKey','region','countyCode','cityCode','regionTaxCode','facCalendar','calId'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','facCode','facNameone','facNametwo','languageCode','address','postalBox','postalCode','city','countryKey','region','countyCode','cityCode','regionTaxCode','facCalendar','calId'))
      },

      
    }
  }
</script>