<template>
  <div>
    <a-row :gutter="24">
      <a-col :span="24">
        <a-row :gutter="24" class="mgb20">
          <a-col :span="8">
            <a-card :body-style="{padding: '0px'}" shadow="hover">
              <div class="grid-content grid-con-1">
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
                <div class="grid-cont-right">
                  <div class="grid-num">{{ accountGrid.totalAccount }}</div>
                  <div>总用户数</div>
                </div>
              </div>
            </a-card>
          </a-col>
        </a-row>

        <a-card shadow="hover">
          <a-row :gutter="24" class="mgb20">
            <a-date-picker
              v-model="form.startTime"
              :allow-clear="false"
              :disabled-date="disabledDate"
              format="YYYY-MM-DD HH:mm:ss"
              input-read-only
              show-time
              @change="startTimeChange"/>
            ~
            <a-date-picker
              v-model="form.endTime"
              :allow-clear="false"
              :disabled-date="disabledDate"
              format="YYYY-MM-DD HH:mm:ss"
              input-read-only
              show-time
              @change="endTimeChange"/>
            <a-button shape="round" style="margin-left: 15px" type="primary" @click="groupQuery">
              <a-icon type="search"/>
              查询
            </a-button>
          </a-row>
          <e-charts
            :options="dailyOption" style="width: 1200px"/>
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
import moment from 'moment'

export default {
  name: 'dashboard',
  data() {
    return {
      accountGrid: {},
      dailyOption: {},
      form: {
        startTime: moment().subtract(6, 'day').startOf('day'),
        endTime: moment().endOf('day')
      },
    };
  },
  created() {
    this.groupQuery();
    this.queryAccountGrid();
  },
  components: {
    'e-charts': ECharts
  },
  computed: {
    maxQueryTime: () => moment().endOf('day'),
  },
  methods: {
    async queryAccountGrid() {
      const {data} = await Dashboard.accountGrid();
      this.accountGrid = data;
    },
    disabledDate(date) {
      const maxTime = moment().endOf('day')
      return date.valueOf() > maxTime.valueOf()
    },
    startTimeChange(date) {
      // 当所选时间间隔大于可查间隔或者开始时间小于结束时间，修正结束时间
      if (this.form.endTime.valueOf() < date.valueOf()) {
        this.form.endTime = moment(date).add(30, 'days').endOf('day')
      }
    },
    endTimeChange(date) {
      // 当所选时间间隔大于可查间隔或者结束时间小于开始时间，修正开始时间
      if (date.valueOf() < this.form.startTime.valueOf()) {
        this.form.startTime = moment(date).subtract(30, 'days').startOf('day')
      }
    },
    async groupQuery() {
      let startTime = this.form.startTime.valueOf();
      let endTime = this.form.endTime.valueOf();
      const {data} = await Dashboard.groupQuery(startTime, endTime);
      const daily = {
        title: {
          text: data.title,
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
            data: data.xAxisData,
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
            name: data.seriesName,
            type: 'bar',
            barWidth: '60%',
            data: data.seriesData
          }
        ]
      }
      this.dailyOption = Object.assign({}, daily);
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


.grid-con-1 .grid-num {
  color: rgb(250, 162, 100);
}


.grid-con-2 .grid-num {
  color: rgb(45, 140, 240);
}


.grid-con-3 .grid-num {
  color: rgb(242, 94, 67);
}

.user-info-cont div:first-child {
  font-size: 30px;
  color: #222;
}

.user-info-list span {
  margin-left: 70px;
}

.mgb20 {
  margin-bottom: 20px;
}

.schart {
  width: 100%;
  height: 300px;
}
</style>
