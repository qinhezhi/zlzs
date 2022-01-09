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

        <a-form-item label="刮刀SN" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['scraperSn', validatorRules.scraperSn]" placeholder="请输入刮刀SN"></a-input>
        </a-form-item>
        <a-form-item label="刮刀名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['scraperName']" placeholder="请输入刮刀名称"></a-input>
        </a-form-item>
        <a-form-item label="刮刀规格" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['scraperGague']" placeholder="请输入刮刀规格"></a-input>
        </a-form-item>
        <a-form-item label="刮刀类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['scraperType']" placeholder="请输入刮刀类型"></a-input>
        </a-form-item>
        <a-form-item label="使用点数上限" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['pointNumLimit', validatorRules.pointNumLimit]" placeholder="请输入使用点数上限"></a-input>
        </a-form-item>
        <a-form-item label="当前使用点数" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['pointUsageNum']" placeholder="请输入当前使用点数"></a-input>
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
    name: "MesChiefdataScraperModal",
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
          scraperSn: {
            rules: [
              { required: true, message: '请输入刮刀SN!'},
              { validator: (rule, value, callback) => validateDuplicateValue('mes_chiefdata_scraper', 'scraper_sn', value, this.model.id, callback)},
            ]
          },
          pointNumLimit: {
            rules: [
              { required: true, message: '请输入使用点数上限!'},
            ]
          },
        },
        url: {
          add: "/chiefdata/mesChiefdataScraper/add",
          edit: "/chiefdata/mesChiefdataScraper/edit",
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
          this.form.setFieldsValue(pick(this.model,'scraperSn','scraperName','scraperGague','scraperType','pointNumLimit','pointUsageNum'))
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
        this.form.setFieldsValue(pick(row,'scraperSn','scraperName','scraperGague','scraperType','pointNumLimit','pointUsageNum'))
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