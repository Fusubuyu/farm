<template>
  <a-dropdown v-if="nickname" placement="bottomRight">
    <span class="ant-pro-account-avatar">
      <a-avatar :src="avatar" class="antd-pro-global-header-index-avatar" size="small"/>
      <span>{{ nickname }}</span>
    </span>
    <template v-slot:overlay>
      <a-menu :selected-keys="[]" class="ant-pro-drop-down menu">
        <a-menu-item v-if="menu" key="center" @click="handleToCenter">
          <a-icon type="user"/>
          个人中心
        </a-menu-item>
        <a-menu-item v-if="menu" key="settings" @click="handleToSettings">
          <a-icon type="setting"/>
          个人设置
        </a-menu-item>
        <a-menu-divider v-if="menu"/>
        <a-menu-item key="logout" @click="handleLogout">
          <a-icon type="logout"/>
          退出登录
        </a-menu-item>
      </a-menu>
    </template>
  </a-dropdown>
  <span v-else>
    <a-spin :style="{ marginLeft: 8, marginRight: 8 }" size="small"/>
  </span>
</template>

<script>
import {mapGetters} from 'vuex'

export default {
  name: 'AvatarDropdown',
  props: {
    menu: {
      type: Boolean,
      default: true
    }
  },
  computed: {
    ...mapGetters([
      'avatar',
      'nickname'
    ])
  },
  methods: {
    handleToCenter() {
      this.$router.push({path: '/account/center'})
    },
    handleToSettings() {
      this.$router.push({path: '/account/settings'})
    },
    handleLogout() {
      return this.$store.dispatch('Logout').then(() => {
        location.href = '/index'
      })
    }
  }
}
</script>

<style lang="less" scoped>
.ant-pro-drop-down {
  /deep/ .action {
    margin-right: 8px;
  }

  /deep/ .ant-dropdown-menu-item {
    min-width: 160px;
  }
}
</style>
