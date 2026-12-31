plugins {
    kotlin("jvm") version "2.2.21"
    `maven-publish`
}
group = "io.github.ilyasyuskaev"
version = "1.1.0"
repositories { mavenCentral() }
kotlin { jvmToolchain(21) }
java { withSourcesJar() }
kotlin.sourceSets.named("test") { kotlin.srcDir("examples") }
dependencies { testImplementation("junit:junit:4.13.2") }
run {
    val taskName = "runExamples"
    val entry = "ExamplesKt"
    val run = tasks.register<JavaExec>(taskName) {
        dependsOn(tasks.testClasses)
        classpath = sourceSets["test"].runtimeClasspath
        mainClass.set(entry)
    }
    tasks.check { dependsOn(run) }
}

val apiDocs by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from("API.md", "README.md", "LICENSE")
    from("examples") { into("examples") }
    from("src/main") { into("src/main") }
}
tasks.withType<Jar>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
    from("LICENSE") { into("META-INF") }
}
publishing {
    publications {
        create<MavenPublication>("repeatJvm") {
            from(components["java"])
            artifact(apiDocs)
            pom {
                name.set("Napominalka Repeat")
                description.set("Calendar recurrence rules for Kotlin/JVM with explicit time zones.")
                url.set("https://github.com/IlyasYuskaev/Napominalka-Repeat")
                licenses { license {
                    name.set("MIT License")
                    url.set("https://opensource.org/licenses/MIT")
                } }
                developers { developer {
                    id.set("IlyasYuskaev")
                    name.set("Ilyas Yuskaev")
                    url.set("https://github.com/IlyasYuskaev")
                } }
                scm {
                    connection.set("scm:git:https://github.com/IlyasYuskaev/Napominalka-Repeat.git")
                    developerConnection.set("scm:git:ssh://git@github.com/IlyasYuskaev/Napominalka-Repeat.git")
                    url.set("https://github.com/IlyasYuskaev/Napominalka-Repeat")
                }
            }
        }
    }
    repositories { maven {
        name = "stage"
        url = layout.buildDirectory.dir("stage").get().asFile.toURI()
    } }
}

// Signing is opt-in. Public CI never reads a developer key.
if (providers.gradleProperty("centralSigning").orNull == "true") {
    apply(plugin = "signing")
    configure<SigningExtension> {
        useGpgCmd()
        sign(publishing.publications["repeatJvm"])
    }
}

tasks.register<Zip>("centralBundle") {
    dependsOn("publishRepeatJvmPublicationToStageRepository")
    val path = "io/github/ilyasyuskaev/napominalka-repeat/$version"
    from(layout.buildDirectory.dir("stage")) { include("$path/**") }
    archiveFileName.set("central-$version.zip")
    destinationDirectory.set(layout.buildDirectory.dir("central"))
    doFirst {
        check(providers.gradleProperty("centralSigning").orNull == "true")
        for (suffix in listOf(".jar", "-sources.jar", "-javadoc.jar", ".pom", ".module")) {
            val artifact = layout.buildDirectory.file("stage/$path/napominalka-repeat-$version$suffix").get().asFile
            for (ext in listOf("", ".asc", ".md5", ".sha1")) {
                check(file(artifact.path + ext).length() > 0) { "Missing ${artifact.name}$ext" }
            }
        }
    }
}
