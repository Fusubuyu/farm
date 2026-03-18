<template>
  <page-header-wrapper>
    <a-card :bordered="false">
      <!-- 条件搜索 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">

            <a-col :md="8" :sm="24">

              <a-form-item label="编号" prop="genCode">

                <a-input v-model="queryParam.genCode" allow-clear placeholder="请输入编号"/>
              </a-form-item>
            </a-col>

            <a-col :md="8" :sm="24">

              <a-form-item label="名称" prop="name">

                <a-input v-model="queryParam.name" allow-clear placeholder="请输入名称"/>
              </a-form-item>
            </a-col>
            <template v-if="advanced">

              <a-col :md="8" :sm="24">

                <a-form-item label="分类" prop="classifyName">

                  <a-input v-model="queryParam.classifyName" allow-clear placeholder="请输入分类"/>
                </a-form-item>
              </a-col>

              <a-col :md="8" :sm="24">

                <a-form-item label="圈舍" prop="houseName">

                  <a-input v-model="queryParam.houseName" allow-clear placeholder="请输入圈舍"/>
                </a-form-item>
              </a-col>

              <a-col :md="8" :sm="24">

                <a-form-item label="状态" prop="status">

                  <a-select v-model="queryParam.status" allow-clear
                            placeholder="请选择状态" style="width: 100%">

                    <a-select-option v-for="(d, index) in statusOptions" :key="index"
                                     :value="d.dictValue">{{ d.dictLabel }}
                    </a-select-option>
                  </a-select>
                </a-form-item>
              </a-col>
            </template>
            <a-col :md="!advanced && 8 || 24" :sm="24">
              <span :style="advanced && { float: 'right', overflow: 'hidden' } || {} "
                    class="table-page-search-submitButtons">
                <a-button type="primary" @click="handleQuery"><a-icon type="search"/>查询</a-button>
                <a-button style="margin-left: 8px" @click="resetQuery"><a-icon type="redo"/>重置</a-button>
                                      <a style="margin-left: 8px" @click="toggleAdvanced">
                  {{ advanced ? '收起' : '展开' }}
                  <a-icon :type="advanced ? 'up' : 'down'"/>
                </a>
                                </span>
            </a-col>
          </a-row>
        </a-form>
      </div>
      <!-- 操作 -->
      <div class="table-operations">
        <a-button v-hasPermi="['system:animals:add']" type="primary"
                  @click="$refs.createForm.handleAdd()">
          <a-icon type="plus"/>
          新增
        </a-button>
        <a-button v-hasPermi="['system:animals:edit']" :disabled="single" type="primary"
                  @click="$refs.createForm.handleUpdate(undefined, ids)">
          <a-icon type="edit"/>
          修改
        </a-button>
        <a-button v-hasPermi="['system:animals:remove']" :disabled="multiple" type="danger"
                  @click="handleDelete">
          <a-icon type="delete"/>
          删除
        </a-button>
        <a-button v-hasPermi="['system:animals:export']" type="primary" @click="exportExcel">
          <a-icon type="download"/>
          导出
        </a-button>
        <a-button v-hasPermi="['system:animals:edit']" type="default" @click="openGrowthStageConfig">
          <a-icon type="setting"/>
          生长阶段配置
        </a-button>
        <a-button
          :loading="loading"
          :style="{float: 'right'}"
          icon="reload"
          shape="circle"
          type="dashed"
          @click="getList"/>
      </div>
      <!-- 增加修改 -->
      <create-form
        ref="createForm"
        @ok="getList"
      />
      <!-- 数据展示 -->
      <a-table
        :columns="columns"
        :data-source="list"
        :loading="loading"
        :pagination="false"
        :row-selection="{ selectedRowKeys: selectedRowKeys, onChange: onSelectChange }"
        :scroll="{ x: 1800, y: 300 }"
        :size="tableSize"
        rowKey="id">

        <span slot="operation" slot-scope="text, record">
          <a-divider v-hasPermi="['system:animals:list']" type="vertical"/>
          <a v-hasPermi="['system:animals:list']"
             @click="$refs.createForm.handleDetail(record)">
            详情
          </a>
          <a-divider v-hasPermi="['system:animals:edit']" type="vertical"/>
          <a v-hasPermi="['system:animals:edit']"
             @click="$refs.createForm.handleUpdate(record, undefined)">
            <a-icon type="edit"/>修改
          </a>
          <a-divider v-hasPermi="['system:animals:edit']" type="vertical"/>
          <a v-hasPermi="['system:animals:edit']" @click="handleRecordWeight(record)">
            <a-icon type="dashboard"/>记录体重
          </a>
          <a-divider v-hasPermi="['system:animals:remove']" type="vertical"/>
          <a v-hasPermi="['system:animals:remove']" @click="handleDelete(record)">
            <a-icon type="delete"/>删除
          </a>
        </span>
      </a-table>
      <!-- 分页 -->
      <a-pagination
        :current="queryParam.pageNum"
        :page-size="queryParam.pageSize"
        :showTotal="total => `共 ${total} 条`"
        :total="total"
        class="ant-table-pagination"
        show-quick-jumper
        show-size-changer
        @change="changeSize"
        @showSizeChange="onShowSizeChange"
      />

      <!-- 生长阶段配置弹窗 -->
      <a-modal
        :visible="configModalVisible"
        title="生长阶段与体重阈值配置"
        width="900px"
        @cancel="configModalVisible = false"
        :footer="null"
      >
        <a-alert message="说明：体重范围用于自动判断生长阶段；告警阈值用于首页体重异常告警（体重变化超过此值则告警）" type="info" show-icon style="margin-bottom: 16px;"/>
        <div style="margin-bottom: 16px;">
          <a-button type="primary" size="small" @click="handleAddStageConfig">
            <a-icon type="plus"/>新增阶段
          </a-button>
        </div>
        <a-table
          :columns="configColumns"
          :data-source="stageConfigList"
          :loading="configLoading"
          :pagination="false"
          rowKey="id"
          size="small"
        >
          <template slot="stageName" slot-scope="text, record">
            <a-input
              v-if="record.editable"
              v-model="record.stageName"
              style="width: 80px"
            />
            <span v-else>{{ text }}</span>
          </template>
          <template slot="weightRange" slot-scope="text, record">
            <template v-if="record.editable">
              <a-input-number
                v-model="record.minWeight"
                :min="0"
                :step="0.1"
                style="width: 70px"
                placeholder="最小"
              /> -
              <a-input-number
                v-model="record.maxWeight"
                :min="0"
                :step="0.1"
                style="width: 70px"
                placeholder="最大"
              /> 公斤
            </template>
            <span v-else>{{ record.minWeight }} - {{ record.maxWeight }} 公斤</span>
          </template>
          <template slot="alertThreshold" slot-scope="text, record">
            <a-input-number
              v-if="record.editable"
              v-model="record.alertThreshold"
              :min="0"
              :step="0.5"
              style="width: 70px"
            />
            <span v-else>{{ text }} 公斤</span>
          </template>
          <template slot="sortOrder" slot-scope="text, record">
            <a-input-number
              v-if="record.editable"
              v-model="record.sortOrder"
              :min="0"
              style="width: 50px"
            />
            <span v-else>{{ text }}</span>
          </template>
          <template slot="configAction" slot-scope="text, record">
            <template v-if="record.editable">
              <a @click="saveStageConfig(record)">保存</a>
              <a-divider type="vertical"/>
              <a @click="cancelEditConfig(record)">取消</a>
            </template>
            <template v-else>
              <a @click="editStageConfig(record)">编辑</a>
              <a-divider type="vertical"/>
              <a-popconfirm title="确定删除此配置?" @confirm="deleteStageConfig(record)">
                <a style="color: #ff4d4f">删除</a>
              </a-popconfirm>
            </template>
          </template>
        </a-table>
      </a-modal>

      <!-- 记录体重弹窗 -->
      <a-modal
        :visible="weightModalVisible"
        title="记录体重"
        @cancel="weightModalVisible = false"
        @ok="submitWeightRecord"
      >
        <a-form-model ref="weightForm" :model="weightForm" :rules="weightRules">
          <a-form-model-item label="牲畜名称">
            <a-input :value="currentAnimal.name" disabled/>
          </a-form-model-item>
          <a-form-model-item label="当前体重">
            <a-input :value="currentAnimal.weight ? currentAnimal.weight + ' 公斤' : '暂无记录'" disabled/>
          </a-form-model-item>
          <a-form-model-item label="生长阶段">
            <a-input :value="getGrowthStageLabel(currentAnimal.growthStage)" disabled/>
          </a-form-model-item>
          <a-form-model-item label="新体重(公斤)" prop="weight">
            <a-input-number v-model="weightForm.weight" :min="0" :step="0.1" placeholder="请输入体重" style="width: 200px"/>
          </a-form-model-item>
          <a-form-model-item label="备注" prop="remark">
            <a-textarea v-model="weightForm.remark" placeholder="请输入备注（选填）" :rows="3"/>
          </a-form-model-item>
        </a-form-model>
      </a-modal>
    </a-card>
  </page-header-wrapper>
</template>

<script>
import CreateForm from './modules/CreateForm'
import Animals from "@/api/system/animals";
import GrowthStageConfig from "@/api/system/growthStageConfig";
import moment from "moment";

export default {
  name: 'Animals',
  components: {
    CreateForm,
  },
  data() {
    return {
      list: [],
      selectedRowKeys: [],
      selectedRows: [],
      // 高级搜索 展开/关闭
      advanced: false,
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      ids: [],
      loading: false,
      total: 0,
      // 状态;1:未接种疫苗,2:已接种疫苗
      statusOptions: [
        {"dictValue": 1, "dictLabel": "未接种疫苗"},
        {"dictValue": 2, "dictLabel": "已接种疫苗"},
      ],
      // 记录体重弹窗相关
      weightModalVisible: false,
      currentAnimal: {},
      weightForm: {
        weight: null,
        remark: ''
      },
      weightRules: {
        weight: [
          {required: true, message: '请输入体重', trigger: 'blur'},
          {type: 'number', min: 0, message: '体重必须大于0', trigger: 'blur'}
        ]
      },
      // 生长阶段配置弹窗相关
      configModalVisible: false,
      configLoading: false,
      stageConfigList: [],
      configColumns: [
        { title: '阶段代码', dataIndex: 'stageCode', width: 80, align: 'center' },
        { title: '阶段名称', dataIndex: 'stageName', width: 100, align: 'center', scopedSlots: { customRender: 'stageName' } },
        { title: '体重范围(公斤)', dataIndex: 'weightRange', width: 200, align: 'center', scopedSlots: { customRender: 'weightRange' } },
        { title: '告警阈值', dataIndex: 'alertThreshold', width: 100, align: 'center', scopedSlots: { customRender: 'alertThreshold' } },
        { title: '操作', dataIndex: 'action', width: 120, align: 'center', scopedSlots: { customRender: 'configAction' } }
      ],
      // 查询参数
      queryParam: {
        genCode: null,
        name: null,
        classifyName: null,
        houseName: null,
        status: null,
        pageNum: 1,
        pageSize: 10
      },
      columns: [
        {
          title: '主键',
          dataIndex: 'id',
          ellipsis: true,
          width: 50,
          fixed: 'left',
          align: 'center'
        },
        {
          title: '编号',
          dataIndex: 'genCode',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '名称',
          dataIndex: 'name',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '分类',
          dataIndex: 'classifyName',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '圈舍',
          dataIndex: 'houseName',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '状态',
          dataIndex: 'status',
          ellipsis: true,
          width: 120,
          align: 'center',
          customRender: (text, record) => {
            if (record.status === 1) {
              return <a-tag color="red">未接种疫苗</a-tag>
            } else if (record.status === 2) {
              return <a-tag color="orange">已接种疫苗</a-tag>
            }
          }
        },
        {
          title: '生长阶段',
          dataIndex: 'growthStageMsg',
          ellipsis: true,
          width: 100,
          align: 'center',
          customRender: (text, record) => {
            if (record.growthStage === 1) {
              return <a-tag color="green">幼羊期</a-tag>
            } else if (record.growthStage === 2) {
              return <a-tag color="blue">生长期</a-tag>
            } else if (record.growthStage === 3) {
              return <a-tag color="purple">育肥期</a-tag>
            }
            return text
          }
        },
        {
          title: '体重(公斤)',
          dataIndex: 'weight',
          ellipsis: true,
          width: 100,
          align: 'center',
          customRender: (text) => {
            return text ? text.toFixed(2) : '-'
          }
        },
        {
          title: '备注',
          dataIndex: 'description',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '创建人',
          dataIndex: 'createBy',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '创建时间',
          dataIndex: 'createTime',
          ellipsis: true,
          width: 180,
          align: 'center',
          customRender: (text, row, index) => {
            return text ? moment(text).format("YYYY-MM-DD HH:mm:ss") : "";
          }
        },
        {
          title: '更新时间',
          dataIndex: 'updateTime',
          ellipsis: true,
          width: 180,
          align: 'center',
          customRender: (text, row, index) => {
            return text ? moment(text).format("YYYY-MM-DD HH:mm:ss") : "";
          }
        },
        {
          title: '操作',
          dataIndex: 'operation',
          width: 200,
          fixed: 'right',
          scopedSlots: {customRender: 'operation'},
          align: 'center'
        }
      ]
    }
  },
  filters: {},
  created() {
    this.getList()
  },
  computed: {},
  watch: {},
  methods: {
    /** 查询牲畜档案列表 */
    getList() {
      this.loading = true
      Animals.query(this.queryParam).then(response => {
        this.list = response.data.rows
        this.total = response.data.count
        this.loading = false
      })
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParam.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParam = {
        genCode: undefined,
        name: undefined,
        classifyName: undefined,
        houseName: undefined,
        status: undefined,
        pageNum: 1,
        pageSize: 10
      }
      this.handleQuery()
    },
    onShowSizeChange(current, pageSize) {
      this.queryParam.pageSize = pageSize
      this.getList()
    },
    changeSize(current, pageSize) {
      this.queryParam.pageNum = current
      this.queryParam.pageSize = pageSize
      this.getList()
    },
    onSelectChange(selectedRowKeys, selectedRows) {
      this.selectedRowKeys = selectedRowKeys
      this.selectedRows = selectedRows
      this.ids = this.selectedRows.map(item => item.id)
      this.single = selectedRowKeys.length !== 1
      this.multiple = !selectedRowKeys.length
    },
    toggleAdvanced() {
      this.advanced = !this.advanced
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      var that = this
      const ids = row.id || this.ids
      this.$confirm({
        title: '确认删除所选中数据?',
        content: '当前选中编号为' + ids + '的数据',
        onOk() {
          return Animals.batchRemove(ids)
            .then(() => {
              that.onSelectChange([], [])
              that.getList()
              that.$message.success(
                '删除成功',
                3
              )
            })
        },
        onCancel() {
        }
      })
    },
    /** 导出按钮操作 */
    async exportExcel() {
      this.queryParam.pageNum = 1
      const params = Object.assign({}, this.queryParam);
      await Animals.exportExcel(params);
    },
    /** 获取生长阶段标签 */
    getGrowthStageLabel(stage) {
      const stageMap = {
        1: '幼羊期',
        2: '生长期',
        3: '育肥期'
      }
      return stageMap[stage] || '未设置'
    },
    /** 记录体重按钮操作 */
    handleRecordWeight(record) {
      this.currentAnimal = record
      this.weightForm = {
        weight: null,
        remark: ''
      }
      this.weightModalVisible = true
    },
    /** 提交体重记录 */
    submitWeightRecord() {
      this.$refs.weightForm.validate(valid => {
        if (valid) {
          Animals.addWeightRecord(this.currentAnimal.id, this.weightForm.weight).then(response => {
            this.$message.success('体重记录成功', 3)
            this.weightModalVisible = false
            this.getList()
          }).catch(() => {
            this.$message.error('体重记录失败', 3)
          })
        }
      })
    },
    /** 打开生长阶段配置弹窗 */
    openGrowthStageConfig() {
      this.configModalVisible = true
      this.loadStageConfigList()
    },
    /** 加载生长阶段配置列表 */
    loadStageConfigList() {
      this.configLoading = true
      GrowthStageConfig.list().then(response => {
        this.stageConfigList = response.data.map(item => ({
          ...item,
          editable: false,
          originalData: { ...item }
        }))
        this.configLoading = false
      }).catch(() => {
        this.configLoading = false
        this.$message.error('加载配置失败', 3)
      })
    },
    /** 新增阶段配置 */
    handleAddStageConfig() {
      // 生成新的阶段代码
      const maxCode = this.stageConfigList.reduce((max, item) => {
        return item.stageCode > max ? item.stageCode : max
      }, 0)
      const newConfig = {
        id: 'new_' + Date.now(),
        stageCode: maxCode + 1,
        stageName: '',
        minWeight: 0,
        maxWeight: 100,
        alertThreshold: 10.0,
        sortOrder: this.stageConfigList.length + 1,
        editable: true,
        isNew: true
      }
      this.stageConfigList.push(newConfig)
    },
    /** 编辑阶段配置 */
    editStageConfig(record) {
      record.editable = true
      record.originalData = {
        stageName: record.stageName,
        minWeight: record.minWeight,
        maxWeight: record.maxWeight,
        alertThreshold: record.alertThreshold,
        sortOrder: record.sortOrder
      }
    },
    /** 取消编辑配置 */
    cancelEditConfig(record) {
      if (record.isNew) {
        // 新增的直接移除
        const index = this.stageConfigList.findIndex(item => item.id === record.id)
        if (index > -1) {
          this.stageConfigList.splice(index, 1)
        }
      } else {
        // 编辑的恢复原数据
        record.stageName = record.originalData.stageName
        record.minWeight = record.originalData.minWeight
        record.maxWeight = record.originalData.maxWeight
        record.alertThreshold = record.originalData.alertThreshold
        record.sortOrder = record.originalData.sortOrder
        record.editable = false
      }
    },
    /** 保存阶段配置 */
    saveStageConfig(record) {
      if (!record.stageName || record.stageName.trim() === '') {
        this.$message.warning('请输入阶段名称', 3)
        return
      }
      if (record.minWeight === null || record.minWeight === undefined) {
        this.$message.warning('请输入体重范围下限', 3)
        return
      }
      if (record.maxWeight === null || record.maxWeight === undefined) {
        this.$message.warning('请输入体重范围上限', 3)
        return
      }
      if (record.minWeight >= record.maxWeight) {
        this.$message.warning('体重范围下限必须小于上限', 3)
        return
      }
      if (record.alertThreshold === null || record.alertThreshold === undefined) {
        this.$message.warning('请输入告警阈值', 3)
        return
      }
      const data = {
        stageCode: record.stageCode,
        stageName: record.stageName,
        minWeight: record.minWeight,
        maxWeight: record.maxWeight,
        alertThreshold: record.alertThreshold,
        sortOrder: record.sortOrder
      }
      if (record.isNew) {
        // 新增
        GrowthStageConfig.add(data).then(() => {
          this.$message.success('新增成功', 3)
          this.loadStageConfigList()
        }).catch(() => {
          this.$message.error('新增失败', 3)
        })
      } else {
        // 更新
        data.id = record.id
        GrowthStageConfig.update(data).then(() => {
          this.$message.success('保存成功', 3)
          this.loadStageConfigList()
        }).catch(() => {
          this.$message.error('保存失败', 3)
        })
      }
    },
    /** 删除阶段配置 */
    deleteStageConfig(record) {
      GrowthStageConfig.remove(record.id).then(() => {
        this.$message.success('删除成功', 3)
        this.loadStageConfigList()
      }).catch(() => {
        this.$message.error('删除失败', 3)
      })
    }
  }
}
</script>
