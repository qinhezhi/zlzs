<template>
  <div>
    <a-card>
      <a-row style="margin-bottom: 10px">
        <a-col :span="24"  style="display: flex;flex-direction: row-reverse">
          <a-button v-print="'#printReport'" type="primary">打印报表</a-button>
        </a-col>
      </a-row>
      <div id="printReport">
        <table border="1" cellpadding="4" cellspacing="0" bordercolor="#000" style="width: 100%">
          <tr>
            <th colspan="33">
              <div style="position: relative;text-align: center">
                <span>{{reportData.title}}</span>
              </div>
            </th>
          </tr>
          <tr>
            <td colspan="2">线别：{{ reportData.lineType }}</td>
            <td colspan="8">设备名称：{{ reportData.equipmentName }}</td>
            <td colspan="7">文件编号：{{ reportData.documentNumber }}</td>
            <td colspan="8">日期：{{ reportData.datePurchase }}</td>
            <td colspan="8">{{reportData.accountingMethod}}</td>
          </tr>
          <tr v-if="reportData.dayCheckName.length > 0">
            <td :rowspan="reportData.dayCheckName.length + 3">日保养</td>
            <td>保养项目及日期</td>
            <td v-for="i in 31">{{ i }}</td>
          </tr>
          <tr v-for="(item,index) in reportData.dayCheckName" v-if="reportData.dayCheckName.length > 0">
            <td>{{item}}</td>
            <td v-for="fileds in reportData.dayCheckList[index]">{{fileds.inspectionResults}}</td>
          </tr>
          <tr v-if="reportData.dayCheckName.length > 0">
            <td>保养人</td>
            <td v-for="i in 31">{{reportData.dayCheckList[0][i-1].maintainer}}</td>
          </tr>
          <tr v-if="reportData.dayCheckName.length > 0">
            <td>审核人</td>
            <td v-for="i in 31">{{reportData.dayCheckList[0][i-1].reviewer}}</td>
          </tr>
          <tr v-if="reportData.weekCheckName.length > 0">
            <td :rowspan="reportData.weekCheckName.length + 3">周保养</td>
            <td>保养项目</td>
            <td colspan="31">处理方法及理想结果</td>
          </tr>
          <tr v-for="(item,index) in reportData.weekCheckName" v-if="reportData.weekCheckName.length > 0">
            <td>{{item}}</td>
            <td colspan="31">{{reportData.weekDealMethords[index]}}</td>
          </tr>
          <tr v-if="reportData.weekCheckName.length > 0">
            <td rowspan="2"></td>

            <td colspan="4" rowspan="2">第一周</td>
            <td colspan="2">保养人</td>
            <td colspan="2">审核人</td>

            <td colspan="4" rowspan="2">第二周</td>
            <td colspan="2">保养人</td>
            <td colspan="2">审核人</td>

            <td colspan="4" rowspan="2">第三周</td>
            <td colspan="2">保养人</td>
            <td colspan="2">审核人</td>

            <td colspan="3" rowspan="2">第四周</td>
            <td colspan="2">保养人</td>
            <td colspan="2">审核人</td>
          </tr>
          <tr v-if="reportData.weekCheckName.length > 0">
            <td colspan="2" height="30">{{reportData.weekCheckList[0][0].maintainer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][0].reviewer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][1].maintainer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][1].reviewer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][2].maintainer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][2].reviewer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][3].maintainer}}</td>
            <td colspan="2">{{reportData.weekCheckList[0][3].reviewer}}</td>
          </tr>
          <tr v-if="reportData.monthCheckName.length > 0">
            <td :rowspan="reportData.monthCheckName.length + 1">月保养</td>
            <td>保养项目</td>
            <td colspan="27">完成在对应栏中打"√"未完成打"X",如有异常请阐述</td>
            <td colspan="2">保养人</td>
            <td colspan="2">稽查人</td>
          </tr>
          <tr v-for="(item,index) in reportData.monthCheckName" v-if="reportData.monthCheckName.length > 0">
            <td>{{item}}</td>
            <td colspan="27">{{reportData.monthCheckList[0][0].inspectionResults}}</td>
            <td colspan="2">{{reportData.monthCheckList[0][0].maintainer}}</td>
            <td colspan="2">{{reportData.monthCheckList[0][0].reviewer}}</td>
          </tr>
          <tr>
            <td colspan="2">注意事项</td>
            <td colspan="31">
              {{reportData.beCareful}}
            </td>
          </tr>
        </table>
      </div>
    </a-card>
  </div>
</template>

<script>
export default {
  /** 贴片机保养记录表(RX-7R、RS-1) **/
  name: 'SMTMachineMaintenanceRecord',
  props:{
    reportData:{
      type:Object,
      default:()=>{}
    },
    type:{
      type:String,
      default:''
    }
  },
  data(){
    return {
      dayCheckList:[
        {
          checkName:'检查总电源是否正常',
          measure:''
        },
        {
          checkName:'检查各指示灯是否正常',
          measure:''
        },
        {
          checkName:'检查安全标示是否完整',
          measure:'完好、无破损、模糊现象'
        },
        {
          checkName:'检查机器前后罩盖是否盖好',
          measure:''
        },
        {
          checkName:'检查气压是否在正常范围内',
          measure:'气压范围：0.4MPa-0.6MPa'
        },
      ],
      weekCheckList:[
        {
          checkName:'X/Y轴滑动是否正常',
          val:'1'
        },
        {
          checkName:'机械部分有无异响',
          val:'2'
        },
        {
          checkName:'各电磁阀气缸是否正常工作',
          val:'3'
        }
      ],
      monthCheckList:[
        {
          checkName:'传送皮带清洁张力检查',
          val:'1'
        },
        {
          checkName:'X/Y/Z轴丝杆加油',
          val:'1'
        },
      ]
    }
  }
}
</script>

<style scoped>

</style>