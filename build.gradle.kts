plugins {
	java
	id("org.springframework.boot") version "4.0.1"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
	// Te dwa repozytoria są kluczowe dla wersji 4.0.1 (SNAPSHOT)
	maven { url = uri("https://repo.spring.io/milestone") }
	maven { url = uri("https://repo.spring.io/snapshot") }
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-web")

	implementation("org.springframework.boot:spring-boot-starter-restclient")

	//Testy
	testImplementation("org.springframework.boot:spring-boot-starter-test")

	// WireMock
	testImplementation("org.wiremock:wiremock-standalone:3.3.1")
}

tasks.withType<Test> {
	useJUnitPlatform()
}