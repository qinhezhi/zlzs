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

        <a-form-item label="制令单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['commandCode']" placeholder="请输入制令单号"></a-input>
        </a-form-item>
        <a-form-item label="机种" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineSort']" placeholder="请输入机种"></a-input>
        </a-form-item>
        <a-form-item label="机种名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineName']" placeholder="请输入机种名称"></a-input>
        </a-form-item>
        <a-form-item label="机种规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['machineGague']" placeholder="请输入机种规格"></a-input>
        </a-form-item>
        <a-form-item label="计划数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['planNum']" placeholder="请输入计划数量"></a-input>
        </a-form-item>
        <a-form-item label="累积备料数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rackupSparenum']" placeholder="请输入累积备料数"></a-input>
        </a-form-item>
        <a-form-item label="物料间隔(H)" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielSpan']" placeholder="请输入物料间隔(H)"></a-input>
        </a-form-item>
        <a-form-item label="当前备料时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择当前备料时间" v-decorator="['currentSparetime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="标准工时(S)" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['standardTime']" placeholder="请输入标准工时(S)"></a-input>
        </a-form-item>
        <a-form-item label="当前备料数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['currentSparenum']" placeholder="请输入当前备料数"></a-input>
        </a-form-item>
        <a-form-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['state']" placeholder="请输入状态"></a-input>
        </a-form-item>
        <a-form-item label="生产面别" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['produceFace']" placeholder="请输入生产面别"></a-input>
        </a-form-item>
        <a-form-item label="下次备料数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['nextSparenum']" placeholder="请输入下次备料数"></a-input>
        </a-form-item>
        <a-form-item label="下次备料时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择下次备料时间" v-decorator="['nextSparetime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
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
  import JDate from '@/components/jeecg/JDate'  
  
  export default {
    name: "MesChiefdataSparematerialModal",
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
          add: "/chiefdata/mesChiefdataSparematerial/add",
          edit: "/chiefdata/mesChiefdataSparematerial/edit",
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
          this.form.setFieldsValue(pick(this.model,'commandCode','machineSort','machineName','machineGague','planNum','rackupSparenum','materielSpan','currentSparetime','standardTime','currentSparenum','state','produceFace','nextSparenum','nextSparetime','notes'))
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
        this.form.setFieldsValue(pick(row,'commandCode','machineSort','machineName','machineGague','planNum','rackupSparenum','materielSpan','currentSparetime','standardTime','currentSparenum','state','produceFace','nextSparenum','nextSparetime','notes'))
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