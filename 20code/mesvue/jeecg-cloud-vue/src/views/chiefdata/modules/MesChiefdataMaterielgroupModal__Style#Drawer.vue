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

        <a-form-item label="物料组编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['groupCode', validatorRules.groupCode]" placeholder="请输入物料组编码"></a-input>
        </a-form-item>
        <a-form-item label="物料组名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['groupName', validatorRules.groupName]" placeholder="请输入物料组名称"></a-input>
        </a-form-item>
        <a-form-item label="物料组类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['groupType', validatorRules.groupType]" :trigger-change="true" dictCode="group_type" placeholder="请选择物料组类型"/>
        </a-form-item>
        <a-form-item label="物料打印模版" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielPrintmodel']" placeholder="请输入物料打印模版"></a-input>
        </a-form-item>
        <a-form-item label="物料条码规则" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['materielBarcode']" placeholder="请输入物料条码规则"></a-input>
        </a-form-item>
        <a-form-item label="最小安全库存" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['minStock']" placeholder="请输入最小安全库存"></a-input>
        </a-form-item>
        <a-form-item label="最大安全库存" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['maxStock']" placeholder="请输入最大安全库存"></a-input>
        </a-form-item>
        <a-form-item label="保质期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['shelfLife']" placeholder="请输入保质期"></a-input>
        </a-form-item>
        <a-form-item label="到期提醒时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['duedateRemind']" placeholder="请输入到期提醒时间"></a-input>
        </a-form-item>
        <a-form-item label="MSD管控标志" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="radio" v-decorator="['msdControl']" :trigger-change="true" dictCode="yn" placeholder="请选择MSD管控标志"/>
        </a-form-item>
        <a-form-item label="MSD规则" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['msdRule']" placeholder="请输入MSD规则"></a-input>
        </a-form-item>
        <a-form-item label="库存复检周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['stockCheckcycle']" placeholder="请输入库存复检周期"></a-input>
        </a-form-item>
        <a-form-item label="复检提醒天数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['checkRemindays']" placeholder="请输入复检提醒天数"></a-input>
        </a-form-item>
        <a-form-item label="呆滞周期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['tranceCycle']" placeholder="请输入呆滞周期"></a-input>
        </a-form-item>
        <a-form-item label="体积" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['bulk']" placeholder="请输入体积"></a-input>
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
    name: "MesChiefdataMaterielgroupModal",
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
          groupCode: {
            rules: [
              { required: true, message: '请输入物料组编码!'},
            ]
          },
          groupName: {
            rules: [
              { required: true, message: '请输入物料组名称!'},
            ]
          },
          groupType: {
            rules: [
              { required: true, message: '请输入物料组类型!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataMaterielgroup/add",
          edit: "/chiefdata/mesChiefdataMaterielgroup/edit",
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
          this.form.setFieldsValue(pick(this.model,'groupCode','groupName','groupType','materielPrintmodel','materielBarcode','minStock','maxStock','shelfLife','duedateRemind','msdControl','msdRule','stockCheckcycle','checkRemindays','tranceCycle','bulk'))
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
        this.form.setFieldsValue(pick(row,'groupCode','groupName','groupType','materielPrintmodel','materielBarcode','minStock','maxStock','shelfLife','duedateRemind','msdControl','msdRule','stockCheckcycle','checkRemindays','tranceCycle','bulk'))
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