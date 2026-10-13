# 通用多阶段构建:通过 --build-arg MODULE=<模块名> 打包任意服务模块
# 例:docker build --build-arg MODULE=java-gateway -t java-pro-gateway .
FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE=java-server
WORKDIR /build

# 先只拷贝全部 POM 下载依赖,利用 Docker 层缓存加速后续构建
COPY pom.xml .
COPY java-common/pom.xml java-common/
COPY java-framework/pom.xml java-framework/
COPY java-api/pom.xml java-api/
COPY java-module-auth/pom.xml java-module-auth/
COPY java-module-system/pom.xml java-module-system/
COPY java-server/pom.xml java-server/
COPY java-gateway/pom.xml java-gateway/
COPY java-auth/pom.xml java-auth/
COPY java-system/pom.xml java-system/
RUN mvn -B dependency:go-offline || true

# 拷贝全部源码,构建目标模块及其依赖模块
COPY . .
RUN mvn -B clean package -DskipTests -pl ${MODULE} -am

# ---- 运行阶段 ----
FROM eclipse-temurin:17-jre
ARG MODULE=java-server
WORKDIR /app
COPY --from=build /build/${MODULE}/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT [ "java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar" ]
