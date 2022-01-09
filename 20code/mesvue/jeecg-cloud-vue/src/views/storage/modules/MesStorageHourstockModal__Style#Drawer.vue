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

        <a-form-item label="产品编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productCode']" placeholder="请输入产品编号"></a-input>
        </a-form-item>
        <a-form-item label="产品名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['productNum']" placeholder="请输入产品名称"></a-input>
        </a-form-item>
        <a-form-item label="货主编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['shipperCode']" placeholder="请输入货主编号"></a-input>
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
        <a-form-item label="单位" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['unit']" placeholder="请输入单位"></a-input>
        </a-form-item>
        <a-form-item label="区域号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['regionNum']" placeholder="请输入区域号"></a-input>
        </a-form-item>
        <a-form-item label="库位号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['waresiteCode']" placeholder="请输入库位号"></a-input>
        </a-form-item>
        <a-form-item label="仓库编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['wareCode']" placeholder="请输入仓库编号"></a-input>
        </a-form-item>
        <a-form-item label="库存数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['storageNum']" placeholder="请输入库存数量"></a-input>
        </a-form-item>
        <a-form-item label="预配数量" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['preassignNum']" placeholder="请输入预配数量"></a-input>
        </a-form-item>
        <a-form-item label="拣配数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['assignNum']" placeholder="请输入拣配数"></a-input>
        </a-form-item>
        <a-form-item label="日期时间" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择日期时间" v-decorator="['dateTime']" :trigger-change="true" style="width: 100%"/>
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
    name: "MesStorageHourstockModal",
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
          add: "/storage/mesStorageHourstock/add",
          edit: "/storage/mesStorageHourstock/edit",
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
          this.form.setFieldsValue(pick(this.model,'productCode','productNum','shipperCode','batchNum','packageCode','packageUnit','unit','regionNum','waresiteCode','wareCode','storageNum','preassignNum','assignNum','dateTime'))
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
        this.form.setFieldsValue(pick(row,'productCode','productNum','shipperCode','batchNum','packageCode','packageUnit','unit','regionNum','waresiteCode','wareCode','storageNum','preassignNum','assignNum','dateTime'))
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