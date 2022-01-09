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

        <a-form-item label="订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderCode',validatorRules.orderCode]" placeholder="请输入订单编号"></a-input>
        </a-form-item>
        <a-form-item label="订单类型" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag :disabled="true" type="list" v-decorator="['orderType']" :trigger-change="true" dictCode="order_type" placeholder="请选择订单类型"/>
        </a-form-item>
        <a-form-item label="订单名称" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['orderName',validatorRules.orderName]" placeholder="请输入订单名称"></a-input>
        </a-form-item>
        <a-form-item label="净价值" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['grossPrice']" placeholder="请输入净价值"></a-input>
        </a-form-item>
        <a-form-item label="货币" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-dict-select-tag type="list" v-decorator="['currency']" :trigger-change="true" dictCode="current_money" placeholder="请选择货币"/>
        </a-form-item>
        <a-form-item label="售达方编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-popup
            v-decorator="['saleCode',validatorRules.saleCode]"
            :trigger-change="true"
            org-fields="id,client_code,client_name"
            dest-fields="saleId,saleCode,saleName"
            code="client_search"
            @callback="popupCallback"/>
        </a-form-item>
        <a-form-item label="售达方" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['saleName']" placeholder="请输入售达方" disabled></a-input>
        </a-form-item>
        <!-- <a-form-item label="采购订单编号" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-decorator="['purchaseCode']" placeholder="请输入采购订单编号"></a-input>
        </a-form-item>
        <a-form-item label="采购订单日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择采购订单日期" v-decorator="['purchaseDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item> -->
        <a-form-item label="请求交货日期" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <j-date placeholder="请选择请求交货日期" v-decorator="['deliveryDate']" :trigger-change="true" style="width: 100%"/>
        </a-form-item>
        <a-form-item label="状态" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <!-- <a-input v-decorator="['state']" placeholder="请输入状态"></a-input> -->
          <j-dict-select-tag type="list" v-decorator="['state']" :trigger-change="true" dictCode="state" placeholder="请选择状态" />
        </a-form-item>
        <a-form-item label="备注" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-textarea v-decorator="['notes']" rows="4" placeholder="请输入备注"/>
        </a-form-item>
        <a-form-item v-show="false" label="售达方ID" :labelCol="labelCol" :wrapperCol="wrapperCol">
          <a-input v-show="false" v-decorator="['saleId']" placeholder="请输入售达方ID"></a-input>
        </a-form-item>

      </a-form>
    </a-spin>
  </j-modal>
</template>

<script>

  import { httpAction } from '@/api/manage'
  import pick from 'lodash.pick'
  import { dateFormat, validateDuplicateValue } from '@/utils/util'
  import JDate from '@/components/jeecg/JDate'
  import JDictSelectTag from "@/components/dict/JDictSelectTag"

  export default {
    name: "MesOrderSaleModal",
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
          saleCode: {
            rules: [
              { required: true, message: '请选择售达方!'},
            ]
          },
          orderCode: {
            rules: [
              { required: true, message: '请输入订单编号!'},
            ]
          },
          orderName: {
              rules: [
                { required: true, message: '请输入订单名称!'},
              ]
            },

        },
        url: {
          add: "/order/mesOrderSale/add",
          edit: "/order/mesOrderSale/edit",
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
          this.form.setFieldsValue(pick(this.model,'createBy','createTime','orderCode','orderType','orderName','grossPrice','currency','saleCode','saleName','purchaseCode','purchaseDate','deliveryDate','state','notes','saleId'))
          this.form.setFieldsValue({orderType: '销售订单'})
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
        this.form.setFieldsValue(pick(row,'createBy','createTime','orderCode','orderType','orderName','grossPrice','currency','saleCode','saleName','purchaseCode','purchaseDate','deliveryDate','state','notes','saleId'))
      },


    }
  }
</script>