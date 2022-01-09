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

        <a-form-item label="工序图片" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-image-upload isMultiple v-decorator="['processPicture']"></j-image-upload>
        </a-form-item>
        <a-form-item label="工序代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['processCode', validatorRules.processCode]" placeholder="请输入工序代码"></a-input>
        </a-form-item>
        <a-form-item label="工序名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['processName', validatorRules.processName]" placeholder="请输入工序名称"></a-input>
        </a-form-item>
        <a-form-item label="生产阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['produceGrade', validatorRules.produceGrade]" :trigger-change="true" dictCode="produce_grade" placeholder="请选择生产阶别"/>
        </a-form-item>
        <a-form-item label="工序类别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['processSort', validatorRules.processSort]" :trigger-change="true" dictCode="process_sort" placeholder="请选择工序类别"/>
        </a-form-item>
        <a-form-item label="工序颜色" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['processColor']" placeholder="请输入工序颜色"></a-input>
        </a-form-item>
        <a-form-item label="重测次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkNum', validatorRules.checkNum]" placeholder="请输入重测次数"></a-input>
        </a-form-item>
        <a-form-item label="有效标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['validToken']" :trigger-change="true" dictCode="yn" placeholder="请选择有效标志"/>
        </a-form-item>
        <a-form-item label="工序描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['processContent']" rows="4" placeholder="请输入工序描述"/>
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
  import JImageUpload from '@/components/jeecg/JImageUpload'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesChiefdataProcessinfoModal",
    components: { 
      JImageUpload,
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
          processCode: {
            rules: [
              { required: true, message: '请输入工序代码!'},
            ]
          },
          processName: {
            rules: [
              { required: true, message: '请输入工序名称!'},
            ]
          },
          produceGrade: {
            rules: [
              { required: true, message: '请输入生产阶别!'},
            ]
          },
          processSort: {
            rules: [
              { required: true, message: '请输入工序类别!'},
            ]
          },
          checkNum: {
            rules: [
              { required: true, message: '请输入重测次数!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataProcessinfo/add",
          edit: "/chiefdata/mesChiefdataProcessinfo/edit",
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
          this.form.setFieldsValue(pick(this.model,'processPicture','processCode','processName','produceGrade','processSort','processColor','checkNum','validToken','processContent'))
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
        this.form.setFieldsValue(pick(row,'processPicture','processCode','processName','produceGrade','processSort','processColor','checkNum','validToken','processContent'))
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