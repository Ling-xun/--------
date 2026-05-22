<script setup>
import { X } from 'lucide-vue-next'

defineProps({
  title: { type: String, required: true }
})

defineEmits(['close'])
</script>

<template>
  <Teleport to="body">
    <div class="modal-mask" role="dialog" aria-modal="true">
      <section class="modal-panel">
        <div class="modal-head">
          <h3>{{ title }}</h3>
          <button class="btn icon" type="button" title="关闭" @click="$emit('close')">
            <X :size="18" />
          </button>
        </div>
        <slot />
      </section>
    </div>
  </Teleport>
</template>
