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

        <a-form-item label="主表关联编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['iqcId']" placeholder="请输入主表关联编号"></a-input>
        </a-form-item>
        <a-form-item label="物料编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materialId']" placeholder="请输入物料编号"></a-input>
        </a-form-item>
        <a-form-item label="物料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materialName']" placeholder="请输入物料名称"></a-input>
        </a-form-item>
        <a-form-item label="来料数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inNum']" placeholder="请输入来料数量"></a-input>
        </a-form-item>
        <a-form-item label="抽样数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['samplesNum']" placeholder="请输入抽样数量"></a-input>
        </a-form-item>
        <a-form-item label="原值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['origValue']" placeholder="请输入原值"></a-input>
        </a-form-item>
        <a-form-item label="测试值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['testValue']" placeholder="请输入测试值"></a-input>
        </a-form-item>
        <a-form-item label="来料批次" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inBatch']" placeholder="请输入来料批次"></a-input>
        </a-form-item>
        <a-form-item label="供应商名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['supName']" placeholder="请输入供应商名称"></a-input>
        </a-form-item>
        <a-form-item label="允收数-致命" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['accepNum1']" placeholder="请输入允收数-致命"></a-input>
        </a-form-item>
        <a-form-item label="允收数-严重" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['accepNum2']" placeholder="请输入允收数-严重"></a-input>
        </a-form-item>
        <a-form-item label="允收数-轻微" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['accepNum3']" placeholder="请输入允收数-轻微"></a-input>
        </a-form-item>
        <a-form-item label="拒收数-致命" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectionNum1']" placeholder="请输入拒收数-致命"></a-input>
        </a-form-item>
        <a-form-item label="拒收数-严重" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectionNum2']" placeholder="请输入拒收数-严重"></a-input>
        </a-form-item>
        <a-form-item label="拒收数-轻微" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rejectionNum3']" placeholder="请输入拒收数-轻微"></a-input>
        </a-form-item>
        <a-form-item label="是否有HSF标示" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['hsrfLabeling']" placeholder="请输入是否有HSF标示"></a-input>
        </a-form-item>
        <a-form-item label="合格状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['isQualified']" placeholder="请输入合格状态"></a-input>
        </a-form-item>
        <a-form-item label="最终处理结果" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['finalResults']" placeholder="请输入最终处理结果"></a-input>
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
    name: "MesIqcMaterialModal",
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
          add: "/iqc/mesIqcMaterial/add",
          edit: "/iqc/mesIqcMaterial/edit",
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
          this.form.setFieldsValue(pick(this.model,'iqcId','materialId','materialName','inNum','samplesNum','origValue','testValue','inBatch','supName','accepNum1','accepNum2','accepNum3','rejectionNum1','rejectionNum2','rejectionNum3','hsrfLabeling','isQualified','finalResults'))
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
        this.form.setFieldsValue(pick(row,'iqcId','materialId','materialName','inNum','samplesNum','origValue','testValue','inBatch','supName','accepNum1','accepNum2','accepNum3','rejectionNum1','rejectionNum2','rejectionNum3','hsrfLabeling','isQualified','finalResults'))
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