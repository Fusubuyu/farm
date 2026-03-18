<template>
  <a-modal :footer="this.formType === 3 ? null : undefined" :label-col="4" :visible="open" :wrapper-col="14" width="40%"
           @cancel="onClose" @ok="submitForm">
    <a-divider orientation="left">
      <b>{{ formTitle }}</b>
    </a-divider>
    <a-form-model ref="form" :model="form" :rules="rules">
      <a-form-model-item label="名称" prop="name">
        <a-input v-model="form.name" :disabled="this.formType === 3" placeholder="请输入名称"/>
      </a-form-model-item>
      <a-form-model-item label="备注" prop="description">
        <a-input v-model="form.description" :disabled="this.formType === 3" allow-clear placeholder="请输入内容"
                 type="textarea"/>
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
    </a-form-model>
  </a-modal>
</template>

<script>
import Classify from "@/api/system/classify";

export default {
  name: 'CreateForm',
  props: {},
  components: {},
  data() {
    return {
      loading: false,
      imageList: [],
      formTitle: '',
      // 表单参数
      form: {
        id: null,
        name: null,
        imageIds: null,
        description: null,
      },
      // 1增加,2修改,3详情
      formType: 1,
      open: false,
      rules: {
        name: [
          {required: true, message: '名称不能为空', trigger: 'blur'}
        ]
      }
    }
  },
  filters: {},
  created() {
  },
  computed: {},
  watch: {},
  mounted() {
  },
  methods: {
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
        name: null,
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
      Classify.get(id).then(response => {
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
      Classify.get(row.id).then(response => {
        this.form = response.data
        this.imageList = response.data.imageList;
        this.open = true
        this.formTitle = '详情'
      })
    },
    /** 提交按钮 */
    submitForm: function () {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.form.imageIds = this.$refs.imageUpload.imageIds;


          if (this.form.id !== undefined && this.form.id !== null) {

            Classify.update(this.form.id, this.form).then(response => {
              this.$message.success(
                '修改成功',
                3
              )
              this.open = false
              this.$emit('ok')
            })
          } else {
            Classify.create(this.form).then(response => {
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
