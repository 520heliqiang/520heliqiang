<template>
  <div class="title">
    {{ title }}
  </div>
</template>
<script lang="ts" setup>
withDefaults(
  defineProps<{
    title: string
  }>(),
  {
    title: '',
  },
)
</script>

<style lang="scss" scoped>
.title {
  font-size: 16px;
  font-weight: 600;
  position: relative;
  padding-left: 10px;
  color: #000;

  &::after {
    content: '';
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 5px;
    height: 80%;
    background: rgba(22, 93, 255);
  }
}
</style>
