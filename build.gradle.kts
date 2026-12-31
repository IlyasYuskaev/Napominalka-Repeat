plugins { kotlin("jvm") version "2.2.21" }
repositories { mavenCentral() }
kotlin { jvmToolchain(21) }
val verifySchedule by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("CheckKt")
}
tasks.check { dependsOn(verifySchedule) }

version = "1.0.0"
kotlin.sourceSets.named("test") { kotlin.srcDir("examples") }
val runExamples by tasks.registering(JavaExec::class) {
    dependsOn(tasks.testClasses)
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("ExamplesKt")
}
tasks.check { dependsOn(runExamples) }
