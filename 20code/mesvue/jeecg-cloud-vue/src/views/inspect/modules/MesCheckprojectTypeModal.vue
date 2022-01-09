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

        <a-form-item label="检测阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkGrade']" placeholder="请输入检测阶别"></a-input>
        </a-form-item>
        <a-form-item label="项目类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['projectType']" placeholder="请输入项目类型"></a-input>
        </a-form-item>
        <a-form-item label="抽样方案" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sampleManner']" placeholder="请输入抽样方案"></a-input>
        </a-form-item>
        <a-form-item label="检测类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkType']" placeholder="请输入检测类型"></a-input>
        </a-form-item>
        <a-form-item label="AQL值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['aqlValue']" placeholder="请输入AQL值"></a-input>
        </a-form-item>
        <a-form-item label="缺陷等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['faultGrade']" placeholder="请输入缺陷等级"></a-input>
        </a-form-item>
        <a-form-item label="检查水平" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkLevel']" placeholder="请输入检查水平"></a-input>
        </a-form-item>
        <a-form-item label="水平等级" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['levelGrade']" placeholder="请输入水平等级"></a-input>
        </a-form-item>
        <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['defaultToken']" placeholder="请输入默认标志"></a-input>
        </a-form-item>
        <a-form-item label="全检标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wholeChecktoken']" placeholder="请输入全检标志"></a-input>
        </a-form-item>
        <a-form-item label="全检阈值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wholeCheckvalue']" placeholder="请输入全检阈值"></a-input>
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
    name: "MesCheckprojectTypeModal",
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
          add: "/inspect/mesMaterielChecktype/addMesCheckprojectType",
          edit: "/inspect/mesMaterielChecktype/editMesCheckprojectType",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','updateBy','updateTime','sysOrgCode','checkGrade','projectType','sampleManner','checkType','aqlValue','faultGrade','checkLevel','levelGrade','defaultToken','wholeChecktoken','wholeCheckvalue','mchecktypeId','query2','query3','query4','query5','query6'))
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
            formData['mchecktypeId'] = this.mainId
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','updateBy','updateTime','sysOrgCode','checkGrade','projectType','sampleManner','checkType','aqlValue','faultGrade','checkLevel','levelGrade','defaultToken','wholeChecktoken','wholeCheckvalue','mchecktypeId','query2','query3','query4','query5','query6'))
      },


    }
  }
</script>
