# Maven 依赖问题排查指南

## ShardingSphere 依赖问题解决方案

### 问题描述
```
org.apache.shardingsphere:shardingsphere-jdbc-core-spring-boot-starter:jar:5.3.2 was not found in http://maven.aliyun.com/nexus/content/repositories/central/
```

### 解决方案

#### 方案1：使用Maven Wrapper（推荐）

1. **清理Maven缓存**
   ```bash
   scripts\clean-maven-cache.bat
   ```

2. **运行修复脚本**
   ```bash
   scripts\fix-shardingsphere-deps.bat
   ```

3. **手动构建项目**
   ```bash
   mvnw.cmd clean install -U
   ```

#### 方案2：手动解决

1. **清理本地Maven仓库**
   ```bash
   # 删除Maven本地仓库
   rmdir /s /q "%USERPROFILE%\.m2\repository"
   ```

2. **强制更新依赖**
   ```bash
   mvnw.cmd dependency:purge-local-repository -DmanualInclude="org.apache.shardingsphere:shardingsphere-jdbc-core-spring-boot-starter"
   mvnw.cmd clean install -U
   ```

#### 方案3：修改ShardingSphere版本

如果问题持续存在，可以尝试使用其他稳定版本：

1. **修改根pom.xml中的版本**
   ```xml
   <shardingsphere.version>5.4.1</shardingsphere.version>
   ```

2. **或者使用更稳定的版本**
   ```xml
   <shardingsphere.version>5.3.3</shardingsphere.version>
   ```

### 配置说明

#### Maven仓库配置
项目已配置多个Maven仓库以确保依赖可用：

- **阿里云Maven仓库**：`https://maven.aliyun.com/repository/public`
- **Maven中央仓库**：`https://repo1.maven.org/maven2`
- **Apache快照仓库**：`https://repository.apache.org/snapshots`

#### Maven Wrapper
项目已包含Maven Wrapper，无需单独安装Maven：

- **Windows**: `mvnw.cmd`
- **Linux/Mac**: `./mvnw`

### 常见问题

#### 1. JAVA_HOME未设置
确保设置了JAVA_HOME环境变量：
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-17
```

#### 2. 网络连接问题
如果无法访问Maven仓库，可以：
- 检查网络连接
- 配置代理设置
- 使用VPN

#### 3. 依赖冲突
如果存在依赖冲突，可以：
```bash
mvnw.cmd dependency:tree
```
查看依赖树，然后排除冲突的依赖。

### 验证修复

运行以下命令验证问题是否解决：
```bash
mvnw.cmd clean compile
```

如果编译成功，说明问题已解决。 