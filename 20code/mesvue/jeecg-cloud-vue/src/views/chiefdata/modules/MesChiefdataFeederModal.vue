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

        <a-form-item label="新增方式" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['gainManner']" :trigger-change="true" dictCode="gain_manner" placeholder="请选择新增方式"/>
        </a-form-item>
        <a-form-item label="FEEDER名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['feederId', validatorRules.feederId]" placeholder="请输入FEEDER名称"></a-input>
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
        <a-form-item label="左(单)通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['leftSnpassage', validatorRules.leftSnpassage]" placeholder="请输入左(单)通道SN"></a-input>
        </a-form-item>
        <a-form-item label="右通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['rightSnpassage', validatorRules.rightSnpassage]" placeholder="请输入右通道SN"></a-input>
        </a-form-item>
        <a-form-item label="中通道SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['middleSnpassage', validatorRules.middleSnpassage]" placeholder="请输入中通道SN"></a-input>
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
        <a-form-item label="使用点数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query1', validatorRules.remindDays]" placeholder="请输入使用点数"></a-input>
        </a-form-item>
        <a-form-item label="最近保养日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['query2', validatorRules.remindDays]" placeholder="请输入最近保养日期yyyy-MM-dd"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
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
          feederId: {
            rules: [
              { required: true, message: '请输入FEEDER名称!'},
            ]
          },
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
          leftSnpassage: {
            rules: [
              { required: true, message: '请输入左(单)通道SN!'},
            ]
          },
          rightSnpassage: {
            rules: [
              { required: true, message: '请输入右通道SN!'},
            ]
          },
          middleSnpassage: {
            rules: [
              { required: true, message: '请输入中通道SN!'},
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
          this.form.setFieldsValue(pick(this.model,'gainManner','feederSn','batchNum','feederGague','feederType','feederId','leftSnpassage','rightSnpassage','middleSnpassage','pointnumLimit','maintainPointnum','remindPointnum','cycleLimit','maintainCycle','remindDays','query1','query2'))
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
        this.form.setFieldsValue(pick(row,'gainManner','feederSn','batchNum','feederGague','feederType','feederId','leftSnpassage','rightSnpassage','middleSnpassage','pointnumLimit','maintainPointnum','remindPointnum','cycleLimit','maintainCycle','remindDays','query1','query2'))
      },


    }
  }
</script>