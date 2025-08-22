FROM openjdk:17

COPY  target/common-utils-0.0.1-SNAPSHOT.jar .

EXPOSE 8088

ENTRYPOINT [ "java", "-jar", "common-utils-0.0.1-SNAPSHOT.jar" ]