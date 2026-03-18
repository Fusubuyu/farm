<template>
  <div v-if="randomKey" :key="Math.random()" class="clearfix">
    <a-upload
      :action="uploadImgUrl"
      :before-upload="beforeUpload"
      :default-file-list="defaultFiles"
      :disabled="isDisabled"
      :headers="headers"
      :list-type="type == 'image' ? 'picture-card' : 'picture'"
      :show-upload-list="true"
      @change="handleChange"
      @preview="handlePreview"
    >
      <img v-if="value && type == 'image'" :src="value" alt="avatar"/>
      <div v-if="type == 'file'">
        <a-button>
          <a-icon type="upload"/>
          上传
        </a-button>
      </div>
      <div v-if="value == '' || value == null">
        <span v-if="type == 'image'">
          <a-icon :type="loading ? 'loading' : 'plus'"/>
          <div class="ant-upload-text">
            上传
          </div>
        </span>
      </div>
    </a-upload>
    <a-modal :footer="null" :visible="previewVisible" @cancel="handleCancel">
      <img :src="previewImage" alt="example" style="width: 100%"/>
    </a-modal>
    <span v-if="value && type == 'file'">
      <br>
      <a :href="value" target="_blank">{{ value }}</a>
    </span>
  </div>
  <div v-else :key="1" class="clearfix">
    <a-upload
      :action="uploadImgUrl"
      :before-upload="beforeUpload"
      :default-file-list="defaultFiles"
      :disabled="isDisabled"
      :headers="headers"
      :list-type="type == 'image' ? 'picture-card' : 'picture'"
      :show-upload-list="true"
      @change="handleChange"
      @preview="handlePreview"
    >
      <img v-if="value && type == 'image'" :src="value" alt="avatar"/>
      <div v-if="type == 'file'">
        <a-button>
          <a-icon type="upload"/>
          上传
        </a-button>
      </div>
      <div v-if="value == '' || value == null">
        <span v-if="type == 'image'">
          <a-icon :type="loading ? 'loading' : 'plus'"/>
          <div class="ant-upload-text">
            上传
          </div>
        </span>
      </div>
    </a-upload>
    <a-modal :footer="null" :visible="previewVisible" @cancel="handleCancel">
      <img :src="previewImage" alt="example" style="width: 100%"/>
    </a-modal>
    <span v-if="value && type == 'file'">
      <br>
      <a :href="value" target="_blank">{{ value }}</a>
    </span>
  </div>
</template>

<script>
import storage from 'store'
import {ACCESS_TOKEN} from '@/store/mutation-types'

export default {
  name: 'ImageUpload',
  props: {
    value: {
      type: String,
      default: ''
    },
    type: {
      type: String,
      default: 'image'
    },
    count: {
      type: Number,
      default: 1
    },
    randomKey: {
      type: Boolean,
      default: true
    },
    defaultFiles: {
      type: Array,
      default: () => []
    },
    isDisabled: {
      type: Boolean,
      default: false
    },
  },
  components: {},
  data() {
    return {
      loading: false,
      open: false,
      previewVisible: false,
      imageIds: [],
      previewImage: '',
      uploadImgUrl: process.env.VUE_APP_BASE_API + '/common/upload',
      headers: {
        Authorization: 'Bearer ' + storage.get(ACCESS_TOKEN)
      }
    }
  },
  mounted() {
  },
  methods: {
    getBase64(file) {
      return new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.readAsDataURL(file);
        reader.onload = () => resolve(reader.result);
        reader.onerror = error => reject(error);
      });
    },
    handleCancel() {
      this.previewVisible = false
    },
    async handlePreview(file) {
      if (!file.url && !file.preview) {
        file.preview = await this.getBase64(file.originFileObj);
      }
      this.previewImage = file.url || file.preview;
      this.previewVisible = true;
    },
    async handleChange(info) {
      // if (info.file.status === 'uploading') {
      //   this.loading = true
      //   return
      // }
      if (info.file.status === 'done') {
        if (info.file.response.code !== 200) {
          this.$message.error('上传失败' + info.file.response.msg)
          this.loading = false
          return
        }
        this.loading = false
        this.$emit('input', info.file.response.url)
      }
      const ids = [];
      for (let file of info.fileList) {
        if (file.id) {
          ids.push(file.id)
        } else if (file.response) {
          ids.push(file.response.data)
        }
      }
      this.imageIds = ids;
    },
    beforeUpload(file) {
      // 文件类型(file.type)、大小限制(file.size)
      const isLt5M = file.size / 1024 / 1024 < 5
      if (!isLt5M) {
        this.$message.error('图片大小限制 5MB!')
      }
      return isLt5M
    }
  }
}
</script>
<style lang="less" scoped>
img {
  width: 472px;
  height: 472px;
}
</style>
