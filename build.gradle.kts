plugins {
  id("java")
  id("maven-publish")
}

group = "com.mmaravich.extjs"
version = "1.0.2"

repositories {
  mavenCentral()
}

dependencies {
  testImplementation(platform("org.junit:junit-bom:5.10.0"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
  useJUnitPlatform()
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      from(components["java"])
    }
  }

  repositories {
    maven {
      name = "nexus"
      url = uri("https://packages.dev.omnizon.network/repository/maven-releases/")
      credentials {
        username = providers.gradleProperty("nexusUsername")
            .orElse(providers.environmentVariable("NEXUS_USERNAME"))
            .get()
        password = providers.gradleProperty("nexusPassword")
            .orElse(providers.environmentVariable("NEXUS_PASSWORD"))
            .get()
      }
    }
  }
}
