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

        <a-form-item label="客户名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['customerName']" placeholder="请输入客户名称"></a-input>
        </a-form-item>
        <a-form-item label="订单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderNum']" placeholder="请输入订单号"></a-input>
        </a-form-item>
        <a-form-item label="产品型号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productNum']" placeholder="请输入产品型号"></a-input>
        </a-form-item>
        <a-form-item label="订单数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderCount']" placeholder="请输入订单数量"></a-input>
        </a-form-item>
        <a-form-item label="生产阶别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productLevel']" placeholder="请输入生产阶别"></a-input>
        </a-form-item>
        <a-form-item label="本批数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['thisCount']" placeholder="请输入本批数量"></a-input>
        </a-form-item>
        <a-form-item label="抽验数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['samplingCount']" placeholder="请输入抽验数量"></a-input>
        </a-form-item>
        <a-form-item label="检验日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择检验日期" v-decorator="['inspectDay']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="检验依据" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectBasis']" placeholder="请输入检验依据"></a-input>
        </a-form-item>
        <a-form-item label="抽样方案" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['samplingPlan']" placeholder="请输入抽样方案"></a-input>
        </a-form-item>
        <a-form-item label="外观检验" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectExterior']" placeholder="请输入外观检验"></a-input>
        </a-form-item>
        <a-form-item label="功能测试" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectFunction']" placeholder="请输入功能测试"></a-input>
        </a-form-item>
        <a-form-item label="尺寸规格与包装" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectSpec']" placeholder="请输入尺寸规格与包装"></a-input>
        </a-form-item>
        <a-form-item label="备注说明" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badDesc']" placeholder="请输入备注说明"></a-input>
        </a-form-item>
        <a-form-item label="不良品数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badNum']" placeholder="请输入不良品数量"></a-input>
        </a-form-item>
        <a-form-item label="不良率" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['badRate']" placeholder="请输入不良率"></a-input>
        </a-form-item>
        <a-form-item label="检验结论" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectVerdict']" placeholder="请输入检验结论"></a-input>
        </a-form-item>
        <a-form-item label="检验员" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectMan']" placeholder="请输入检验员"></a-input>
        </a-form-item>
        <a-form-item label="审核" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['inspectExamine']" placeholder="请输入审核"></a-input>
        </a-form-item>
        <a-form-item label="确认受理人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['acceptMan']" placeholder="请输入确认受理人"></a-input>
        </a-form-item>
        <a-form-item label="确认受理时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择确认受理时间" v-decorator="['acceptTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="原因分析及处理措施" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['causeAnalysis']" placeholder="请输入原因分析及处理措施"></a-input>
        </a-form-item>
        <a-form-item label="效果确认及描述" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['effectDesc']" placeholder="请输入效果确认及描述"></a-input>
        </a-form-item>
        <a-form-item label="确认人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['confirmedBy']" placeholder="请输入确认人"></a-input>
        </a-form-item>
        <a-form-item label="确认时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择确认时间" v-decorator="['confirmedTime']" :trigger-change="true" style="width: 100%"/>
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
  import JDate from '@/components/jeecg/JDate'  
  
  export default {
    name: "MesInspectionOutModal",
    components: { 
      JDate,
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
          add: "/inspect/mesInspectionOut/add",
          edit: "/inspect/mesInspectionOut/edit",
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
          this.form.setFieldsValue(pick(this.model,'customerName','orderNum','productNum','orderCount','productLevel','thisCount','samplingCount','inspectDay','inspectBasis','samplingPlan','inspectExterior','inspectFunction','inspectSpec','badDesc','badNum','badRate','inspectVerdict','inspectMan','inspectExamine','acceptMan','acceptTime','causeAnalysis','effectDesc','confirmedBy','confirmedTime'))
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
        this.form.setFieldsValue(pick(row,'customerName','orderNum','productNum','orderCount','productLevel','thisCount','samplingCount','inspectDay','inspectBasis','samplingPlan','inspectExterior','inspectFunction','inspectSpec','badDesc','badNum','badRate','inspectVerdict','inspectMan','inspectExamine','acceptMan','acceptTime','causeAnalysis','effectDesc','confirmedBy','confirmedTime'))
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