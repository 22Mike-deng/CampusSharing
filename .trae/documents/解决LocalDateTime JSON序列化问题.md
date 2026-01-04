# 解决LocalDateTime JSON序列化问题

## 1. 问题分析

### 错误信息
```
Could not write JSON: Java 8 date/time type `java.time.LocalDateTime` not supported by default: add Module "com.fasterxml.jackson.datatype:jackson-datatype-jsr310" to enable handling (through reference chain: java.util.ArrayList[0]->com.my.campussharing.domain.Material["uploadTime"]); nested exception is com.fasterxml.jackson.databind.exc
```

### 问题原因
- Spring Boot默认的Jackson序列化器不支持Java 8的日期时间类型（LocalDateTime、LocalDate、LocalTime等）
- 项目中使用了Java 8的LocalDateTime类型（如Material实体中的uploadTime字段）
- 缺少jackson-datatype-jsr310依赖来处理Java 8日期时间类型的序列化

## 2. 解决方案

### 方案一：添加jackson-datatype-jsr310依赖

在pom.xml中添加jackson-datatype-jsr310依赖，让Jackson能够处理Java 8的日期时间类型。

### 方案二：配置Jackson ObjectMapper

在Spring Boot配置类中配置Jackson ObjectMapper，注册JavaTimeModule来处理Java 8日期时间类型。

### 方案三：使用@JsonFormat注解

在实体类的LocalDateTime字段上添加@JsonFormat注解，指定序列化格式。

## 3. 最优解决方案

方案一和方案二结合使用是最优的解决方案：
1. 首先添加jackson-datatype-jsr310依赖
2. 然后配置Jackson ObjectMapper，注册JavaTimeModule并设置默认的日期时间格式

这样可以确保所有Java 8日期时间类型都能正确序列化，而且有统一的格式。

## 4. 代码修改方案

### 4.1 添加jackson-datatype-jsr310依赖

在pom.xml中添加以下依赖：
```xml
<dependency>
    <groupId>com.fasterxml.jackson.datatype</groupId>
    <artifactId>jackson-datatype-jsr310</artifactId>
    <version>2.13.5</version>
</dependency>
```

### 4.2 配置Jackson ObjectMapper

创建或修改Jackson配置类，配置ObjectMapper：

```java
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.format.DateTimeFormatter;

@Configuration
public class JacksonConfig {

    /**
     * 配置Jackson ObjectMapper，处理Java 8日期时间类型
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // 注册JavaTimeModule
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // 配置LocalDateTime序列化格式
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        
        objectMapper.registerModule(javaTimeModule);
        
        // 禁用序列化日期为时间戳
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        return objectMapper;
    }
}
```

### 4.3 验证修改

1. 重新编译项目
2. 运行项目
3. 测试相关接口，确认LocalDateTime类型能够正确序列化

## 5. 预期效果

1. 解决LocalDateTime JSON序列化错误
2. 所有Java 8日期时间类型能够正确序列化
3. 日期时间格式统一为"yyyy-MM-dd HH:mm:ss"
4. 不再需要为每个LocalDateTime字段单独添加@JsonFormat注解

## 6. 风险评估

1. **依赖冲突风险**：jackson-datatype-jsr310版本与Spring Boot默认的Jackson版本不兼容
   - 缓解措施：使用与Spring Boot 2.7.6兼容的jackson-datatype-jsr310版本
2. **格式不一致风险**：不同接口返回的日期时间格式不一致
   - 缓解措施：统一配置日期时间格式
3. **性能影响**：添加新的序列化模块可能影响性能
   - 缓解措施：Jackson的序列化性能影响可以忽略不计

## 7. 代码修改范围

1. 修改pom.xml，添加jackson-datatype-jsr310依赖
2. 创建或修改JacksonConfig配置类
3. 无其他文件需要修改

## 8. 测试要点

1. 测试返回LocalDateTime类型的接口
2. 测试Material相关的接口（热门资料、最新资料、资料详情等）
3. 检查返回的JSON中日期时间格式是否正确
4. 检查是否还有序列化错误

通过以上方案，可以彻底解决LocalDateTime JSON序列化问题，确保项目能够正常运行。