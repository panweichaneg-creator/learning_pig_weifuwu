FROM registry.cn-hangzhou.aliyuncs.com/dockerhub_mirror/java:21-anolis

WORKDIR /app

ARG JAR_FILE=target/behav-biz.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8010

ENTRYPOINT ["java", "-jar", "app.jar"]
