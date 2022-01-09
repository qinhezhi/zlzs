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

        <a-form-item label="DIP首件确认表id" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['firstId']" placeholder="请输入DIP首件确认表id"></a-input>
        </a-form-item>
        <a-form-item label="检查内容" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['firstContent']" placeholder="请输入检查内容"></a-input>
        </a-form-item>
        <a-form-item label="内容类型(1：前3条, 2：插件位,3:插件后两条4:波峰状况5:夹具6:补焊7:其他8:新增项)" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['contentType']" placeholder="请输入内容类型(1：前3条, 2：插件位,3:插件后两条4:波峰状况5:夹具6:补焊7:其他8:新增项)"></a-input>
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
  
  export default {
    name: "FirstPieceDipLogModal",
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
          add: "/produce/firstPieceDipLog/add",
          edit: "/produce/firstPieceDipLog/edit",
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
          this.form.setFieldsValue(pick(this.model,'firstId','firstContent','contentType','query1','query2','query3','query4','query5'))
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
        this.form.setFieldsValue(pick(row,'firstId','firstContent','contentType','query1','query2','query3','query4','query5'))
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