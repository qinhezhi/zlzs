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
        <a-form-item label="项目类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['projectType', validatorRules.projectType]" :trigger-change="true" dictCode="project_type" placeholder="请选择项目类型"/>
        </a-form-item>
        <a-form-item label="抽样方案" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sampleManner', validatorRules.sampleManner]" placeholder="请输入抽样方案"></a-input>
        </a-form-item>
        <a-form-item label="检测类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkType', validatorRules.checkType]" placeholder="请输入检测类型"></a-input>
        </a-form-item>
        <a-form-item label="AQL值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['aqlValue', validatorRules.aqlValue]" placeholder="请输入AQL值"></a-input>
        </a-form-item>
        <a-form-item label="缺陷等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['faultGrade', validatorRules.faultGrade]" :trigger-change="true" dictCode="fault_grade" placeholder="请选择缺陷等级"/>
        </a-form-item>
        <a-form-item label="检查水平" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkLevel', validatorRules.checkLevel]" placeholder="请输入检查水平"></a-input>
        </a-form-item>
        <a-form-item label="水平等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['levelGrade', validatorRules.levelGrade]" :trigger-change="true" dictCode="level_grade" placeholder="请选择水平等级"/>
        </a-form-item>
        <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['defaultToken']" :trigger-change="true" dictCode="yn" placeholder="请选择默认标志"/>
        </a-form-item>
        <a-form-item label="全检标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['wholeChecktoken']" :trigger-change="true" dictCode="yn" placeholder="请选择全检标志"/>
        </a-form-item>
        <a-form-item label="全检阈值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wholeCheckvalue']" placeholder="请输入全检阈值"></a-input>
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
    name: "MesChiefdataCheckprojecttypeModal",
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
          projectType: {
            rules: [
              { required: true, message: '请输入项目类型!'},
            ]
          },
          sampleManner: {
            rules: [
              { required: true, message: '请输入抽样方案!'},
            ]
          },
          checkType: {
            rules: [
              { required: true, message: '请输入检测类型!'},
            ]
          },
          aqlValue: {
            rules: [
              { required: true, message: '请输入AQL值!'},
            ]
          },
          faultGrade: {
            rules: [
              { required: true, message: '请输入缺陷等级!'},
            ]
          },
          checkLevel: {
            rules: [
              { required: true, message: '请输入检查水平!'},
            ]
          },
          levelGrade: {
            rules: [
              { required: true, message: '请输入水平等级!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataCheckprojecttype/add",
          edit: "/chiefdata/mesChiefdataCheckprojecttype/edit",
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
          this.form.setFieldsValue(pick(this.model,'checkGrade','projectType','sampleManner','checkType','aqlValue','faultGrade','checkLevel','levelGrade','defaultToken','wholeChecktoken','wholeCheckvalue'))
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
        this.form.setFieldsValue(pick(row,'checkGrade','projectType','sampleManner','checkType','aqlValue','faultGrade','checkLevel','levelGrade','defaultToken','wholeChecktoken','wholeCheckvalue'))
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