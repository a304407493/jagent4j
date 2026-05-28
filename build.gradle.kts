plugins {
    java
    `java-library`
    `maven-publish`
    signing
    id("io.spring.dependency-management") version "1.1.7"
}

allprojects {
    group = "dev.jagent4j"
    version = "0.1.0-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://s01.oss.sonatype.org/content/repositories/snapshots/") }
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    dependencies {
        // LangChain4j 核心
        api("dev.langchain4j:langchain4j:1.0.0-beta2")

        // 测试
        testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
        testImplementation("org.assertj:assertj-core:3.26.3")
        testImplementation("org.mockito:mockito-core:5.15.2")
    }

    tasks.test {
        useJUnitPlatform()
    }

    // Javadoc 配置（简化版）
    tasks.javadoc {
        options.encoding = "UTF-8"
    }
}

// 根项目不构建
tasks.jar {
    enabled = false
}
