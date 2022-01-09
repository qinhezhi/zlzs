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

        <a-form-item label="预配ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['preassignId']" placeholder="请输入预配ID"></a-input>
        </a-form-item>
        <a-form-item label="波次单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['waveCode']" placeholder="请输入波次单号"></a-input>
        </a-form-item>
        <a-form-item label="出库单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['outwareCode']" placeholder="请输入出库单号"></a-input>
        </a-form-item>
        <a-form-item label="拣配单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['assignCode']" placeholder="请输入拣配单号"></a-input>
        </a-form-item>
        <a-form-item label="拣配行号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['assignRownum']" placeholder="请输入拣配行号"></a-input>
        </a-form-item>
        <a-form-item label="出库行号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['outwareRownum']" placeholder="请输入出库行号"></a-input>
        </a-form-item>
        <a-form-item label="产品编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productCode']" placeholder="请输入产品编号"></a-input>
        </a-form-item>
        <a-form-item label="产品名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productName']" placeholder="请输入产品名称"></a-input>
        </a-form-item>
        <a-form-item label="货主编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['shipperNum']" placeholder="请输入货主编号"></a-input>
        </a-form-item>
        <a-form-item label="批号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['batchNum']" placeholder="请输入批号"></a-input>
        </a-form-item>
        <a-form-item label="包装编码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['packageCode']" placeholder="请输入包装编码"></a-input>
        </a-form-item>
        <a-form-item label="包装单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['packageUnit']" placeholder="请输入包装单位"></a-input>
        </a-form-item>
        <a-form-item label="预配数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['preassignNum']" placeholder="请输入预配数量"></a-input>
        </a-form-item>
        <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unit']" placeholder="请输入单位"></a-input>
        </a-form-item>
        <a-form-item label="仓库编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareCode']" placeholder="请输入仓库编号"></a-input>
        </a-form-item>
        <a-form-item label="区域码" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['regionCode']" placeholder="请输入区域码"></a-input>
        </a-form-item>
        <a-form-item label="库位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareSite']" placeholder="请输入库位"></a-input>
        </a-form-item>
        <a-form-item label="拣货人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sortPerson']" placeholder="请输入拣货人"></a-input>
        </a-form-item>
        <a-form-item label="审核人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['verifyPerson']" placeholder="请输入审核人"></a-input>
        </a-form-item>
        <a-form-item label="拣货时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择拣货时间" v-decorator="['sortTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="审核时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择审核时间" v-decorator="['verifyTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="打包人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['parcelPerson']" placeholder="请输入打包人"></a-input>
        </a-form-item>
        <a-form-item label="发货人" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['sendPerson']" placeholder="请输入发货人"></a-input>
        </a-form-item>
        <a-form-item label="打包时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择打包时间" v-decorator="['parcelTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="发货时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择发货时间" v-decorator="['sendTime']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="打印次数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['printNum']" placeholder="请输入打印次数"></a-input>
        </a-form-item>
        <a-form-item label="越库类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['crossWaretype']" placeholder="请输入越库类型"></a-input>
        </a-form-item>
        <a-form-item label="快递单号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['deliveryCode']" placeholder="请输入快递单号"></a-input>
        </a-form-item>
        <a-form-item label="包裹总重量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['packageWeight']" placeholder="请输入包裹总重量"></a-input>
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
    name: "MesStorageAssignModal",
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
          add: "/storage/mesStorageAssign/add",
          edit: "/storage/mesStorageAssign/edit",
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
          this.form.setFieldsValue(pick(this.model,'preassignId','waveCode','outwareCode','assignCode','assignRownum','outwareRownum','productCode','productName','shipperNum','batchNum','packageCode','packageUnit','preassignNum','unit','wareCode','regionCode','wareSite','sortPerson','verifyPerson','sortTime','verifyTime','parcelPerson','sendPerson','parcelTime','sendTime','printNum','crossWaretype','deliveryCode','packageWeight'))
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
        this.form.setFieldsValue(pick(row,'preassignId','waveCode','outwareCode','assignCode','assignRownum','outwareRownum','productCode','productName','shipperNum','batchNum','packageCode','packageUnit','preassignNum','unit','wareCode','regionCode','wareSite','sortPerson','verifyPerson','sortTime','verifyTime','parcelPerson','sendPerson','parcelTime','sendTime','printNum','crossWaretype','deliveryCode','packageWeight'))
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