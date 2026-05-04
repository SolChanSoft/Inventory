# 1. 자바 17 환경의 베이스 이미지 설정
FROM eclipse-temurin:17-jdk-alpine
LABEL authors="hvirus"

# 2. JAR 파일을 컨테이너 내부로 복사
# Gradle은 build/libs/ 폴더에 jar가 생성됩니다.
ARG JAR_FILE=build/libs/*.jar
COPY ${JAR_FILE} Inventory-0.0.1-SNAPSHOT.jar

# 3. MariaDB 필수 환경 변수 설정
ENV MARIADB_ROOT_PASSWORD=${DB_ROOT_PASSWORD}
ENV MARIADB_DATABASE=${DB_NAME}
ENV MARIADB_USER=${DB_USER}
ENV MARIADB_PASSWORD=${DB_PASSWORD}

# 포트 설정 (기본 3306)
EXPOSE 3306


# 4. 앱 실행 명령어
ENTRYPOINT ["java", "-jar", "Inventory-0.0.1-SNAPSHOT.jar"]

