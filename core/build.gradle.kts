plugins {
    `java-library`
}

group = rootProject.property("maven_group").toString()
version = rootProject.property("mod_version").toString()

repositories {
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(8)
}

dependencies {
    // Compile against Gson 2.8.0 (the version bundled in Minecraft 1.16.1)
    // so core works on every MC version from 1.16.1 through 26.4.x without shading Gson.
    compileOnly("com.google.code.gson:gson:2.8.0")

    testImplementation("com.google.code.gson:gson:2.8.0")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
