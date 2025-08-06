# ShardingSphere 依赖问题解决方案

## 问题描述
```
org.apache.shardingsphere:shardingsphere-jdbc-core-spring-boot-starter:jar:5.3.2 was not found in http://maven.aliyun.com/nexus/content/repositories/central/
```

## 解决方案

### 方案1：使用修复脚本（推荐）

运行项目根目录下的修复脚本：
```bash
fix-deps.bat
```

这个脚本会自动：
1. 清理Maven缓存
2. 清理项目编译文件
3. 强制更新依赖

### 方案2：手动解决

#### 步骤1：清理Maven缓存
```bash
# 删除Maven本地仓库
rmdir /s /q "%USERPROFILE%\.m2\repository"
```

#### 步骤2：清理项目文件
```bash
# 删除所有模块的target目录
for /d %i in (cursor-cloud-*\target) do rmdir /s /q "%i"
# 删除根目录target
if exist "target" rmdir /s /q "target"
```

#### 步骤3：强制更新依赖
```bash
# 使用Maven wrapper（如果可用）
mvnw.cmd clean install -U -DskipTests

# 或者使用系统Maven
mvn clean install -U -DskipTests
```

### 方案3：修改ShardingSphere版本

如果上述方案无效，可以尝试使用其他稳定版本：

#### 修改根pom.xml
```xml
<!-- 将版本从 5.3.2 改为 5.3.3 -->
<shardingsphere.version>5.3.3</shardingsphere.version>
```

#### 或者使用更稳定的版本
```xml
<shardingsphere.version>5.4.1</shardingsphere.version>
```

## 配置改进

### 1. 添加了更多Maven仓库
项目已配置以下仓库：
- 阿里云Maven仓库
- Maven中央仓库
- Apache快照仓库
- Sonatype仓库
- JitPack仓库

### 2. 创建了Maven Wrapper
项目包含Maven Wrapper，无需单独安装Maven：
- Windows: `mvnw.cmd`
- Linux/Mac: `./mvnw`

## 验证修复

运行以下命令验证问题是否解决：
```bash
# 使用Maven wrapper
mvnw.cmd clean compile

# 或使用系统Maven
mvn clean compile
```

如果编译成功，说明问题已解决。

## 常见问题

### 1. JAVA_HOME未设置
确保设置了JAVA_HOME环境变量：
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-17
```

### 2. 网络连接问题
- 检查网络连接
- 配置代理设置
- 使用VPN

### 3. Maven未安装
项目包含Maven Wrapper，无需单独安装Maven。

## 预防措施

1. **定期清理Maven缓存**
2. **使用稳定的依赖版本**
3. **配置多个Maven仓库**
4. **使用Maven Wrapper确保版本一致性**

## 联系支持

如果问题仍然存在，请：
1. 检查网络连接
2. 确认Java版本（需要JDK 17+）
3. 查看详细错误日志
4. 尝试使用不同的ShardingSphere版本 