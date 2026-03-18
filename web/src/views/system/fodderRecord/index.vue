<template>
  <page-header-wrapper>
    <a-card :bordered="false">
      <!-- 条件搜索 -->
      <div class="table-page-search-wrapper">
        <a-form layout="inline">
          <a-row :gutter="48">

            <a-col :md="8" :sm="24">

              <a-form-item label="出入库编号" prop="genCode">

                <a-input v-model="queryParam.genCode" allow-clear placeholder="请输入出入库编号"/>
              </a-form-item>
            </a-col>

            <a-col :md="8" :sm="24">

              <a-form-item label="饲料" prop="fodderName">

                <a-input v-model="queryParam.fodderName" allow-clear placeholder="请输入饲料"/>
              </a-form-item>
            </a-col>
            <template v-if="advanced">

              <a-col :md="8" :sm="24">

                <a-form-item label="状态" prop="type">

                  <a-select v-model="queryParam.type" allow-clear
                            placeholder="请选择状态" style="width: 100%">

                    <a-select-option v-for="(d, index) in typeOptions" :key="index"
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
        <a-button v-hasPermi="['system:fodderRecord:add']" type="primary"
                  @click="$refs.createForm.handleAdd()">
          <a-icon type="plus"/>
          新增
        </a-button>
        <a-button v-hasPermi="['system:fodderRecord:edit']" :disabled="single" type="primary"
                  @click="$refs.createForm.handleUpdate(undefined, ids)">
          <a-icon type="edit"/>
          修改
        </a-button>
        <a-button v-hasPermi="['system:fodderRecord:remove']" :disabled="multiple" type="danger"
                  @click="handleDelete">
          <a-icon type="delete"/>
          删除
        </a-button>
        <a-button v-hasPermi="['system:fodderRecord:export']" type="primary" @click="exportExcel">
          <a-icon type="download"/>
          导出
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
        :scroll="{ x: 1500, y: 300 }"
        :size="tableSize"
        rowKey="id">

        <span slot="operation" slot-scope="text, record">
          <a-divider v-hasPermi="['system:fodderRecord:list']" type="vertical"/>
          <a v-hasPermi="['system:fodderRecord:list']"
             @click="$refs.createForm.handleDetail(record)">
            详情
          </a>
                          <a-divider v-hasPermi="['system:fodderRecord:edit']" type="vertical"/>
          <a v-hasPermi="['system:fodderRecord:edit']"
             @click="$refs.createForm.handleUpdate(record, undefined)">
            <a-icon type="edit"/>修改
          </a>
                              <a-divider v-hasPermi="['system:fodderRecord:remove']" type="vertical"/>
          <a v-hasPermi="['system:fodderRecord:remove']" @click="handleDelete(record)">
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
    </a-card>
  </page-header-wrapper>
</template>

<script>
import CreateForm from './modules/CreateForm'
import FodderRecord from "@/api/system/fodderRecord";
import moment from "moment";

export default {
  name: 'FodderRecord',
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
      // 状态;1:入库单,2:出库单
      typeOptions: [
        {"dictValue": 1, "dictLabel": "入库单"},
        {"dictValue": 2, "dictLabel": "出库单"},
      ],
      // 查询参数
      queryParam: {
        genCode: null,
        fodderName: null,
        type: null,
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
          title: '出入库编号',
          dataIndex: 'genCode',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '数量',
          dataIndex: 'amount',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '饲料',
          dataIndex: 'fodderName',
          ellipsis: true,
          width: 150,
          align: 'center'
        },
        {
          title: '状态',
          dataIndex: 'type',
          ellipsis: true,
          width: 150,
          align: 'center',
          customRender: (text, record) => {
            if (record.type === 1) {
              return <a-tag color="red">入库单</a-tag>
            } else if (record.type === 2) {
              return <a-tag color="orange">出库单</a-tag>
            }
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
    /** 查询饲料出入库列表 */
    getList() {
      this.loading = true
      FodderRecord.query(this.queryParam).then(response => {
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
        fodderName: undefined,
        type: undefined,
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
          return FodderRecord.batchRemove(ids)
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
      await FodderRecord.exportExcel(params);
    }
  }
}
</script>
