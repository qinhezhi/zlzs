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

        <a-form-item label="工单" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['workBill']" placeholder="请输入工单"></a-input>
        </a-form-item>
        <a-form-item label="机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineCode']" placeholder="请输入机种料号"></a-input>
        </a-form-item>
        <a-form-item label="机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineName']" placeholder="请输入机种名称"></a-input>
        </a-form-item>
        <a-form-item label="规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['gague']" placeholder="请输入规格"></a-input>
        </a-form-item>
        <a-form-item label="生产阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['produceGrade']" placeholder="请输入生产阶别"></a-input>
        </a-form-item>
        <a-form-item label="首件检测数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['firstInspectnum']" placeholder="请输入首件检测数量"></a-input>
        </a-form-item>
        <a-form-item label="判定结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['judgeResult']" placeholder="请输入判定结果"></a-input>
        </a-form-item>
        <a-form-item label="实际检测数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['realInspectnum']" placeholder="请输入实际检测数量"></a-input>
        </a-form-item>
        <a-form-item label="产品SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productSn']" placeholder="请输入产品SN"></a-input>
        </a-form-item>
        <a-form-item label="检测产品SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['inspectPsn']" rows="4" placeholder="请输入检测产品SN"/>
        </a-form-item>
        <a-form-item label="检测内容" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['inspectContent']" rows="4" placeholder="请输入检测内容"/>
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
    name: "MesFirstInspectModal",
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
          add: "/inspect/mesFirstInspect/add",
          edit: "/inspect/mesFirstInspect/edit",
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
          this.form.setFieldsValue(pick(this.model,'workBill','machineCode','machineName','gague','produceGrade','firstInspectnum','judgeResult','realInspectnum','productSn','inspectPsn','inspectContent'))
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
        this.form.setFieldsValue(pick(row,'workBill','machineCode','machineName','gague','produceGrade','firstInspectnum','judgeResult','realInspectnum','productSn','inspectPsn','inspectContent'))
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