FROM eclipse-temurin:17-jdk

# Install basic development tools
RUN apt-get update && apt-get install -y \
    bash \
    curl \
    git \
    vim \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /workspace

# Copy the entire project
COPY . /workspace/

# Default to bash shell for development
CMD ["/bin/bash"]