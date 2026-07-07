const request = require('./request.js')

function loadCategories(type) {
  return request.get('/api/category/list', { type }).then(list => (list || []).map(item => ({
    id: Number(item.id),
    name: item.name || '未命名分类'
  })))
}

function categoryName(categories, categoryId) {
  const id = Number(categoryId)
  const category = (categories || []).find(item => Number(item.id) === id)
  return category ? category.name : '请选择分类'
}

module.exports = {
  loadCategories,
  categoryName
}
