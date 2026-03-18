<template>
  <a-modal :footer="this.formType === 3 ? null : undefined" :label-col="4" :visible="open" :wrapper-col="14" width="40%"
           @cancel="onClose" @ok="submitForm">
    <a-divider orientation="left">
      <b>{{ formTitle }}</b>
    </a-divider>
    <a-form-model ref="form" :model="form" :rules="rules">

      <a-form-model-item v-if="this.formType === 1" label="饲料" prop="fodderId">
        <a-select
          v-if="this.formType === 1"
          v-model="form.fodderId"
          :default-active-first-option="false"
          :filter-option="false"
          :not-found-content="null"
          :show-arrow="false"
          :value="fodderValue"
          placeholder="请输入饲料关键字进行搜索"
          show-search
          style="width: 400px"
          @change="handleFodderChange"
          @search="handleFodderSearch"
        >
          <a-select-option v-for="d in fodderList" :key="d.id">
            {{ d.name }}
          </a-select-option>
        </a-select>
      </a-form-model-item>
      <a-form-model-item v-else label="饲料" prop="fodderName">
        <a-input v-model="form.fodderName" :disabled="true" placeholder="请输入饲料"/>
      </a-form-model-item>
      <a-form-model-item label="数量" prop="amount">
        <a-input-number v-model="form.amount" :disabled="this.formType === 3" :min="1" :precision=0
                        placeholder="请输入数量(整数)"
                        style="width: 200px"/>
      </a-form-model-item>
      <a-form-model-item label="状态" prop="type">
        <a-select v-model="form.type" :disabled="this.formType === 3" placeholder="请选择状态">
          <a-select-option v-for="(d, index) in typeOptions" :key="index" :value="d.dictValue">{{
              d.dictLabel
            }}
          </a-select-option>
        </a-select>
      </a-form-model-item>
      <a-form-model-item label="备注" prop="description">
        <a-input v-model="form.description" :disabled="this.formType === 3" allow-clear placeholder="请输入内容"
                 type="textarea"/>
      </a-form-model-item>
    </a-form-model>
  </a-modal>
</template>

<script>
import Fodder from "@/api/system/fodder";
import FodderRecord from "@/api/system/fodderRecord";

export default {
  name: 'CreateForm',
  props: {},
  components: {},
  data() {
    return {
      loading: false,
      formTitle: '',
      // 表单参数
      form: {
        id: null,
        amount: null,
        fodderName: null,
        fodderId: null,
        type: null,
        description: null,
      },
      fodderList: [],
      fodderValue: [],
      // 备注
      typeOptions: [
        {"dictValue": 1, "dictLabel": "入库单"},
        {"dictValue": 2, "dictLabel": "出库单"},
      ],
      // 1增加,2修改,3详情
      formType: 1,
      open: false,
      rules: {
        fodderId: [
          {required: true, message: '饲料不能为空', trigger: 'blur'}
        ],
        type: [
          {required: true, message: '状态;1:入库单,2:出库单不能为空', trigger: 'change'}
        ]
      }
    }
  },
  filters: {},
  created() {
    this.handleFodderSearch(null);
  },
  computed: {},
  watch: {},
  mounted() {
  },
  methods: {
    handleFodderSearch(value) {
      Fodder.query({"name": value}).then(response => {
        this.fodderList = response.data.rows
      })
    },
    handleFodderChange(value) {
      this.value = value;
      Fodder.query({"name": value}).then(response => {
        this.fodderList = response.data.rows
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
      this.form = {
        id: null,
        amount: null,
        fodderName: null,
        type: null,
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
      FodderRecord.get(id).then(response => {
        this.form = response.data
        this.open = true
        this.formTitle = '修改'
      })
    },
    /** 详情按钮操作 */
    handleDetail(row) {
      this.reset()
      this.formType = 3
      FodderRecord.get(row.id).then(response => {
        this.form = response.data
        this.open = true
        this.formTitle = '详情'
      })
    },
    /** 提交按钮 */
    submitForm: function () {
      this.$refs.form.validate(valid => {
        if (valid) {


          if (this.form.id !== undefined && this.form.id !== null) {

            FodderRecord.update(this.form.id, this.form).then(response => {
              this.$message.success(
                '修改成功',
                3
              )
              this.open = false
              this.$emit('ok')
            })
          } else {
            FodderRecord.create(this.form).then(response => {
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
