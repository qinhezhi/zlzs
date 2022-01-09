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

        <a-form-item label="软体编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['softCode', validatorRules.softCode]" placeholder="请输入软体编号"></a-input>
        </a-form-item>
        <a-form-item label="软体名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['softName', validatorRules.softName]" placeholder="请输入软体名称"></a-input>
        </a-form-item>
        <a-form-item label="生产阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['produceGrade', validatorRules.produceGrade]" :trigger-change="true" dictCode="produce_grade" placeholder="请选择生产阶别"/>
        </a-form-item>
        <a-form-item label="加工面别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['processFace', validatorRules.processFace]" :trigger-change="true" dictCode="process_face" placeholder="请选择加工面别"/>
        </a-form-item>
        <a-form-item label="工序名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['processName', validatorRules.processName]" placeholder="请输入工序名称"></a-input>
        </a-form-item>
        <a-form-item label="机种料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineCode', validatorRules.machineCode]" placeholder="请输入机种料号"></a-input>
        </a-form-item>
        <a-form-item label="机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineName']" placeholder="请输入机种名称"></a-input>
        </a-form-item>
        <a-form-item label="机种规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineGague']" placeholder="请输入机种规格"></a-input>
        </a-form-item>
        <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['defaultToken']" :trigger-change="true" dictCode="yn" placeholder="请选择默认标志"/>
        </a-form-item>
        <a-form-item label="版本" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['edition', validatorRules.edition]" placeholder="请输入版本"></a-input>
        </a-form-item>
        <a-form-item label="软体文件" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-upload v-decorator="['softFile']" :trigger-change="true"></j-upload>
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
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
  import JUpload from '@/components/jeecg/JUpload'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesChiefdataSofttoyModal",
    components: { 
      JUpload,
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
          softCode: {
            rules: [
              { required: true, message: '请输入软体编号!'},
            ]
          },
          softName: {
            rules: [
              { required: true, message: '请输入软体名称!'},
            ]
          },
          produceGrade: {
            rules: [
              { required: true, message: '请输入生产阶别!'},
            ]
          },
          processFace: {
            rules: [
              { required: true, message: '请输入加工面别!'},
            ]
          },
          processName: {
            rules: [
              { required: true, message: '请输入工序名称!'},
            ]
          },
          machineCode: {
            rules: [
              { required: true, message: '请输入机种料号!'},
            ]
          },
          edition: {
            rules: [
              { required: true, message: '请输入版本!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataSofttoy/add",
          edit: "/chiefdata/mesChiefdataSofttoy/edit",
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
          this.form.setFieldsValue(pick(this.model,'softCode','softName','produceGrade','processFace','processName','machineCode','machineName','machineGague','defaultToken','edition','softFile','notes'))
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
        this.form.setFieldsValue(pick(row,'softCode','softName','produceGrade','processFace','processName','machineCode','machineName','machineGague','defaultToken','edition','softFile','notes'))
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