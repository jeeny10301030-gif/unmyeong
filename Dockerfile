# ===== 배포용 이미지 (Render 무료 웹 서비스) =====
# 1단계: 소스로 실행용 jar 만들기
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
# Windows 에서 저장한 gradlew 는 줄바꿈(CRLF) 때문에 리눅스에서 실행이 안 될 수 있다 → 고친다
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew bootJar -x test --no-daemon

# 2단계: jar 만 담은 가벼운 실행 이미지
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*-SNAPSHOT.jar app.jar
# 무료 서버는 메모리가 작아서(512MB 안팎) JVM 이 쓸 메모리를 줄여 둔다
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
# Render 가 정해 주는 포트(PORT 환경 변수)로 켜진다 (application.properties 의 server.port)
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
