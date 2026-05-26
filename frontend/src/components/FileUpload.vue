<template>
  <div class="file-upload">
    <el-upload
      :action="uploadAction"
      :headers="uploadHeaders"
      :accept="accept"
      :limit="limit"
      :file-list="fileList"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-remove="handleRemove"
      :on-exceed="handleExceed"
      list-type="text"
      drag
    >
      <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
      <div class="el-upload__text">
        将文件拖到此处，或<em>点击上传</em>
      </div>
      <template #tip>
        <div class="el-upload__tip" v-if="accept">
          仅支持 {{ accept }} 文件，单个文件不超过 {{ fileSize }}MB
        </div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'

const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  limit: { type: Number, default: 5 },
  accept: { type: String, default: '' },
  fileSize: { type: Number, default: 10 }
})

const emit = defineEmits(['update:modelValue'])

const uploadAction = computed(() => '/api/common/upload')
const uploadHeaders = computed(() => ({ Authorization: 'Bearer ' + getToken() }))

const fileList = ref([])

watch(
  () => props.modelValue,
  (val) => {
    if (val && val.length > 0) {
      fileList.value = val.map((item) => ({
        name: item.fileName || item.name,
        url: item.url || item.filePath,
        uid: item.uid || item.id || item.url || item.filePath
      }))
    } else {
      fileList.value = []
    }
  },
  { immediate: true }
)

function beforeUpload(file) {
  const isLt = file.size / 1024 / 1024 < props.fileSize
  if (!isLt) {
    ElMessage.error(`文件大小不能超过 ${props.fileSize}MB`)
    return false
  }
  return true
}

function handleSuccess(response, uploadFile, uploadFiles) {
  if (response.code === 200) {
    const uploadedFile = {
      uid: uploadFile.uid,
      name: response.data.fileName || uploadFile.name,
      url: response.data.url || response.data.filePath
    }
    const files = uploadFiles.map((f) => ({
      uid: f.uid,
      name: f.name,
      url: f.url || f.response?.data?.url || f.response?.data?.filePath
    }))
    emit('update:modelValue', files)
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

function handleRemove(uploadFile, uploadFiles) {
  const files = uploadFiles.map((f) => ({
    uid: f.uid,
    name: f.name,
    url: f.url || f.response?.data?.url || f.response?.data?.filePath
  }))
  emit('update:modelValue', files)
}

function handleExceed() {
  ElMessage.warning(`最多上传 ${props.limit} 个文件`)
}
</script>

<style scoped>
.file-upload {
  width: 100%;
}
</style>
