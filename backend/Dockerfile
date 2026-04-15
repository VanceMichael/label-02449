# 多阶段构建 - 支持 ARM64 和 AMD64
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /app

# 复制 pom.xml 并下载依赖
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码并构建
COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段 - 使用 Tomcat 10 (支持 Jakarta EE)
FROM tomcat:10.1-jdk17-temurin

# 删除默认应用
RUN rm -rf /usr/local/tomcat/webapps/*

# 复制构建产物
COPY --from=builder /app/target/score-management.war /usr/local/tomcat/webapps/ROOT.war

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 暴露端口
EXPOSE 8080

# 启动 Tomcat
CMD ["catalina.sh", "run"]
