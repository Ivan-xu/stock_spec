plugins {
    java
    id("org.springframework.boot") version "3.2.0" apply false
    id("io.spring.dependency-management") version "1.1.4" apply false
    id("checkstyle") apply false
}

allprojects {
    group = "com.stock"
    version = "1.0.0"

    repositories {
        mavenCentral()
    }
}

gradlePlugin {
    plugins {
        register("common") {
            id = "common"
            implementationClass = "CommonConventionPlugin"
        }
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "checkstyle")

    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    configurations {
        compileOnly {
            extendsFrom(configurations.annotationProcessor.get())
        }
    }

    dependencies {
        compileOnly("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok")

        testCompileOnly("org.projectlombok:lombok")
        testAnnotationProcessor("org.projectlombok:lombok")
    }

    dependencyManagement {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:3.2.0")
        }
    }

    checkstyle {
        toolVersion = "10.12.5"
        configFile = file("${rootDir}/config/checkstyle/checkstyle.xml")
        configDirectory.set(file("${rootDir}/config/checkstyle"))
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
