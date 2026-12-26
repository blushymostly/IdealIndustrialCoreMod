plugins { id("com.gtnewhorizons.gtnhconvention") }
version = "0.1.3"
tasks.test { useJUnitPlatform() }
configurations.testImplementation { extendsFrom(configurations.compileOnly.get()) }

// Opt-in manual regression probe. Never put the probe in the release classpath or build/libs.
val compileProbe = tasks.register<JavaCompile>("compileProbe") {
    source("verification/Probe.java")
    classpath = sourceSets.main.get().compileClasspath.filter { !it.name.contains("jabel", ignoreCase = true) }
    options.annotationProcessorPath = files()
    destinationDirectory.set(layout.buildDirectory.dir("probe/classes"))
    options.compilerArgs.add("-proc:none")
    options.release.set(8)
}
tasks.register<Jar>("snapshotProbe") {
    from(compileProbe)
    archiveFileName.set("iis-snapshot-probe.jar")
    destinationDirectory.set(layout.buildDirectory.dir("probe"))
}
