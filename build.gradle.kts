
plugins {
	kotlin("jvm") version "2.1.0"
	kotlin("plugin.spring") version "2.1.0"
//	war
	id("org.springframework.boot") version "3.4.4"
	id("io.spring.dependency-management") version "1.1.7"
	kotlin("plugin.jpa") version "2.1.0"
}

group = "com.homefirstindia"
version = "0.0.1-SNAPSHOT"

//java {
//	sourceCompatibility = JavaVersion.VERSION_23
//}

java {
    toolchain{
        languageVersion = JavaLanguageVersion.of(21)
    }
}


dependencies {
	implementation("com.homefirst:utilities:1.0.7")
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.apache.httpcomponents.client5:httpclient5:5.4.3")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-validation:3.4.5")
	implementation("com.squareup.okhttp3:okhttp:4.12.0")
	implementation("commons-codec:commons-codec:1.16.0")
	implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")
	implementation("org.springframework.boot:spring-boot-starter-mail:3.4.4")
	implementation("org.json:json:20250107")
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlin:kotlin-reflect")
	implementation("io.jsonwebtoken:jjwt-api:0.11.5")
	implementation("io.jsonwebtoken:jjwt-impl:0.11.5")
	implementation("io.jsonwebtoken:jjwt-jackson:0.11.5")
	testImplementation("io.mockk:mockk:1.14.2")
	runtimeOnly("com.mysql:mysql-connector-j")
//	providedRuntime("org.springframework.boot:spring-boot-starter-tomcat")
    implementation("org.springframework.boot:spring-boot-starter-tomcat")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
//    implementation("com.github.kpavlov:clamav-client:1.2.0")

//    // FreeMarker Template Engine
    implementation("org.springframework.boot:spring-boot-starter-freemarker")

// OpenHTMLtoPDF – core + PDF converter
    implementation("com.openhtmltopdf:openhtmltopdf-core:1.0.10")
    implementation("com.openhtmltopdf:openhtmltopdf-pdfbox:1.0.10")
    implementation("com.openhtmltopdf:openhtmltopdf-slf4j:1.0.10")


}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict")
	}
}

//kotlin {
//    jvmToolchain(21)
//    compilerOptions {
//        freeCompilerArgs.addAll("-Xjsr305=strict")
//    }
//}


//tasks.withType<Test> {
//	useJUnitPlatform()
//}


