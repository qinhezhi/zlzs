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

        <a-form-item label="辅料SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillarySn', validatorRules.ancillarySn]" placeholder="请输入辅料SN"></a-input>
        </a-form-item>
        <a-form-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['state']" :trigger-change="true" dictCode="stir_state" placeholder="请选择状态"/>
        </a-form-item>
        <a-form-item label="放行标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['letoutToken']" :trigger-change="true" dictCode="yn" placeholder="请选择放行标志"/>
        </a-form-item>
        <a-form-item label="辅料类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryType']" placeholder="请输入辅料类型"></a-input>
        </a-form-item>
        <a-form-item label="辅料料号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryCode']" placeholder="请输入辅料料号"></a-input>
        </a-form-item>
        <a-form-item label="辅料名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryName']" placeholder="请输入辅料名称"></a-input>
        </a-form-item>
        <a-form-item label="辅料规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['ancillaryGague']" placeholder="请输入辅料规格"></a-input>
        </a-form-item>
        <a-form-item label="已回温次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['heatedNum']" placeholder="请输入已回温次数"></a-input>
        </a-form-item>
        <a-form-item label="回温次数上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['heatNumlimit']" placeholder="请输入回温次数上限"></a-input>
        </a-form-item>
        <a-form-item label="回温时间(分钟)" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['heatTime']" placeholder="请输入回温时间(分钟)"></a-input>
        </a-form-item>
        <a-form-item label="回温开始时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择回温开始时间" v-decorator="['heatBegintime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="预计结束时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择预计结束时间" v-decorator="['expectFinishtime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="最大回温时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maxHeatime']" placeholder="请输入最大回温时间"></a-input>
        </a-form-item>
        <a-form-item label="回温结束时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择回温结束时间" v-decorator="['endHeatime']" :trigger-change="true" :show-time="true" date-format="YYYY-MM-DD HH:mm:ss" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="操作员" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['operator']" placeholder="请输入操作员"></a-input>
        </a-form-item>
        <a-form-item label="放行说明" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['openExplain']" rows="4" placeholder="请输入放行说明"/>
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
  import JDictSelectTag from "@/components/dict/JDictSelectTag"
  
  export default {
    name: "MesAncillarytoolHeatModal",
    components: { 
      JDate,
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
          ancillarySn: {
            rules: [
              { validator: (rule, value, callback) => validateDuplicateValue('mes_ancillarytool_heat', 'ancillary_sn', value, this.model.id, callback)},
            ]
          },
        },
        url: {
          add: "/produce/mesAncillarytoolHeat/add",
          edit: "/produce/mesAncillarytoolHeat/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','ancillarySn','state','letoutToken','ancillaryType','ancillaryCode','ancillaryName','ancillaryGague','heatedNum','heatNumlimit','heatTime','heatBegintime','expectFinishtime','maxHeatime','endHeatime','operator','openExplain'))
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','ancillarySn','state','letoutToken','ancillaryType','ancillaryCode','ancillaryName','ancillaryGague','heatedNum','heatNumlimit','heatTime','heatBegintime','expectFinishtime','maxHeatime','endHeatime','operator','openExplain'))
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