FROM registry.cn-hangzhou.aliyuncs.com/dockerhub_mirror/java:21-anolis

WORKDIR /app

ARG JAR_FILE=target/mkt-biz.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8030

ENTRYPOINT ["java", "-jar", "app.jar"]