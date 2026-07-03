plugins {
    java
}

val paperApiVersion: String by project
val pluginVersion: String by project

group = "com.lbypqp"
version = pluginVersion

dependencies {
    compileOnly("io.papermc.paper:paper-api:$paperApiVersion")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    processResources {
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }
}
