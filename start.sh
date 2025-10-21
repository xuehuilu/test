#!/bin/bash

# Tastien 代码扫描Agent启动脚本

# 设置环境变量
export JAVA_OPTS="-Xms512m -Xmx2g -XX:+UseG1GC"
export SPRING_PROFILES_ACTIVE=dev

# 检查Java版本
java_version=$(java -version 2>&1 | grep -i version | cut -d'"' -f2 | cut -d'.' -f1-2)
required_version="17"

if [ "$(printf '%s\n' "$required_version" "$java_version" | sort -V | head -n1)" != "$required_version" ]; then
    echo "错误: 需要Java $required_version 或更高版本，当前版本: $java_version"
    exit 1
fi

# 检查API密钥
if [ -z "$QWEN_API_KEY" ]; then
    echo "警告: 未设置QWEN_API_KEY环境变量"
    echo "请设置您的Qwen API密钥："
    echo "export QWEN_API_KEY=your-api-key"
    read -p "是否继续启动? (y/N): " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# 创建日志目录
mkdir -p logs

echo "正在启动 Tastien 代码扫描Agent..."
echo "Java版本: $java_version"
echo "配置文件: $SPRING_PROFILES_ACTIVE"
echo "JVM参数: $JAVA_OPTS"

# 启动应用
mvn spring-boot:run \
    -Dspring-boot.run.jvmArguments="$JAVA_OPTS" \
    -Dspring-boot.run.profiles="$SPRING_PROFILES_ACTIVE"