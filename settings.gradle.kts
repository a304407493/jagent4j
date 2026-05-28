pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven { url = uri("https://s01.oss.sonatype.org/content/repositories/snapshots/") }
    }
}

rootProject.name = "jagent4j"

include(
    "jagent4j-core",
    "jagent4j-memory",
    "jagent4j-tools",
    "jagent4j-rag",
    "jagent4j-rag-advanced",
    "jagent4j-agent",
    "jagent4j-workflow",
    "jagent4j-multi-agent",
    "jagent4j-spring-boot-starter",
    "jagent4j-examples"
)
