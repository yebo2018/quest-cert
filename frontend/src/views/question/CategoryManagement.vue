<template>
  <div class="category-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" size="small" @click="showAdd(0)">新增顶级分类</el-button>
        </div>
      </template>

      <el-tree
        :data="categoryTree"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        default-expand-all
      >
        <template #default="{ data }">
          <span class="tree-node">
            <span>{{ data.name }}</span>
            <span class="tree-actions">
              <el-button size="small" type="primary" link @click.stop="showAdd(data.id)">添加子分类</el-button>
              <el-button size="small" type="warning" link @click.stop="showEdit(data)">编辑</el-button>
              <el-button size="small" type="danger" link @click.stop="handleDelete(data)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="dialogForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="dialogForm.name" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dialogForm.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, reactive, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/question'

  const categoryTree = ref<any[]>([])
  const dialogVisible = ref(false)
  const editingId = ref<number | null>(null)
  const dialogForm = reactive({ name: '', parentId: 0, sort: 0 })

  async function loadTree() {
    const res: any = await getCategoryTree()
    categoryTree.value = res.data
  }

  function showAdd(parentId: number) {
    editingId.value = null
    dialogForm.name = ''
    dialogForm.parentId = parentId
    dialogForm.sort = 0
    dialogVisible.value = true
  }

  function showEdit(data: any) {
    editingId.value = data.id
    dialogForm.name = data.name
    dialogForm.sort = data.sort || 0
    dialogVisible.value = true
  }

  async function handleSubmit() {
    if (!dialogForm.name.trim()) { ElMessage.warning('名称不能为空'); return }
    if (editingId.value) {
      await updateCategory(editingId.value, { name: dialogForm.name, sort: dialogForm.sort })
      ElMessage.success('更新成功')
    } else {
      await createCategory({ name: dialogForm.name, parentId: dialogForm.parentId, sort: dialogForm.sort })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadTree()
  }

  async function handleDelete(data: any) {
    await ElMessageBox.confirm(`确定删除分类"${data.name}"吗？`, '确认', { type: 'warning' })
    await deleteCategory(data.id)
    ElMessage.success('删除成功')
    loadTree()
  }

  onMounted(loadTree)
</script>

<style scoped>
  .card-header { display: flex; justify-content: space-between; align-items: center; }
  .tree-node { flex: 1; display: flex; justify-content: space-between; align-items: center; padding-right: 8px; }
  .tree-actions { margin-left: 20px; }
</style>
