FROM jenkins/inbound-agent:jdk21

USER root

RUN apt-get update && apt-get install -y \
    git \
    maven \
    curl \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

RUN curl -fsSL https://deb.nodesource.com/setup_22.x | bash - \
    && apt-get update \
    && apt-get install -y nodejs \
    && rm -rf /var/lib/apt/lists/*

RUN java -version && mvn -version && node --version && npm --version && git --version

USER jenkins