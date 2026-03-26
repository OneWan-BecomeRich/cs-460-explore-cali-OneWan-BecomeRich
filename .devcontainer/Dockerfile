FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm

# Remove the broken Yarn apt repo before any feature installs
RUN rm -f /etc/apt/sources.list.d/yarn.list \
    /usr/share/keyrings/yarnkey.gpg \
    /etc/apt/sources.list.d/yarn.list.save
