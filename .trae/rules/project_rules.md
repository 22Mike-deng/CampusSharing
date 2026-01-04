1.项目运行工具是IDEA
2.IDEA配有Lombok和MybatisX插件
3.项目数据库是MySQL
4.不要改变我原有的注释，例如/**
    * @author 26440
    * @description 针对表【category(分类表)】的数据库操作Mapper
    * @createDate 2025-11-06 16:39:33
    * @Entity com.my.campussharing.domain.Category
    */，可以根据需要添加其他注释，例如@param、@return、@updateDate等
5.使用mybatis plus 条件构造器进行数据库操作，例如：
    ```java
    // 示例：根据分类名称查询分类列表
    QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq("name", "category1");
    List<Category> categoryList = categoryMapper.selectList(queryWrapper);
    // 示例：根据分类名称更新分类
    Category category = new Category();
    category.setName("newCategoryName");
    UpdateWrapper<Category> updateWrapper = new UpdateWrapper<>();
    updateWrapper.eq("name", "category1");
    categoryMapper.update(category, updateWrapper);
    // 示例：根据分类名称删除分类
    DeleteWrapper<Category> deleteWrapper = new DeleteWrapper<>();
    deleteWrapper.eq("name", "category1");
    categoryMapper.delete(deleteWrapper);
    // 示例：根据分类名称查询分类数量
    Long count = categoryMapper.selectCount(queryWrapper);
    ```

6. 密码使用MD5加密存储和验证
7. 不需要执行后端运行，只需要执行前端运行即可