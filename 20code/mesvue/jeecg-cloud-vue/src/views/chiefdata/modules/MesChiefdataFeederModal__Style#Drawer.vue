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

        <a-form-item label="新增方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['gainManner']" :trigger-change="true" dictCode="gain_manner" placeholder="请选择新增方式"/>
        </a-form-item>
        <a-form-item label="FEEDER SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['feederSn', validatorRules.feederSn]" placeholder="请输入FEEDER SN"></a-input>
        </a-form-item>
        <a-form-item label="批次数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['batchNum', validatorRules.batchNum]" placeholder="请输入批次数量"></a-input>
        </a-form-item>
        <a-form-item label="FEEDER规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['feederGague', validatorRules.feederGague]" placeholder="请输入FEEDER规格"></a-input>
        </a-form-item>
        <a-form-item label="FEEDER类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['feederType', validatorRules.feederType]" :trigger-change="true" dictCode="feeder_type" placeholder="请选择FEEDER类型"/>
        </a-form-item>
        <a-form-item label="FEEDER ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['feederId']" placeholder="请输入FEEDER ID"></a-input>
        </a-form-item>
        <a-form-item label="左(单)通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['leftSnpassage']" placeholder="请输入左(单)通道SN"></a-input>
        </a-form-item>
        <a-form-item label="右通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rightSnpassage']" placeholder="请输入右通道SN"></a-input>
        </a-form-item>
        <a-form-item label="中通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['middleSnpassage']" placeholder="请输入中通道SN"></a-input>
        </a-form-item>
        <a-form-item label="使用点数上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['pointnumLimit', validatorRules.pointnumLimit]" placeholder="请输入使用点数上限"></a-input>
        </a-form-item>
        <a-form-item label="保养点数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maintainPointnum', validatorRules.maintainPointnum]" placeholder="请输入保养点数"></a-input>
        </a-form-item>
        <a-form-item label="提醒点数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['remindPointnum', validatorRules.remindPointnum]" placeholder="请输入提醒点数"></a-input>
        </a-form-item>
        <a-form-item label="使用周期上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['cycleLimit', validatorRules.cycleLimit]" placeholder="请输入使用周期上限"></a-input>
        </a-form-item>
        <a-form-item label="保养周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maintainCycle', validatorRules.maintainCycle]" placeholder="请输入保养周期"></a-input>
        </a-form-item>
        <a-form-item label="提醒天数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['remindDays', validatorRules.remindDays]" placeholder="请输入提醒天数"></a-input>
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
    name: "MesChiefdataFeederModal",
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
          feederSn: {
            rules: [
              { required: true, message: '请输入FEEDER SN!'},
            ]
          },
          batchNum: {
            rules: [
              { required: true, message: '请输入批次数量!'},
            ]
          },
          feederGague: {
            rules: [
              { required: true, message: '请输入FEEDER规格!'},
            ]
          },
          feederType: {
            rules: [
              { required: true, message: '请输入FEEDER类型!'},
            ]
          },
          pointnumLimit: {
            rules: [
              { required: true, message: '请输入使用点数上限!'},
            ]
          },
          maintainPointnum: {
            rules: [
              { required: true, message: '请输入保养点数!'},
            ]
          },
          remindPointnum: {
            rules: [
              { required: true, message: '请输入提醒点数!'},
            ]
          },
          cycleLimit: {
            rules: [
              { required: true, message: '请输入使用周期上限!'},
            ]
          },
          maintainCycle: {
            rules: [
              { required: true, message: '请输入保养周期!'},
            ]
          },
          remindDays: {
            rules: [
              { required: true, message: '请输入提醒天数!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataFeeder/add",
          edit: "/chiefdata/mesChiefdataFeeder/edit",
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
          this.form.setFieldsValue(pick(this.model,'gainManner','feederSn','batchNum','feederGague','feederType','feederId','leftSnpassage','rightSnpassage','middleSnpassage','pointnumLimit','maintainPointnum','remindPointnum','cycleLimit','maintainCycle','remindDays'))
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
        this.form.setFieldsValue(pick(row,'gainManner','feederSn','batchNum','feederGague','feederType','feederId','leftSnpassage','rightSnpassage','middleSnpassage','pointnumLimit','maintainPointnum','remindPointnum','cycleLimit','maintainCycle','remindDays'))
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