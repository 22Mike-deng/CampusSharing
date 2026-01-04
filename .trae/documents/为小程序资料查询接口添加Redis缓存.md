# 为小程序资料查询接口添加Redis缓存

## 1. Redis缓存对小程序的作用

### 性能优化
- **减少数据库压力**：小程序高频访问的接口（如热门资料、最新资料）通过缓存直接返回结果，降低数据库查询压力
- **提高响应速度**：缓存读取速度远快于数据库查询，提升小程序用户体验
- **支持高并发**：缓存可以轻松处理大量并发请求，避免数据库连接池耗尽

### 用户体验提升
- **更快的页面加载**：首页热门资料、分类列表等页面加载速度提升
- **更流畅的交互体验**：资料详情页打开速度更快
- **更好的网络环境适应性**：缓存减轻了网络传输压力，在弱网环境下也能快速响应

### 系统稳定性
- **降低系统崩溃风险**：减少数据库负载，提高系统整体稳定性
- **容错机制**：在数据库暂时不可用时，缓存可以作为临时数据源

## 2. 缓存策略设计

### 适合缓存的接口
| 接口 | 缓存键格式 | 过期时间 | 备注 |
|------|------------|----------|------|
| 热门资料 | `material:hot:{limit}` | 30分钟 | 按浏览次数和下载次数排序 |
| 最新资料 | `material:latest:{limit}` | 30分钟 | 按上传时间排序 |
| 分类下的资料 | `material:category:{categoryId}` | 30分钟 | 按分类ID查询 |
| 资料详情 | `material:detail:{id}` | 30分钟 | 按资料ID查询 |
| 用户上传的资料 | `material:user:{userId}` | 30分钟 | 按用户ID查询 |

### 不适合缓存的接口
- 资料搜索接口：查询条件多样，缓存命中率低
- 实时统计接口：需要最新数据
- 事务性操作：需要保证数据一致性

## 3. 代码修改方案

### 3.1 修改MaterialServiceImpl

1. **注入RedisService**
2. **添加缓存前缀常量**
3. **为查询方法添加缓存**
4. **为更新方法添加缓存清除逻辑**

### 3.2 具体修改点

#### 注入RedisService
```java
@Autowired
private RedisService redisService;

// 资料缓存前缀
private static final String MATERIAL_CACHE_PREFIX = "material:";
```

#### 热门资料方法
```java
@Override
public List<Material> getHotMaterials(Integer limit) {
    String cacheKey = MATERIAL_CACHE_PREFIX + "hot:" + limit;
    List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
    if (cachedMaterials != null) {
        return cachedMaterials;
    }
    List<Material> hotMaterials = materialMapper.getHotMaterials(limit);
    redisService.setCache(cacheKey, hotMaterials, 1800);
    return hotMaterials;
}
```

#### 最新资料方法
```java
@Override
public List<Material> getLatestMaterials(Integer limit) {
    String cacheKey = MATERIAL_CACHE_PREFIX + "latest:" + limit;
    List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
    if (cachedMaterials != null) {
        return cachedMaterials;
    }
    List<Material> latestMaterials = materialMapper.getLatestMaterials(limit);
    redisService.setCache(cacheKey, latestMaterials, 1800);
    return latestMaterials;
}
```

#### 资料详情方法
```java
@Override
public Material getMaterialById(Integer id) {
    String cacheKey = MATERIAL_CACHE_PREFIX + "detail:" + id;
    Material cachedMaterial = (Material) redisService.getCache(cacheKey);
    if (cachedMaterial != null) {
        return cachedMaterial;
    }
    Material material = materialMapper.getMaterialById(id);
    if (material != null) {
        redisService.setCache(cacheKey, material, 1800);
    }
    return material;
}
```

#### 分类下的资料方法
```java
@Override
public List<Material> getMaterialsByCategoryId(Integer categoryId) {
    String cacheKey = MATERIAL_CACHE_PREFIX + "category:" + categoryId;
    List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
    if (cachedMaterials != null) {
        return cachedMaterials;
    }
    List<Material> materials = materialMapper.getMaterialsByCategoryId(categoryId);
    redisService.setCache(cacheKey, materials, 1800);
    return materials;
}
```

#### 用户上传的资料方法
```java
@Override
public List<Material> getUserUploadedMaterials(Integer userId) {
    String cacheKey = MATERIAL_CACHE_PREFIX + "user:" + userId;
    List<Material> cachedMaterials = (List<Material>) redisService.getCache(cacheKey);
    if (cachedMaterials != null) {
        return cachedMaterials;
    }
    List<Material> materials = materialMapper.getUserUploadedMaterials(userId);
    redisService.setCache(cacheKey, materials, 1800);
    return materials;
}
```

#### 缓存清除逻辑
在以下方法中添加缓存清除：
- `addMaterial()`：清除最新资料缓存
- `updateMaterial()`：清除资料详情和相关列表缓存
- `deleteMaterial()`：清除资料详情和相关列表缓存
- `incrementDownloadCount()`：清除热门资料缓存
- `incrementViewCount()`：清除热门资料缓存

### 3.3 缓存清除工具方法
```java
/**
 * 清除资料相关的所有缓存
 */
private void clearMaterialCache() {
    // 清除热门资料缓存
    redisService.deleteCache(MATERIAL_CACHE_PREFIX + "hot:");
    // 清除最新资料缓存
    redisService.deleteCache(MATERIAL_CACHE_PREFIX + "latest:");
    // 清除分类资料缓存
    redisService.deleteCache(MATERIAL_CACHE_PREFIX + "category:");
}

/**
 * 清除指定资料的缓存
 * @param materialId 资料ID
 */
private void clearMaterialDetailCache(Integer materialId) {
    // 清除资料详情缓存
    redisService.deleteCache(MATERIAL_CACHE_PREFIX + "detail:" + materialId);
}

/**
 * 清除用户上传的资料缓存
 * @param userId 用户ID
 */
private void clearUserMaterialsCache(Integer userId) {
    redisService.deleteCache(MATERIAL_CACHE_PREFIX + "user:" + userId);
}
```

## 4. 预期效果

1. **性能提升**：小程序端资料查询接口响应时间从几百毫秒降低到几毫秒
2. **数据库压力降低**：热门接口的数据库查询次数大幅减少
3. **用户体验提升**：小程序页面加载速度更快，交互更流畅
4. **系统稳定性提高**：降低了数据库崩溃的风险

## 5. 测试要点

1. **缓存命中率**：监控缓存命中率，确保缓存有效
2. **缓存一致性**：测试资料更新后，缓存是否及时更新
3. **性能测试**：对比添加缓存前后的响应时间
4. **并发测试**：测试高并发情况下的系统表现
5. **容错测试**：测试缓存失效或Redis不可用时，系统是否正常工作

## 6. 代码修改范围

- `MaterialServiceImpl.java`：添加Redis缓存支持
- 无其他文件需要修改

## 7. 风险评估

1. **缓存一致性风险**：资料更新后，缓存未及时清除，导致用户看到旧数据
   - 缓解措施：在所有资料更新操作中添加缓存清除逻辑

2. **缓存雪崩风险**：大量缓存同时过期，导致数据库压力骤增
   - 缓解措施：为不同缓存设置不同的过期时间，避免同时过期

3. **缓存穿透风险**：恶意请求不存在的资料ID，导致缓存失效，直接请求数据库
   - 缓解措施：对不存在的资料也进行缓存，设置较短的过期时间

4. **缓存占用内存过大风险**：缓存大量资料，导致Redis内存占用过高
   - 缓解措施：设置合理的缓存过期时间，定期清理过期缓存

通过以上方案，可以为小程序资料查询接口添加高效、可靠的Redis缓存支持，提升小程序的性能和用户体验。