plugins {
    id("org.springframework.boot") version "3.2.4" apply false
}

subprojects {
    apply(plugin = "java")

    group = "it.tuadominio.lexkeep"
    version = "1.0.0-SNAPSHOT"

    configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        val springBom = platform("org.springframework.boot:spring-boot-dependencies:3.2.4")
        "implementation"(springBom)
        "annotationProcessor"(springBom)
        "testImplementation"(springBom)

        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}
