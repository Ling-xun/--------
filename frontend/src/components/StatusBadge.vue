<script setup>
defineProps({
  label: { type: String, required: true },
  tone: { type: String, default: 'neutral' }
})
</script>

<template>
  <span class="badge" :class="tone">{{ label }}</span>
</template>
