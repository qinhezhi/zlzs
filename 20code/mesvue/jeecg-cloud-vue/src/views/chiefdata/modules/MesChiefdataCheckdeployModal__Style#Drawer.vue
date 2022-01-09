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
        <a-form-item label="检验类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['examineType', validatorRules.examineType]" placeholder="请输入检验类型"></a-input>
        </a-form-item>
        <a-form-item label="不良品处理" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['badgoodDeal']" :trigger-change="true" dictCode="badgood_deal" placeholder="请选择不良品处理"/>
        </a-form-item>
        <a-form-item label="生成方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['createManner']" :trigger-change="true" dictCode="create_manner" placeholder="请选择生成方式"/>
        </a-form-item>
        <a-form-item label="批次划分方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['batchDivide']" placeholder="请输入批次划分方式"></a-input>
        </a-form-item>
        <a-form-item label="对应值(pcs/h)" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['relativeValue']" placeholder="请输入对应值(pcs/h)"></a-input>
        </a-form-item>
        <a-form-item label="判定方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['judgeManner']" :trigger-change="true" dictCode="judge_manner" placeholder="请选择判定方式"/>
        </a-form-item>
        <a-form-item label="默认标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['defaultToken']" :trigger-change="true" dictCode="yn" placeholder="请选择默认标志"/>
        </a-form-item>
        <a-form-item label="自动审核" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['autoCheck']" :trigger-change="true" dictCode="yn" placeholder="请选择自动审核"/>
        </a-form-item>
        <a-form-item label="加严放宽标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['strictWidetoken']" :trigger-change="true" dictCode="yn" placeholder="请选择加严放宽标志"/>
        </a-form-item>
        <a-form-item label="加严—>正常" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['strictNormal']" placeholder="请输入加严—>正常"></a-input>
        </a-form-item>
        <a-form-item label="正常—>放宽" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['normalWide']" placeholder="请输入正常—>放宽"></a-input>
        </a-form-item>
        <a-form-item label="放宽—>正常" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wideNormal']" placeholder="请输入放宽—>正常"></a-input>
        </a-form-item>
        <a-form-item label="加严不合格批次" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['failedBatch']" placeholder="请输入加严不合格批次"></a-input>
        </a-form-item>
        <a-form-item label="加严计算批次" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['figureBatch']" placeholder="请输入加严计算批次"></a-input>
        </a-form-item>
        <a-form-item label="单号生成规则" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['codeCreaterule']" placeholder="请输入单号生成规则"></a-input>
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
    name: "MesChiefdataCheckdeployModal",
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
          examineType: {
            rules: [
              { required: true, message: '请输入检验类型!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataCheckdeploy/add",
          edit: "/chiefdata/mesChiefdataCheckdeploy/edit",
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
          this.form.setFieldsValue(pick(this.model,'checkGrade','examineType','badgoodDeal','createManner','batchDivide','relativeValue','judgeManner','defaultToken','autoCheck','strictWidetoken','strictNormal','normalWide','wideNormal','failedBatch','figureBatch','codeCreaterule'))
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
        this.form.setFieldsValue(pick(row,'checkGrade','examineType','badgoodDeal','createManner','batchDivide','relativeValue','judgeManner','defaultToken','autoCheck','strictWidetoken','strictNormal','normalWide','wideNormal','failedBatch','figureBatch','codeCreaterule'))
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