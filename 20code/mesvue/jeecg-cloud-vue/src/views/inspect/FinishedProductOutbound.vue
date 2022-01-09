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
          <a-col :span="6">客户：{{reportData[0].attr11}}</a-col>
          <a-col :span="6">单据编号：YZY20210325004</a-col>
        </a-row>
        <table border="1" cellpadding="11" cellspacing="0" bordercolor="#000" style="width: 100%">
          <tr>
            <th colspan="11">
              <div style="position: relative;text-align: center">
<!--                <img src="@/assets/reportIcon.png" width="100px" height="30px" style="position: absolute;left: 0px;top:-5px"/>-->
                <span>成品出库单</span>
              </div>
            </th>
          </tr>
          <tr style="width: 100%" align="center">
            <th>日期</th>
            <th>订单号</th>
            <th>内部料号</th>
            <th>客户料号</th>
            <th>名称</th>
            <th>规格</th>
            <th>单位</th>
            <th>数量</th>
            <th>箱数</th>
            <th>毛重(KG)</th>
            <th>备注</th>
          </tr>
          <tr v-for="item in reportData">
            <td>{{item.attr10}}</td>
            <td>{{item.attr1}}</td>
            <td>{{item.attr2}}</td>
            <td>{{item.attr3}}</td>
            <td>{{item.attr4}}</td>
            <td>{{item.attr5}}</td>
            <td>{{item.attr6}}</td>
            <td>{{item.attr7}}</td>
            <td>{{item.attr8}}</td>
            <td>{{item.attr9}}</td>
            <td></td>
          </tr>
          <tr>
            <td>合计</td>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            <td></td>
            <td>{{total1}}</td>
            <td></td>
            <td></td>
            <td></td>
          </tr>
          <tr>
            <td colspan="3">核准：</td>
            <td colspan="3">制单：</td>
            <td colspan="5">收货人：</td>
          </tr>
          <tr>
            <td colspan="3">日期：</td>
            <td colspan="3">日期：</td>
            <td colspan="5">日期：</td>
          </tr>
          <tr>
            <td colspan="3">送货人：</td>
            <td colspan="3">车牌号：</td>
            <td colspan="5">日期：</td>
          </tr>
        </table>
      </div>
    </a-card>
  </div>
</template>

<script>
export default {
  /** 成品出库单 **/
  name: 'FinishedProductOutbound',
  props:{
    reportData:{
      type:Array,
      default:()=>{[]}
    },
    total1:{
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