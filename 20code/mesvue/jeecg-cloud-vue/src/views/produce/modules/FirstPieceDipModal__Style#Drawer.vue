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

        <a-form-item label="机型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineType']" placeholder="请输入机型"></a-input>
        </a-form-item>
        <a-form-item label="首检确认项目" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['firstProject']" placeholder="请输入首检确认项目"></a-input>
        </a-form-item>
        <a-form-item label="线别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['lineType']" placeholder="请输入线别"></a-input>
        </a-form-item>
        <a-form-item label="站别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['standBy']" placeholder="请输入站别"></a-input>
        </a-form-item>
        <a-form-item label="日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择日期" v-decorator="['inTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="工艺要求（有、无铅、红胶）" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['craftAsk']" placeholder="请输入工艺要求（有、无铅、红胶）"></a-input>
        </a-form-item>
        <a-form-item label="环保【Y/N】" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['protection']" placeholder="请输入环保【Y/N】"></a-input>
        </a-form-item>
        <a-form-item label="备用1" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query1']" placeholder="请输入备用1"></a-input>
        </a-form-item>
        <a-form-item label="备用2" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query2']" placeholder="请输入备用2"></a-input>
        </a-form-item>
        <a-form-item label="备用3" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query3']" placeholder="请输入备用3"></a-input>
        </a-form-item>
        <a-form-item label="备用4" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query4']" placeholder="请输入备用4"></a-input>
        </a-form-item>
        <a-form-item label="备用5" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query5']" placeholder="请输入备用5"></a-input>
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
    name: "FirstPieceDipModal",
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
          add: "/produce/firstPieceDip/add",
          edit: "/produce/firstPieceDip/edit",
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
          this.form.setFieldsValue(pick(this.model,'machineType','firstProject','lineType','standBy','inTime','craftAsk','protection','query1','query2','query3','query4','query5'))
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
        this.form.setFieldsValue(pick(row,'machineType','firstProject','lineType','standBy','inTime','craftAsk','protection','query1','query2','query3','query4','query5'))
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