FROM bellsoft/liberica-openjre-debian:25
LABEL org.opencontainers.image.title="Universal Media Server"

ARG DEBIAN_FRONTEND=noninteractive
RUN apt-get update
RUN apt-get install coreutils ffmpeg mediainfo iputils-ping mplayer fonts-dejavu -y
COPY --from=denoland/deno:bin-2.9.8 /deno /usr/local/bin/deno

WORKDIR /profile

COPY ./profile /profile

COPY ./app/UMS.conf /profile

WORKDIR /ums

COPY ./app /ums

VOLUME /media

VOLUME /profile

EXPOSE 1900/udp 5001/tcp 5353/udp 9001/tcp 9002/tcp

ENV UMS_PROFILE=/profile

ENV JDK_JAVA_OPTIONS="--add-modules=jdk.incubator.vector --add-opens=java.base/sun.nio.ch=ALL-UNNAMED --enable-native-access=ALL-UNNAMED -Dfile.encoding=UTF-8 -Djava.net.preferIPv4Stack=true -Djna.nosys=true"

ENTRYPOINT [ "java", "-jar", "ums.jar" ]
