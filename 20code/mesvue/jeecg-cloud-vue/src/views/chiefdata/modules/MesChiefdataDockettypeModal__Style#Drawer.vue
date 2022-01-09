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

        <a-form-item label="类型编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['typeCode']" placeholder="请输入类型编码"></a-input>
        </a-form-item>
        <a-form-item label="类型名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['typeName']" placeholder="请输入类型名称"></a-input>
        </a-form-item>
        <a-form-item label="单据前缀" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['docketPrefix']" placeholder="请输入单据前缀"></a-input>
        </a-form-item>
        <a-form-item label="出入库类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['corsswareType']" :trigger-change="true" dictCode="corssware_type" placeholder="请选择出入库类型"/>
        </a-form-item>
        <a-form-item label="ERP单别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['erpType']" placeholder="请输入ERP单别"></a-input>
        </a-form-item>
        <a-form-item label="是否送检" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['ifSnedcheck']" :trigger-change="true" dictCode="yn" placeholder="请选择是否送检"/>
        </a-form-item>
        <a-form-item label="交接标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['handoverToken']" :trigger-change="true" dictCode="yn" placeholder="请选择交接标志"/>
        </a-form-item>
        <a-form-item label="ERP同步标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['erpToken']" :trigger-change="true" dictCode="yn" placeholder="请选择ERP同步标志"/>
        </a-form-item>
        <a-form-item label="检测阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['checkGrade']" :trigger-change="true" dictCode="check_grade" placeholder="请选择检测阶别"/>
        </a-form-item>
        <a-form-item label="检验类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['checkType']" :trigger-change="true" dictCode="check_type" placeholder="请选择检验类型"/>
        </a-form-item>
        <a-form-item label="管控超收标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['controlOverget']" :trigger-change="true" dictCode="yn" placeholder="请选择管控超收标志"/>
        </a-form-item>
        <a-form-item label="管控超发标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['controlOversend']" :trigger-change="true" dictCode="yn" placeholder="请选择管控超发标志"/>
        </a-form-item>
        <a-form-item label="PDA显示标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['pdaShow']" :trigger-change="true" dictCode="yn" placeholder="请选择PDA显示标志"/>
        </a-form-item>
        <a-form-item label="交接方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['handoverManner']" :trigger-change="true" dictCode="handover_manner" placeholder="请选择交接方式"/>
        </a-form-item>
        <a-form-item label="生成规则" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['createRule']" placeholder="请输入生成规则"></a-input>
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
    name: "MesChiefdataDockettypeModal",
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
        },
        url: {
          add: "/chiefdata/mesChiefdataDockettype/add",
          edit: "/chiefdata/mesChiefdataDockettype/edit",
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
          this.form.setFieldsValue(pick(this.model,'typeCode','typeName','docketPrefix','corsswareType','erpType','ifSnedcheck','handoverToken','erpToken','checkGrade','checkType','controlOverget','controlOversend','pdaShow','handoverManner','createRule'))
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
        this.form.setFieldsValue(pick(row,'typeCode','typeName','docketPrefix','corsswareType','erpType','ifSnedcheck','handoverToken','erpToken','checkGrade','checkType','controlOverget','controlOversend','pdaShow','handoverManner','createRule'))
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