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

        <a-form-item label="单位编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unitCode']" placeholder="请输入单位编号"></a-input>
        </a-form-item>
        <a-form-item label="是否基本单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['ifBaseunit']" :trigger-change="true" dictCode="yn" placeholder="请选择是否基本单位"/>
        </a-form-item>
        <a-form-item label="单位名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unitName']" placeholder="请输入单位名称"></a-input>
        </a-form-item>
        <a-form-item label="基本数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['baseNum']" placeholder="请输入基本数量"></a-input>
        </a-form-item>
        <a-form-item label="父级单位编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fatherUnitcode']" placeholder="请输入父级单位编号"></a-input>
        </a-form-item>
        <a-form-item label="父级单位名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['fatherUnitname']" placeholder="请输入父级单位名称"></a-input>
        </a-form-item>
        <a-form-item label="换算数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['exchangeNum']" placeholder="请输入换算数量"></a-input>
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
    name: "MesChiefdataUnitgroupModal",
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
          add: "/chiefdata/mesChiefdataUnitgroup/add",
          edit: "/chiefdata/mesChiefdataUnitgroup/edit",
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
          this.form.setFieldsValue(pick(this.model,'unitCode','ifBaseunit','unitName','baseNum','fatherUnitcode','fatherUnitname','exchangeNum'))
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
        this.form.setFieldsValue(pick(row,'unitCode','ifBaseunit','unitName','baseNum','fatherUnitcode','fatherUnitname','exchangeNum'))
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