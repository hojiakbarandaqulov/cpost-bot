FROM openjdk:21
ADD target/cpostbot.jar cpostbot.jar
ENTRYPOINT ["java","-jar","cpostbot.jar"]