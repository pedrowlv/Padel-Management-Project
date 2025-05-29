FROM openjdk:22
WORKDIR /usr/app
COPY ./StaticContent ./StaticContent
COPY ./build/libs ./libs
CMD ["java", "-jar", "./libs/2425-2-common.jar"]