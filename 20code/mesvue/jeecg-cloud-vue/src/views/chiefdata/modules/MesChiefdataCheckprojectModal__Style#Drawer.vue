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

        <a-form-item label="检测阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['checkGrade', validatorRules.checkGrade]" :trigger-change="true" dictCode="check_grade" placeholder="请选择检测阶别"/>
        </a-form-item>
        <a-form-item label="项目代码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['projectCode', validatorRules.projectCode]" placeholder="请输入项目代码"></a-input>
        </a-form-item>
        <a-form-item label="项目名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['projectName', validatorRules.projectName]" placeholder="请输入项目名称"></a-input>
        </a-form-item>
        <a-form-item label="项目类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['projectType', validatorRules.projectType]" :trigger-change="true" dictCode="project_type" placeholder="请选择项目类型"/>
        </a-form-item>
        <a-form-item label="管控方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['controlManner', validatorRules.controlManner]" :trigger-change="true" dictCode="control_manner" placeholder="请选择管控方式"/>
        </a-form-item>
        <a-form-item label="上限值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['upLimit']" placeholder="请输入上限值"></a-input>
        </a-form-item>
        <a-form-item label="下限值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['downLimit']" placeholder="请输入下限值"></a-input>
        </a-form-item>
        <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unit']" placeholder="请输入单位"></a-input>
        </a-form-item>
        <a-form-item label="检测方法" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkWay']" placeholder="请输入检测方法"></a-input>
        </a-form-item>
        <a-form-item label="检测顺序" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkSequence']" placeholder="请输入检测顺序"></a-input>
        </a-form-item>
        <a-form-item label="默认方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['defaultManner']" :trigger-change="true" dictCode="yn" placeholder="请选择默认方式"/>
        </a-form-item>
        <a-form-item label="检测内容" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['checkContent']" rows="4" placeholder="请输入检测内容"/>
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesChiefdataCheckprojectModal",
    components: { 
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
          checkGrade: {
            rules: [
              { required: true, message: '请输入检测阶别!'},
            ]
          },
          projectCode: {
            rules: [
              { required: true, message: '请输入项目代码!'},
            ]
          },
          projectName: {
            rules: [
              { required: true, message: '请输入项目名称!'},
            ]
          },
          projectType: {
            rules: [
              { required: true, message: '请输入项目类型!'},
            ]
          },
          controlManner: {
            rules: [
              { required: true, message: '请输入管控方式!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataCheckproject/add",
          edit: "/chiefdata/mesChiefdataCheckproject/edit",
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
          this.form.setFieldsValue(pick(this.model,'checkGrade','projectCode','projectName','projectType','controlManner','upLimit','downLimit','unit','checkWay','checkSequence','defaultManner','checkContent'))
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
        this.form.setFieldsValue(pick(row,'checkGrade','projectCode','projectName','projectType','controlManner','upLimit','downLimit','unit','checkWay','checkSequence','defaultManner','checkContent'))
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