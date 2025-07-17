FROM virtuslab/scala-cli:1.8.4 AS builder

RUN apt install libssl-dev && apt update
RUN mkdir /app
WORKDIR /app
COPY server.scala server.scala
RUN --mount=type=cache,target=~/.ivy2 --mount=type=cache,target=~/.cache/coursier scala-cli --power package -o /app/server server.scala

FROM debian:bookworm-slim

RUN apt update && apt install -y openssl

RUN mkdir /app
COPY --from=builder /app/server /app/server

EXPOSE 8080

# Avoiding PID 1
CMD ["sh", "-c", "/app/server"]
