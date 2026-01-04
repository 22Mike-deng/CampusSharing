# 修复Redis序列化中Java 8日期时间类型支持

## 1. 问题分析

### 错误信息
```
Could not write JSON: Java 8 date/time type `java.time.LocalDateTime` not supported by default: add Module "com.fasterxml.jackson.datatype:jackson-datatype-jsr310" to enable handling (through reference chain: java.util.ArrayList[0]->com.my.campussharing.domain.Material["uploadTime"]); nested exception is com.fasterxml.jackson.databind.exc.InvalidDefinitionException: Java 8 date/time type `java.time.LocalDateTime` not supported by default: add Module "com.fasterxml.jackson
```

### 问题原因
- 已经添加了jackson-datatype-jsr310依赖并创建了JacksonConfig配置类，但问题仍然存在
- 检查RedisConfig配置，发现Redis序列化也使用了ObjectMapper
- RedisConfig中的ObjectMapper没有注册JavaTimeModule，无法处理Java 8日期时间类型
- 当Material对象被缓存到Redis时，RedisTemplate尝试序列化LocalDateTime字段失败

## 2. 解决方案

### 方案一：在RedisConfig中注册JavaTimeModule

修改RedisConfig.java，在其ObjectMapper中注册JavaTimeModule，处理Java 8日期时间类型的序列化和反序列化。

### 方案二：统一ObjectMapper配置

让RedisConfig使用我们在JacksonConfig中配置的ObjectMapper，确保所有序列化使用相同的配置。

## 3. 最优解决方案

方案一和方案二结合使用是最优的解决方案：
1. 修改RedisConfig.java，在其ObjectMapper中注册JavaTimeModule
2. 配置Redis的ObjectMapper与JacksonConfig中的配置保持一致

这样可以确保Redis序列化和HTTP请求/响应序列化使用相同的配置，避免不一致的问题。

## 4. 代码修改方案

### 4.1 修改RedisConfig.java

修改RedisConfig.java，在其ObjectMapper中注册JavaTimeModule：

```java
// 在RedisConfig.java中添加以下配置
// 注册JavaTimeModule
javaTimeModule = new JavaTimeModule();
objectMapper.registerModule(javaTimeModule);
// 禁用序列化日期为时间戳
objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
```

### 4.2 统一日期时间格式

确保Redis的ObjectMapper与JacksonConfig中的配置保持一致，使用相同的日期时间格式。

## 5. 代码修改详情

### 5.1 导入必要的包

在RedisConfig.java中导入必要的包：

```java
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
```

### 5.2 修改redisTemplate方法

修改redisTemplate方法，在ObjectMapper中注册JavaTimeModule：

```java
@Bean
public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
    RedisTemplate<String, Object> template = new RedisTemplate<>();
    template.setConnectionFactory(connectionFactory);

    // 使用Jackson2JsonRedisSerializer来序列化和反序列化redis的value值
    Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
    objectMapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
    
    // 注册JavaTimeModule，处理Java 8日期时间类型
    JavaTimeModule javaTimeModule = new JavaTimeModule();
    objectMapper.registerModule(javaTimeModule);
    
    // 禁用序列化日期为时间戳
    objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    
    jackson2JsonRedisSerializer.setObjectMapper(objectMapper);

    // 使用StringRedisSerializer来序列化和反序列化redis的key值
    StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

    // 设置key和value的序列化规则
    template.setKeySerializer(stringRedisSerializer);
    template.setValueSerializer(jackson2JsonRedisSerializer);
    // Hash的key也采用StringRedisSerializer的序列化方式
    template.setHashKeySerializer(stringRedisSerializer);
    // Hash的value采用Jackson2JsonRedisSerializer的序列化方式
    template.setHashValueSerializer(jackson2JsonRedisSerializer);

    template.afterPropertiesSet();
    return template;
}
```

## 6. 预期效果

1. 解决Redis序列化中Java 8日期时间类型不支持的问题
2. 确保Redis序列化和HTTP请求/响应序列化使用相同的配置
3. 所有Java 8日期时间类型都能正确序列化和反序列化
4. 不再出现LocalDateTime JSON序列化错误

## 7. 测试要点

1. 重新编译项目：`mvn clean compile`
2. 运行项目：`mvn spring-boot:run`
3. 测试相关接口，特别是涉及Redis缓存的接口：
   - 热门资料接口：`GET /api/material/hot`
   - 最新资料接口：`GET /api/material/latest`
   - 分类下的资料接口：`GET /api/material/category/{categoryId}`
   - 资料详情接口：`GET /api/material/detail/{id}`
4. 检查返回的JSON数据，确认LocalDateTime字段（如uploadTime）能够正确序列化
5. 检查Redis缓存，确认包含LocalDateTime的对象能够正确序列化到Redis

## 8. 风险评估

1. **依赖冲突风险**：已经添加了jackson-datatype-jsr310依赖，不会出现依赖冲突
2. **配置不一致风险**：统一了Redis序列化和HTTP序列化的配置，避免了配置不一致的问题
3. **性能影响**：添加JavaTimeModule对性能的影响可以忽略不计
4. **兼容性风险**：修改后的配置与现有代码兼容，不会影响现有功能

通过以上方案，可以彻底解决Redis序列化中Java 8日期时间类型支持的问题，确保包含LocalDateTime字段的对象能够正确序列化和反序列化。