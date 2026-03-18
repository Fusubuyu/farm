<template>
  <div>
    <!-- 预警信息板块 -->
    <a-row :gutter="20" class="mgb20">
      <a-col :span="24">
        <a-card shadow="hover" title="体重变化预警">
          <template slot="extra">
            <a-button type="link" @click="queryWeightAlerts">
              <a-icon type="reload"/> 刷新
            </a-button>
          </template>
          <a-table
            :columns="alertColumns"
            :data-source="weightAlerts"
            :pagination="false"
            :scroll="{ y: 200 }"
            row-key="animalId"
            size="small"
          >
            <template slot="alertType" slot-scope="text, record">
              <a-tag :color="record.alertType === '体重增长过快' ? 'orange' : 'red'">
                {{ record.alertType }}
              </a-tag>
            </template>
            <template slot="weightChange" slot-scope="text, record">
              <span :style="{ color: record.alertType === '体重增长过快' ? '#fa8c16' : '#f5222d' }">
                {{ record.weightChange.toFixed(2) }} 公斤
              </span>
            </template>
          </a-table>
          <div v-if="weightAlerts.length === 0" style="text-align: center; padding: 20px; color: #999;">
            暂无预警信息
          </div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="20">
      <a-col :span="8">
        <a-card class="mgb20" shadow="hover" style="height:182px;">
          <div class="user-info">
            <img v-if="avatar"
                 :src="avatar" alt class="user-avator"/>
            <img v-else
                 alt class="user-avator" src="../assets/images/profile.jpg"/>
            <div class="user-info-cont">
              <div class="user-info-name">{{ nickname }}</div>
            </div>
          </div>
        </a-card>
        <a-card shadow="hover" style="height:322px;">
          <e-charts
            :options="weeklyOption"
            auto-resize/>
        </a-card>
      </a-col>
      <a-col :span="16">
        <a-row :gutter="20" class="mgb20">
          <a-col :span="8">
            <a-card :body-style="{padding: '0px'}" shadow="hover">
              <div class="grid-content grid-con-1">
                <i class="el-icon-lx-people grid-con-icon"/>
                <div class="grid-cont-right">
                  <div class="grid-num">{{ accountGrid.todayVisitors }}</div>
                  <div>今日用户数</div>
                </div>
              </div>
            </a-card>
          </a-col>
          <a-col :span="8">
            <a-card :body-style="{padding: '0px'}" shadow="hover">
              <div class="grid-content grid-con-2">
                <i class="el-icon-lx-roundcheckfill grid-con-icon"/>
                <div class="grid-cont-right">
                  <div class="grid-num">{{ accountGrid.newAccountInLastWeek }}</div>
                  <div>近一周新用户</div>
                </div>
              </div>
            </a-card>
          </a-col>
          <a-col :span="8">
            <a-card :body-style="{padding: '0px'}" shadow="hover">
              <div class="grid-content grid-con-3">
                <i class="el-icon-lx-goods grid-con-icon"/>
                <div class="grid-cont-right">
                  <div class="grid-num">{{ accountGrid.totalAccount }}</div>
                  <div>总用户数</div>
                </div>
              </div>
            </a-card>
          </a-col>
        </a-row>
        <a-card shadow="hover" style="height:403px;">
          <e-charts
            :options="hourlyOption"
            auto-resize/>
        </a-card>
      </a-col>
    </a-row>
    <a-row :gutter="20">
      <a-col :span="12">
        <a-card shadow="hover">
          <e-charts
            :options="dailyOption"
            auto-resize/>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card shadow="hover">
          <e-charts
            :options="monthlyOption"
            auto-resize/>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script>
import Dashboard from "@/api/system/dashboard";
import ECharts from 'vue-echarts'
import 'echarts'
import 'echarts/lib/chart/line'
import 'echarts/lib/chart/pie'
import 'echarts/lib/chart/bar';
import 'echarts/lib/component/tooltip'
import 'echarts/lib/component/legend'
import 'echarts/lib/component/title'
import 'echarts/lib/component/dataset'
import 'echarts/theme/dark'

export default {
  name: 'dashboard',
  data() {
    return {
      name: sessionStorage.getItem('passport'),
      accountGrid: {},
      hourlyOption: {},
      dailyOption: {},
      weeklyOption: {},
      monthlyOption: {},
      weightAlerts: [],
      alertColumns: [
        {
          title: '编号',
          dataIndex: 'genCode',
          key: 'genCode',
          width: 120
        },
        {
          title: '名称',
          dataIndex: 'animalName',
          key: 'animalName',
          width: 100
        },
        {
          title: '生长阶段',
          dataIndex: 'growthStage',
          key: 'growthStage',
          width: 80
        },
        {
          title: '当前体重(公斤)',
          dataIndex: 'currentWeight',
          key: 'currentWeight',
          width: 120
        },
        {
          title: '上次体重(公斤)',
          dataIndex: 'previousWeight',
          key: 'previousWeight',
          width: 120
        },
        {
          title: '体重变化',
          dataIndex: 'weightChange',
          key: 'weightChange',
          scopedSlots: { customRender: 'weightChange' },
          width: 100
        },
        {
          title: '阈值(公斤)',
          dataIndex: 'threshold',
          key: 'threshold',
          width: 100
        },
        {
          title: '预警类型',
          dataIndex: 'alertType',
          key: 'alertType',
          scopedSlots: { customRender: 'alertType' },
          width: 120
        },
        {
          title: '记录时间',
          dataIndex: 'recordTime',
          key: 'recordTime',
          width: 160
        }
      ]
    };
  },
  created() {
    this.queryDataGrid();
    this.queryAccountGrid();
    this.queryWeightAlerts();
  },
  components: {
    'e-charts': ECharts
  },
  computed: {
    nickname() {
      return this.$store.getters.nickname;
    },
    avatar() {
      return this.$store.getters.avatar;
    }
  },
  methods: {
    async queryWeightAlerts() {
      const {data} = await Dashboard.weightAlerts();
      this.weightAlerts = data || [];
    },
    async queryDataGrid() {
      const {data} = await Dashboard.dataGrid();
      const weekly = {
        title: {
          text: data.weeklyOption.title,
          left: 'center'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: data.weeklyOption.name,
            type: 'pie',
            radius: '30%',
            data: data.weeklyOption.data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            },
            center: ['40%', '45%'],
          }
        ]
      };
      const hourly = {
        title: {
          text: data.hourlyOption.title,
          left: 'center',
          padding: 32
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {},
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value'
        },
        yAxis: {
          type: 'category',
          data: data.hourlyOption.yAxisData
        },
        series: data.hourlyOption.series
      }
      const daily = {
        title: {
          text: data.dailyOption.title,
          left: 'center'
        },
        xAxis: {
          type: 'category',
          data: data.dailyOption.xAxisData
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            data: data.dailyOption.seriesData,
            type: 'line'
          }
        ]
      }
      const monthly = {
        title: {
          text: data.monthlyOption.title,
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '15%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: [
          {
            type: 'category',
            data: data.monthlyOption.xAxisData,
            axisTick: {
              alignWithLabel: true
            }
          }
        ],
        yAxis: [
          {
            type: 'value'
          }
        ],
        series: [
          {
            name: data.monthlyOption.seriesName,
            type: 'bar',
            barWidth: '60%',
            data: data.monthlyOption.seriesData
          }
        ]
      }
      this.weeklyOption = Object.assign({}, weekly);
      this.hourlyOption = Object.assign({}, hourly);
      this.dailyOption = Object.assign({}, daily);
      this.monthlyOption = Object.assign({}, monthly);
    },
    async queryAccountGrid() {
      const {data} = await Dashboard.accountGrid();
      this.accountGrid = data;
    }
  }
};
</script>


<style scoped>
.el-row {
  margin-bottom: 20px;
}

.grid-content {
  display: flex;
  align-items: center;
  height: 100px;
}

.grid-cont-right {
  flex: 1;
  text-align: center;
  font-size: 14px;
  color: #999;
}

.grid-num {
  font-size: 30px;
  font-weight: bold;
}

.grid-con-icon {
  font-size: 50px;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
  color: #fff;
}

.grid-con-1 .grid-con-icon {
  background: rgb(45, 140, 240);
}

.grid-con-1 .grid-num {
  color: rgb(45, 140, 240);
}

.grid-con-2 .grid-con-icon {
  background: rgb(100, 213, 114);
}

.grid-con-2 .grid-num {
  color: rgb(45, 140, 240);
}

.grid-con-3 .grid-con-icon {
  background: rgb(242, 94, 67);
}

.grid-con-3 .grid-num {
  color: rgb(242, 94, 67);
}

.user-info {
  display: flex;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 2px solid #ccc;
  margin-bottom: 20px;
}

.user-avator {
  width: 120px;
  height: 120px;
  border-radius: 50%;
}

.user-info-cont {
  padding-left: 50px;
  flex: 1;
  font-size: 14px;
  color: #999;
}

.user-info-cont div:first-child {
  font-size: 30px;
  color: #222;
}

.user-info-list {
  font-size: 14px;
  color: #999;
  line-height: 25px;
}

.user-info-list span {
  margin-left: 70px;
}

.mgb20 {
  margin-bottom: 20px;
}

.todo-item {
  font-size: 14px;
}

.todo-item-del {
  text-decoration: line-through;
  color: #999;
}

.schart {
  width: 100%;
  height: 300px;
}
</style>