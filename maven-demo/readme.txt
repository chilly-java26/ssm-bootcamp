Maven是什么？
Maven 是 Java 项目的管理工具——声明式写 pom.xml（Project Object Model），
自动处理依赖下载、编译、测试和打包。

为什么要使用Maven？
Java 项目需要下载依赖（Spring、MyBatis、MySQL 驱动）、编译代码、运行测试、打 jar/war 包。
手动管理这些步骤繁琐且容易出错。Maven 自动下载依赖、自动执行构建流程。
团队共用一份 pom.xml 就统一了构建方式。

jar和war的区别是什么？
jar：java archive
war：web application archive

如何使用Maven？
1. 安装
brew install maven

2. 创建项目
mvn archetype:generate \
  -DgroupId=com.example \
  -DartifactId=my-app \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false
-D是Define的意思，定义系统属性。

目录结构：
my-app/
├── pom.xml
└── src/
    ├── main/java/com/example/App.java
    └── test/java/com/example/AppTest.java

命令顺序：
mvn compile      # 编译
mvn test         # 运行测试
mvn package      # 打包成 jar

3. 编写pom.xml（添加执行插件，支持"mvn exec:java"命令）
<project>
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>my-app</artifactId>
    <version>1.0</version>

    <build>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.1.0</version>
                <configuration>
                    <mainClass>com.example.App</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>

4. 常用命令
命令	     作用
mvn compile	编译
mvn test	运行测试
mvn package	打包 jar/war
mvn clean	清理 target 目录
mvn install	安装到本地仓库(其他项目可以通过依赖引用)

5. 核心概念
概念         含义
groupId	    组织标识，如 com.example
artifactId	项目名
version	    版本号
dependency	项目依赖的第三方库
plugin	    构建插件，如编译、测试、打包

6. POM常见配置项
<project>
    <!-- 1. POM 模型版本（固定） -->
    <modelVersion>4.0.0</modelVersion>

    <!-- 2. 项目坐标 -->
    <groupId>com.example</groupId>
    <artifactId>my-app</artifactId>
    <version>1.0</version>
    <packaging>jar</packaging>

    <!-- 3. 项目属性 -->
    <properties>
        <java.version>17</java.version>
        <spring.version>6.1.6</spring.version>
    </properties>

    <!-- 4. 依赖管理（统一版本） -->
    <dependencyManagement>
        <dependencies>
            <!-- 声明版本，子模块不用写 version -->
        </dependencies>
    </dependencyManagement>

    <!-- 5. 项目依赖 -->
    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>${spring.version}</version>
        </dependency>
    </dependencies>

    <!-- 6. 构建配置 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.1.0</version>
            </plugin>
        </plugins>
    </build>

    <!-- 7. 多模块管理（父子项目） -->
    <modules>
        <module>module-a</module>
        <module>module-b</module>
    </modules>
</project>

7. 父子模块举例
my-project/
├── pom.xml              ← 父 POM
├── web/
│   └── pom.xml          ← 子模块：web
└── service/
    └── pom.xml          ← 子模块：service

父POM：
<groupId>com.example</groupId>
<artifactId>my-project</artifactId>
<version>1.0</version>
<packaging>pom</packaging>

<modules>
    <module>web</module>
    <module>service</module>
</modules>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-context</artifactId>
            <version>6.1.6</version>   ← 只在这里写版本
        </dependency>
    </dependencies>
</dependencyManagement>

子POM（web）：
<parent>
    <groupId>com.example</groupId>
    <artifactId>my-project</artifactId>
    <version>1.0</version>
</parent>

<artifactId>web</artifactId>

<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-context</artifactId>
        <!-- 不写 version，从父 POM 继承 -->
    </dependency>
</dependencies>

Maven 知识体系
├── 基础入门
│   ├── 347-下载、安装、如何获取jar包
│   │   ├── Maven 下载与安装
│   │   ├── 配置环境变量
│   │   └── pom.xml 声明依赖自动下载
│   ├── 350-项目的组织结构
│   │   ├── 标准目录结构
│   │   ├── src/main/java
│   │   ├── src/main/resources
│   │   └── src/test/java
│   ├── 351-生命周期（命令行和IDEA）
│   │   ├── clean 生命周期
│   │   ├── default 生命周期（compile/test/package/install）
│   │   └── site 生命周期
│   └── 362-快照版和正式版的区别
│       ├── SNAPSHOT：开发调试，可重复更新
│       └── RELEASE：生产发布，不可变
├── 仓库管理
│   ├── 348-本地、中央、私服仓库的概念
│   │   ├── 本地仓库：~/.m2/repository
│   │   ├── 中央仓库：https://repo.maven.apache.org
│   │   └── 私服仓库：局域网共享
│   ├── 349-仓库如何设置镜像
│   │   ├── settings.xml 配置
│   │   ├── 阿里云镜像加速
│   │   └── 镜像拦截规则
│   ├── 358-私有仓库的搭建（Nexus3）
│   │   ├── 下载与安装 Nexus3
│   │   └── 启动与访问管理后台
│   ├── 359-Nexus仓库类型介绍
│   │   ├── hosted：私有仓库
│   │   ├── proxy：代理中央仓库
│   │   └── group：组合多个仓库
│   ├── 360-上传Jar包到Maven私服
│   │   ├── mvn deploy 命令
│   │   └── pom.xml 配置 distributionManagement
│   └── 361-从Maven私服下载Jar包
│       ├── settings.xml 配置认证
│       └── pom.xml 配置 repository
├── 依赖管理
│   ├── 352-依赖传递
│   │   ├── 直接依赖 vs 间接依赖
│   │   ├── 依赖冲突
│   │   └── 最短路径优先原则
│   ├── 353-依赖范围
│   │   ├── compile：编译和运行时
│   │   ├── provided：编译时，运行时由容器提供
│   │   ├── runtime：运行时
│   │   ├── test：仅测试时
│   │   └── system：本地 jar
│   ├── 356-在项目中依赖自定义Jar（一）
│   │   └── system 范围引入本地 jar
│   └── 357-在项目中依赖自定义Jar（二）
│       └── mvn install 安装到本地仓库后引用
└── 项目架构
    ├── 354-项目聚合
    │   ├── 父 POM 定义 <modules>
    │   ├── 根目录一键构建所有模块
    │   └── 模块间依赖关系
    └── 355-项目继承
        ├── 子 POM 定义 <parent>
        ├── 继承依赖版本
        └── 继承插件配置