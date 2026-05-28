plugins {
    `java-library`
}

dependencies {
    // LangChain4j 核心
    api("dev.langchain4j:langchain4j:1.0.0-beta2")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.36")
    annotationProcessor("org.projectlombok:lombok:1.18.36")

    // 日志
    implementation("org.slf4j:slf4j-api:2.0.16")
}
