<template>
  <div>
    <template>
      <a-carousel autoplay>
        <!--        修改注意事项        -->
        <!--    1、这里是首页图片轮播，默认是4张，可以自行在底下复制一行新增    -->
        <!--    2、图片下载后放在web/src/assets目录下，跟 image1.jpeg放在一起   -->
        <!--    3、图片高度建议500，宽度最好大于800，这样展示的效果会好看一点   -->
        <img src="~@/assets/image1.jpeg">
        <img src="~@/assets/image2.jpeg">
        <img src="~@/assets/image3.jpeg">
        <img src="~@/assets/image4.jpeg">
      </a-carousel>
    </template>
  </div>
</template>

<script>
import {Carousel} from 'ant-design-vue'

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
      previewimgs: ['https://gimg2.baidu.com/image_search/src=http%3A%2F%2Fpic.jj20.com%2Fup%2Fallimg%2F1111%2F0Q91Q50307%2F1PQ9150307-8.jpg&refer=http%3A%2F%2Fpic.jj20.com&app=2002&size=f9999,10000&q=a80&n=0&g=0n&fmt=jpeg?sec=1644901948&t=3edd039cea3bae5e4635f01d777db368'
        , 'https://gimg2.baidu.com/image_search/src=http%3A%2F%2Fimg.jj20.com%2Fup%2Fallimg%2F911%2F0R415123342%2F150R4123342-6-1200.jpg&refer=http%3A%2F%2Fimg.jj20.com&app=2002&size=f9999,10000&q=a80&n=0&g=0n&fmt=jpeg?sec=1644901948&t=4ff62d53b8799845c2f341acedf00a95',
        'https://gimg2.baidu.com/image_search/src=http%3A%2F%2Fpic.jj20.com%2Fup%2Fallimg%2F911%2F111G5133543%2F15111G33543-1.jpg&refer=http%3A%2F%2Fpic.jj20.com&app=2002&size=f9999,10000&q=a80&n=0&g=0n&fmt=jpeg?sec=1644901948&t=6b2a910a3f9169dfccf5c9fb29dfb42c']
    };
  },
  created() {
  },
  components: {
    'a-carousel': Carousel
  },
  computed: {},
  methods: {}
};
</script>


<style scoped>
.ant-carousel >>> .slick-slide {
  text-align: center;
  height: 500px;
  line-height: 160px;
  background: #364d79;
  overflow: hidden;
}

.ant-carousel >>> .slick-slide h3 {
  color: #fff;
}
</style>
