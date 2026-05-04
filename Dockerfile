# 1. 자바 17 환경의 베이스 이미지 설정
FROM eclipse-temurin:17-jdk-alpine
LABEL authors="hvirus"

# 2. JAR 파일을 컨테이너 내부로 복사
# Gradle은 build/libs/ 폴더에 jar가 생성됩니다.
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} Inventory-0.0.1-SNAPSHOT.jar

# 포트 설정 (기본 3306) 웹은: 8080으로 설정
EXPOSE 8080


# 4. 앱 실행 명령어
ENTRYPOINT ["java", "-Dspring.profiles.active=prod",  "-jar", "Inventory-0.0.1-SNAPSHOT.jar"]

