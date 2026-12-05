<template>
  <span class="status-badge" :class="`status-badge--${variant}`">
    {{ label }}
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { statusBadgeVariant, statusLabel, type BadgeKind, type StatusKind } from '@/utils/status'

const props = defineProps<{

  kind: BadgeKind
  value?: string | null
}>()

const label = computed(() => statusLabel(props.kind as StatusKind, props.value))
const variant = computed(() => statusBadgeVariant(props.kind, props.value))
</script>

<style scoped>
.status-badge {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
  line-height: 1.5;
  white-space: nowrap;
}

.status-badge--success { background: #dcfce7; color: #166534; }
.status-badge--warning { background: #fef3c7; color: #92400e; }
.status-badge--danger { background: #fee2e2; color: #991b1b; }
.status-badge--primary { background: #dbeafe; color: #1e40af; }
.status-badge--info { background: #e0f2fe; color: #075985; }
.status-badge--neutral { background: #f1f5f9; color: #475569; }
</style>