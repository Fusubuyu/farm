<template>
  <a-modal :footer="this.formType === 3 ? null : undefined" :label-col="4" :visible="open" :wrapper-col="14" width="50%"
           @cancel="onClose" @ok="submitForm">
    <a-divider orientation="left">
      <b>{{ formTitle }}</b>
    </a-divider>
    <a-form-model ref="form" :model="form" :rules="rules">
      <a-form-model-item label="名称" prop="name">
        <a-input v-model="form.name" :disabled="this.formType === 3" placeholder="请输入名称"/>
      </a-form-model-item>
      <a-form-model-item v-if="this.formType === 1" label="分类" prop="classifyId">
        <a-select
          v-if="this.formType === 1"
          v-model="form.classifyId"
          :default-active-first-option="false"
          :filter-option="false"
          :not-found-content="null"
          :show-arrow="false"
          :value="classifyValue"
          placeholder="请输入分类关键字进行搜索"
          show-search
          style="width: 400px"
          @change="handleClassifyChange"
          @search="handleClassifySearch"
        >
          <a-select-option v-for="d in classifyList" :key="d.id">
            {{ d.name }}
          </a-select-option>
        </a-select>
      </a-form-model-item>
      <a-form-model-item v-else label="分类" prop="classifyName">
        <a-input v-model="form.classifyName" :disabled="true" placeholder="请输入分类"/>
      </a-form-model-item>
      <a-form-model-item v-if="this.formType === 1" label="圈舍" prop="houseId">
        <a-select
          v-if="this.formType === 1"
          v-model="form.houseId"
          :default-active-first-option="false"
          :filter-option="false"
          :not-found-content="null"
          :show-arrow="false"
          :value="houseValue"
          placeholder="请输入圈舍关键字进行搜索"
          show-search
          style="width: 400px"
          @change="handleHouseChange"
          @search="handleHouseSearch"
        >
          <a-select-option v-for="d in houseList" :key="d.id">
            {{ d.name }}
          </a-select-option>
        </a-select>
      </a-form-model-item>
      <a-form-model-item v-else label="圈舍" prop="houseName">
        <a-input v-model="form.houseName" :disabled="true" placeholder="请输入圈舍"/>
      </a-form-model-item>
      <a-form-model-item label="生长阶段" prop="growthStage">
        <a-select v-model="form.growthStage" :disabled="this.formType === 3" placeholder="请选择生长阶段">
          <a-select-option v-for="(d, index) in growthStageOptions" :key="index" :value="d.dictValue">{{
              d.dictLabel
            }}
          </a-select-option>
        </a-select>
      </a-form-model-item>
      <a-form-model-item label="体重(公斤)" prop="weight">
        <a-input-number v-model="form.weight" :disabled="this.formType !== 1" :min="0" :step="0.1" placeholder="请输入体重" style="width: 200px"/>
        <span v-if="this.formType === 2" style="margin-left: 10px; color: #999; font-size: 12px;">
          (体重请通过"记录体重"功能更新)
        </span>
      </a-form-model-item>
      <a-form-model-item label="照片" prop="imageIds">
        <file-upload
          ref="imageUpload"
          :default-files="imageList"
          :is-disabled="this.formType === 3"
          :random-key="this.formType !== 1"
          type="image"
        ></file-upload>
      </a-form-model-item>
      <a-form-model-item label="备注" prop="description">
        <a-input v-model="form.description" :disabled="this.formType === 3" allow-clear placeholder="请输入内容"
                 type="textarea"/>
      </a-form-model-item>

      <!-- 详情页显示体重曲线图 -->
      <a-form-model-item v-if="this.formType === 3" label="体重曲线">
        <div style="width: 100%; height: 300px;">
          <e-charts
            v-if="weightChartOption && weightChartOption.xAxis"
            :options="weightChartOption"
            auto-resize
            style="width: 100%; height: 100%;"
          />
          <div v-else style="text-align: center; padding: 50px; color: #999;">
            暂无体重记录数据
          </div>
        </div>
      </a-form-model-item>
    </a-form-model>
  </a-modal>
</template>

<script>
import Classify from "@/api/system/classify";
import House from "@/api/system/house";
import Animals from "@/api/system/animals";
import ECharts from 'vue-echarts'
import 'echarts'
import 'echarts/lib/chart/line'
import 'echarts/lib/component/tooltip'
import 'echarts/lib/component/legend'
import 'echarts/lib/component/title'
import 'echarts/lib/component/markLine'

export default {
  name: 'CreateForm',
  props: {},
  components: {
    'e-charts': ECharts
  },
  data() {
    return {
      loading: false,
      imageList: [],
      formTitle: '',
      // 表单参数
      form: {
        id: null,
        name: null,
        classifyName: null,
        classifyId: null,
        houseName: null,
        houseId: null,
        growthStage: null,
        weight: null,
        imageIds: null,
        description: null,
      },
      classifyList: [],
      classifyValue: [],
      houseList: [],
      houseValue: [],
      // 生长阶段选项
      growthStageOptions: [
        {"dictValue": 1, "dictLabel": "幼羊期"},
        {"dictValue": 2, "dictLabel": "生长期"},
        {"dictValue": 3, "dictLabel": "育肥期"},
      ],
      // 备注
      statusOptions: [
        {"dictValue": 1, "dictLabel": "未接种疫苗"},
        {"dictValue": 2, "dictLabel": "已接种疫苗"},
      ],
      // 1增加,2修改,3详情
      formType: 1,
      open: false,
      weightChartOption: {},
      rules: {
        name: [
          {required: true, message: '名称不能为空', trigger: 'blur'}
        ],
        classifyId: [
          {required: true, message: '分类不能为空', trigger: 'blur'}
        ],
        houseId: [
          {required: true, message: '圈舍不能为空', trigger: 'blur'}
        ],
        growthStage: [
          {required: true, message: '生长阶段不能为空', trigger: 'blur'}
        ],
      }
    }
  },
  filters: {},
  created() {
    this.handleClassifySearch(null);
    this.handleHouseSearch(null);
  },
  computed: {},
  watch: {},
  mounted() {
  },
  methods: {
    handleClassifySearch(value) {
      Classify.query({"name": value}).then(response => {
        this.classifyList = response.data.rows
      })
    },
    handleClassifyChange(value) {
      this.value = value;
      Classify.query({"name": value}).then(response => {
        this.classifyList = response.data.rows
      })
    },
    handleHouseSearch(value) {
      House.query({"name": value}).then(response => {
        this.houseList = response.data.rows
      })
    },
    handleHouseChange(value) {
      this.value = value;
      House.query({"name": value}).then(response => {
        this.houseList = response.data.rows
      })
    },
    onClose() {
      this.open = false
    },
    // 取消按钮
    cancel() {
      this.open = false
      this.reset()
    },
    // 表单重置
    reset() {
      this.formType = 1
      this.weightChartOption = {}
      this.form = {
        id: null,
        name: null,
        classifyName: null,
        houseName: null,
        growthStage: null,
        weight: null,
        imageIds: null,
        description: null,
      }
    },
    /** 新增按钮操作 */
    handleAdd(row) {
      this.reset()
      this.formType = 1
      this.open = true
      this.formTitle = '添加'
    },
    /** 修改按钮操作 */
    handleUpdate(row, ids) {
      this.reset()
      this.formType = 2
      const id = row ? row.id : ids
      Animals.get(id).then(response => {
        this.form = response.data
        this.imageList = response.data.imageList;
        this.open = true
        this.formTitle = '修改'
      })
    },
    /** 详情按钮操作 */
    handleDetail(row) {
      this.reset()
      this.formType = 3
      Animals.get(row.id).then(response => {
        this.form = response.data
        this.imageList = response.data.imageList;
        this.open = true
        this.formTitle = '详情'
        // 获取体重曲线数据
        this.loadWeightChart(row.id)
      })
    },
    /** 获取体重曲线数据 */
    loadWeightChart(id) {
      Animals.getWeightChart(id).then(response => {
        const data = response.data
        if (data && data.dates && data.dates.length > 0) {
          this.weightChartOption = {
            title: {
              text: (data.animalName || '') + ' 体重变化曲线',
              left: 'center'
            },
            tooltip: {
              trigger: 'axis',
              formatter: '{b}<br/>体重: {c} 公斤'
            },
            xAxis: {
              type: 'category',
              data: data.dates,
              name: '日期'
            },
            yAxis: {
              type: 'value',
              name: '体重(公斤)',
              min: function(value) {
                return Math.floor(value.min * 0.9);
              }
            },
            series: [
              {
                name: '体重',
                type: 'line',
                data: data.weights,
                smooth: true,
                symbol: 'circle',
                symbolSize: 8,
                itemStyle: {
                  color: '#1890ff'
                },
                lineStyle: {
                  width: 2
                },
                markLine: {
                  silent: true,
                  data: [
                    {
                      yAxis: data.threshold,
                      name: '阈值',
                      lineStyle: {
                        color: '#ff4d4f',
                        type: 'dashed'
                      },
                      label: {
                        formatter: '阈值: ' + data.threshold + '公斤'
                      }
                    }
                  ]
                }
              }
            ],
            grid: {
              left: '10%',
              right: '10%',
              bottom: '15%'
            }
          }
        } else {
          this.weightChartOption = {}
        }
      }).catch(() => {
        this.weightChartOption = {}
      })
    },
    /** 提交按钮 */
    submitForm: function () {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.form.imageIds = this.$refs.imageUpload.imageIds;


          if (this.form.id !== undefined && this.form.id !== null) {

            Animals.update(this.form.id, this.form).then(response => {
              this.$message.success(
                '修改成功',
                3
              )
              this.open = false
              this.$emit('ok')
            })
          } else {
            Animals.create(this.form).then(response => {
              this.$message.success(
                '新增成功',
                3
              )
              this.open = false
              this.$emit('ok')
            })
          }
        } else {
          return false
        }
      })
    }
  }
}
</script>
