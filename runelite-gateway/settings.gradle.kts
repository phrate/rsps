rootProject.name = "tsps-gateway"

val rsproxCommit = "ff7f31d0ab2bb50f6d17955cbf714ef71923eafa"
val rsprox = file("build/rsprox")

if (!rsprox.resolve(".git").exists()) {
    providers.exec {
        commandLine("git", "clone", "-q", "--filter=blob:none", "https://github.com/blurite/rsprox.git", rsprox.path)
    }.result.get()
}

providers.exec {
    commandLine("git", "-C", rsprox.path, "checkout", "-q", rsproxCommit)
}.result.get()

// Gradle 9 requires every included subproject's directory to exist.
// The rsprox repository at this commit does not contain the 'protocol/rs3' folder,
// so we create it to satisfy the build configuration step.
val rs3ProtocolDir = file("${rsprox.path}/protocol/rs3")
if (!rs3ProtocolDir.exists()) {
    rs3ProtocolDir.mkdirs()
}

includeBuild(rsprox) {
    dependencySubstitution {
        substitute(module("net.rsprox:osrs-243")).using(project(":protocol:osrs-243"))
        substitute(module("net.rsprox:protocol")).using(project(":protocol"))
        substitute(module("net.rsprox:cache:cache-api")).using(project(":cache:cache-api"))
    }
}