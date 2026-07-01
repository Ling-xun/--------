<script setup>
// 状态标签组件：通过 tone 控制不同业务状态的颜色。
defineProps({
  label: { type: String, required: true },
  tone: { type: String, default: 'neutral' }
})
</script>

<template>
  <span class="badge" :class="tone">{{ label }}</span>
</template>
