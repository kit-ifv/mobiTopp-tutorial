
rootProject.name = "mobitopp-tutorial"

// local checkout of the framework (repository mobitopp-reengineering), replaces the published
// edu.kit.ifv.mobitopp:mobitopp-reengineering, processor and annotations (and, through its own settings, mobiToppIO
// from ../visumnetfileparser). Build against the published versions instead with: ./gradlew build -PlocalFramework=false
val frameworkPath = "../mobitopp-reengineering"
val useLocalFramework = providers.gradleProperty("localFramework").orNull != "false"

if (useLocalFramework && File(frameworkPath).exists()) {
    println("Include local build of mobitopp-reengineering from $frameworkPath")
    includeBuild(frameworkPath)
}
