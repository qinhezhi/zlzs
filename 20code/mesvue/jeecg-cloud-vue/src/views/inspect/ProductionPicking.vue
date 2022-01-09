<template>
  <div>
    <a-card>
      <a-row style="margin-bottom: 10px">
        <a-col :span="24"  style="display: flex;flex-direction: row-reverse">
          <a-button v-print="'#printReport'" type="primary">打印报表</a-button>
        </a-col>
      </a-row>
      <div id="printReport">
        <a-row>
          <a-col :span="6">客户：{{reportData[0].attr10}}</a-col>
          <a-col :span="6">订单号：YZY20210325004</a-col>
        </a-row>
        <a-row>
          <a-col :span="6">产品型号：{{reportData[0].attr11}}</a-col>
          <a-col :span="6">数量：{{reportData[0].attr12}}</a-col>
          <a-col :span="6">编号：YZY20210323003</a-col>
        </a-row>
        <table border="1" cellpadding="9" cellspacing="0" bordercolor="#000" style="width: 100%">
          <tr>
            <th colspan="9">
              <div style="position: relative;text-align: center">
<!--                <img src="@/assets/reportIcon.png" width="100px" height="30px" style="position: absolute;left: 0px;top:-5px"/>-->
                <span>生产领料单</span>
              </div>
            </th>
          </tr>
          <tr style="width: 100%" align="center">
            <th>序号</th>
            <th>料号</th>
            <th>客户料号</th>
            <th>产品名称</th>
            <th>规格</th>
            <th>单机用量</th>
            <th>应发用量</th>
            <th>实收用量</th>
            <th>备注</th>
          </tr>
          <tr v-for="(item,index) in reportData">
            <td>{{index+1}}</td>
            <td>{{item.attr1}}</td>
            <td>{{item.attr2}}</td>
            <td>{{item.attr3}}</td>
            <td>{{item.attr4}}</td>
            <td>{{item.attr5}}</td>
            <td>{{item.attr6}}</td>
            <td>{{item.attr7}}</td>
            <td></td>
          </tr>
          <tr>
            <td></td>
            <td>合计</td>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            <td>{{total3}}</td>
            <td></td>
          </tr>
          <tr>
            <td colspan="3">核准：</td>
            <td colspan="3">发料人：</td>
            <td colspan="3">领料人：</td>
          </tr>
          <tr>
            <td colspan="3">日期：</td>
            <td colspan="3">日期：</td>
            <td colspan="3">日期：</td>
          </tr>
        </table>
      </div>
    </a-card>
  </div>
</template>

<script>
export default {
  /** 生产领料单 **/
  name: 'ProductionPicking',
  props:{
    reportData:{
      type:Array,
      default:()=>{[]}
    },
    total1:{
      type:Number,
      default:0
    },
    total2:{
      type:Number,
      default:0
    },
    total3:{
      type:Number,
      default:0
    },
  },
  data(){
    return {
    }
  }
}
</script>

<style scoped>

</style>