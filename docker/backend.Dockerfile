# 构建阶段
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# 复制pom文件
COPY backend/pom.xml .

# 下载依赖
RUN mvn dependency:go-offline -B

# 复制源代码
COPY backend/src ./src

# 构建应用
RUN mvn clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 安装必要的工具
RUN apk add --no-cache tzdata curl && \
    cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo "Asia/Shanghai" > /etc/timezone && \
    apk del tzdata

# 创建非root用户
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# 复制构建的jar文件
COPY --from=build /app/target/*.jar app.jar

# 创建必要的目录
RUN mkdir -p /app/logs /app/uploads && \
    chown -R spring:spring /app

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]

# 默认使用生产环境配置
CMD ["--spring.profiles.active=prod"]