plugins {
    id("common")
}

dependencies {
    implementation(project(":stock-common"))
    implementation(project(":stock-llm"))
    implementation(project(":stock-data"))

    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-actuator")

    implementation("org.springframework.ai:spring-ai-openai-spring-boot-starter")

    implementation("io.projectreactor:reactor-core")

    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml")
    implementation("com.itextpdf:itext7-core:7.2.5")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.projectreactor:reactor-test")
}
