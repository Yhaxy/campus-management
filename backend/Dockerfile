# ===== 构建阶段 =====
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
# 先单独拷贝 pom 下载依赖，利用 Docker 层缓存加速重复构建
RUN mvn -q dependency:go-offline
COPY src ./src
# 运行单元测试并打包（测试失败则构建失败）
RUN mvn -q clean package

# ===== 运行阶段 =====
FROM eclipse-temurin:17-jre
WORKDIR /app
# 仅拷贝运行所需 jar，镜像最小化
COPY --from=build /build/target/campus-management-backend-*.jar app.jar
CMD ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
