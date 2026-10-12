# 多阶段构建:第一阶段用 Maven 编译,第二阶段仅保留 JRE 运行时,减小镜像体积
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# 先只拷贝 POM 文件下载依赖,利用 Docker 层缓存加速后续构建
COPY pom.xml .
COPY java-common/pom.xml java-common/
COPY java-framework/pom.xml java-framework/
COPY java-module-system/pom.xml java-module-system/
COPY java-server/pom.xml java-server/
RUN mvn -B dependency:go-offline || true

# 拷贝源码并打包
COPY java-common java-common
COPY java-framework java-framework
COPY java-module-system java-module-system
COPY java-server java-server
RUN mvn -B clean package -DskipTests

# ---- 运行阶段 ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/java-server/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT [ "java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar" ]
