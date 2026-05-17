import org.gradle.api.Plugin
import org.gradle.api.Project
import org.springframework.boot.gradle.plugin.SpringBootPlugin
import io.spring.gradle.dependencymanagement.DependencyManagementPlugin

class CommonConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.pluginManager.apply("java")
        target.pluginManager.apply(SpringBootPlugin::class.java)
        target.pluginManager.apply(DependencyManagementPlugin::class.java)
        target.pluginManager.apply("checkstyle")

        target.extensions.configure<JavaPluginExtension> {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }

        target.configurations.configureEach {
            if (name.contains("compileOnly", ignoreCase = true)) {
                (this as? ExtensionAware)?.extensions?.configure<org.gradle.api.plugins.ExtensionContainer> {
                    // Configure annotation processor path
                }
            }
        }

        target.dependencies {
            "compileOnly"("org.projectlombok:lombok")
            "annotationProcessor"("org.projectlombok:lombok")
            "testCompileOnly"("org.projectlombok:lombok")
            "testAnnotationProcessor"("org.projectlombok:lombok")
        }

        target.extensions.configure<DependencyManagementExtension> {
            imports.mavenBom(org.springframework.boot.gradle.bookmarks.Bookmark.OFFICIAL_SPRING_BOOT_PLATFORM.bookmarkName)
        }

        target.tasks.withType<Test> {
            useJUnitPlatform()
        }
    }
}
