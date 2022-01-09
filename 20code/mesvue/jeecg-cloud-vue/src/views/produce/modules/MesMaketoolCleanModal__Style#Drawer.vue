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

        <a-form-item label="制具SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maketoolSn']" placeholder="请输入制具SN"></a-input>
        </a-form-item>
        <a-form-item label="制具类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maketoolType']" placeholder="请输入制具类型"></a-input>
        </a-form-item>
        <a-form-item label="制具料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maketoolCode']" placeholder="请输入制具料号"></a-input>
        </a-form-item>
        <a-form-item label="制具名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maketoolName']" placeholder="请输入制具名称"></a-input>
        </a-form-item>
        <a-form-item label="清洗人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cleanPerson']" placeholder="请输入清洗人"></a-input>
        </a-form-item>
        <a-form-item label="清洗时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择清洗时间" v-decorator="['cleanTime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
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
  import JDate from '@/components/jeecg/JDate'  
  
  export default {
    name: "MesMaketoolCleanModal",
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
          add: "/produce/mesMaketoolClean/add",
          edit: "/produce/mesMaketoolClean/edit",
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
          this.form.setFieldsValue(pick(this.model,'maketoolSn','maketoolType','maketoolCode','maketoolName','cleanPerson','cleanTime'))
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
        this.form.setFieldsValue(pick(row,'maketoolSn','maketoolType','maketoolCode','maketoolName','cleanPerson','cleanTime'))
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